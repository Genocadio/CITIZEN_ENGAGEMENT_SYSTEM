package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.UserRegistrationRequestDto;
import com.genoyves.ces.dto.request.IssueRequestDto;
import com.genoyves.ces.dto.response.IssueResponseDto;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Language;
import com.genoyves.ces.enums.Role;
import com.genoyves.ces.enums.IssueType;
import com.genoyves.ces.repository.UserRepository;
import com.genoyves.ces.service.IssueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class USSDService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final IssueService issueService;
    private final PasswordEncoder passwordEncoder;
    private final LanguageService languageService;

    // In-memory session storage for USSD sessions
    private final Map<String, UserSession> userSessions = new HashMap<>();

    @Transactional
    public String processUSSDRequest(String sessionId, String phoneNumber, String text) {
        log.info("Processing USSD request - Phone: {}, Text: '{}', Session: {}", phoneNumber, text, sessionId);

        try {
            UserSession userSession = getUserSession(sessionId, phoneNumber);
            String response;

            if (text == null || text.isEmpty()) {
                // First time user or session start
                if (userSession.getLanguage() == null) {
                    response = handleFirstTimeUser(userSession);
                } else {
                    // User has language set, show main menu directly
                    response = showMainMenu(userSession);
                }
            } else {
                response = handleUserInput(userSession, text);
            }

            // Validate session state before saving
            if (userSession.getCurrentStep() == null || userSession.getLanguage() == null) {
                log.warn("Invalid session state detected, resetting session for phone: {}", phoneNumber);
                userSession.setCurrentStep("welcome");
                userSession.setLanguage(null);
                response = languageService.getMessage("en", "welcome");
            }

            // Save session state
            userSessions.put(sessionId, userSession);
            log.info("Response to {}: {}", phoneNumber, response);
            return response;
            
        } catch (Exception e) {
            log.error("Error processing USSD request for phone: {}, session: {}", phoneNumber, sessionId, e);
            
            // Clean up corrupted session
            userSessions.remove(sessionId);
            
            // Return error message in English (fallback)
            return "CON An error occurred. Please try again.\n" +
                    languageService.getMessage("en", "welcome");
        }
    }

    private UserSession getUserSession(String sessionId, String phoneNumber) {
        return userSessions.computeIfAbsent(sessionId, k -> {
            UserSession session = new UserSession();
            session.setSessionId(sessionId);
            session.setPhoneNumber(phoneNumber);
            session.setCurrentStep("welcome");
            
            // Check if user already exists and set language if found
            Optional<User> existingUser = userRepository.findByPhoneNumber(phoneNumber);
            if (existingUser.isPresent()) {
                User user = existingUser.get();
                String userLanguage = mapLanguageEnumToCode(user.getLanguage());
                session.setLanguage(userLanguage);
                session.setCurrentStep("main_menu");
                log.info("Existing user found: {} {} (Phone: {}), Language: {}", 
                        user.getFirstName(), user.getLastName(), phoneNumber, userLanguage);
            }
            
            return session;
        });
    }

    private String handleFirstTimeUser(UserSession userSession) {
        // Check if user already exists
        Optional<User> existingUser = userRepository.findByPhoneNumber(userSession.getPhoneNumber());
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            String userLanguage = mapLanguageEnumToCode(user.getLanguage());
            userSession.setLanguage(userLanguage);
            userSession.setCurrentStep("main_menu");
            log.info("Existing user returning: {} {} (Phone: {}), Language: {}", 
                    user.getFirstName(), user.getLastName(), userSession.getPhoneNumber(), userLanguage);
            return languageService.getMessage(userLanguage, "welcome_back", user.getFirstName()) + "\n" +
                    languageService.getMessage(userLanguage, "main_menu");
        }

        // New user - start language selection
        userSession.setCurrentStep("language_selection");
        return languageService.getMessage("en", "welcome");
    }

    private String showMainMenu(UserSession userSession) {
        userSession.setCurrentStep("main_menu");
        return languageService.getMessage(userSession.getLanguage(), "main_menu");
    }

    private String showWelcomeMenu(UserSession userSession) {
        // This method is deprecated, use showMainMenu instead
        return showMainMenu(userSession);
    }

    private String showIssueCreationMenu(UserSession userSession) {
        userSession.setCurrentStep("issue_creation");
        return languageService.getMessage(userSession.getLanguage(), "issue_creation_menu");
    }

    private String handleUserInput(UserSession userSession, String text) {
        String[] inputs = text.split("\\*");
        String currentInput = inputs[inputs.length - 1];
        log.debug("Input array: {}, Current input: '{}'", java.util.Arrays.toString(inputs), currentInput);

        String currentStep = userSession.getCurrentStep();
        String language = userSession.getLanguage();

        return switch (currentStep) {
            case "language_selection" -> handleLanguageSelection(userSession, currentInput);
            case "first_name" -> handleFirstNameInput(userSession, currentInput);
            case "last_name" -> handleLastNameInput(userSession, currentInput);
            case "middle_name" -> handleMiddleNameInput(userSession, currentInput);
            case "main_menu" -> handleMainMenuSelection(userSession, currentInput);
            case "issue_creation" -> handleIssueCreation(userSession, currentInput, inputs);
            case "issue_category" -> handleIssueCategory(userSession, currentInput);
            case "issue_description" -> handleIssueDescription(userSession, currentInput);
            case "issue_tracking" -> handleIssueTracking(userSession, currentInput);
            case "enter_ticket_id" -> handleTicketIdInput(userSession, currentInput);
            default -> languageService.getMessage(language, "invalid_option") + "\n" +
                    languageService.getMessage(language, "main_menu");
        };
    }

    private String handleLanguageSelection(UserSession userSession, String input) {
        if (input.matches("[123]")) {
            String selectedLanguage = languageService.getLanguageFromChoice(input);
            userSession.setLanguage(selectedLanguage);
            userSession.setCurrentStep("first_name");
            return languageService.getMessage(selectedLanguage, "enter_first_name");
        } else {
            return languageService.getMessage("en", "invalid_option") + "\n" +
                    languageService.getMessage("en", "welcome");
        }
    }

    private String handleFirstNameInput(UserSession userSession, String input) {
        String language = userSession.getLanguage();

        if (input == null || input.trim().isEmpty()) {
            return languageService.getMessage(language, "invalid_first_name") + "\n" +
                    languageService.getMessage(language, "enter_first_name");
        }

        userSession.setFirstName(input.trim());
        userSession.setCurrentStep("last_name");
        return languageService.getMessage(language, "enter_last_name");
    }

    private String handleLastNameInput(UserSession userSession, String input) {
        String language = userSession.getLanguage();

        if (input == null || input.trim().isEmpty()) {
            return languageService.getMessage(language, "invalid_last_name") + "\n" +
                    languageService.getMessage(language, "enter_last_name");
        }

        userSession.setLastName(input.trim());
        
        // Check if user wants to add middle name
        userSession.setCurrentStep("middle_name");
        return languageService.getMessage(language, "enter_middle_name_optional");
    }

    private String handleMiddleNameInput(UserSession userSession, String input) {
        String language = userSession.getLanguage();
        
        // Middle name is optional
        if (input != null && !input.trim().isEmpty()) {
            userSession.setMiddleName(input.trim());
        }

        // Create user account
        try {
            User user = createUserFromSession(userSession);
            userSession.setCurrentStep("main_menu");
            
            log.info("User created successfully: {} {} (Phone: {})", 
                    user.getFirstName(), user.getLastName(), user.getPhoneNumber());
            
            return languageService.getMessage(language, "registration_success") + "\n" +
                    languageService.getMessage(language, "main_menu");
                    
        } catch (Exception e) {
            log.error("Error creating user", e);
            userSession.setCurrentStep("first_name");
            return languageService.getMessage(language, "registration_error") + "\n" +
                    languageService.getMessage(language, "enter_first_name");
        }
    }

    private String handleMainMenuSelection(UserSession userSession, String input) {
        String language = userSession.getLanguage();

        return switch (input) {
            case "1" -> showIssueCreationMenu(userSession);
            case "2" -> {
                userSession.setCurrentStep("issue_tracking");
                yield languageService.getMessage(language, "enter_ticket_id");
            }
            case "3" -> languageService.getMessage(language, "feature_coming_soon"); // View Announcements
            case "4" -> languageService.getMessage(language, "help");
            case "5" -> {
                userSession.setCurrentStep("language_selection");
                yield languageService.getMessage("en", "welcome");
            }
            default -> languageService.getMessage(language, "invalid_option") + "\n" +
                    languageService.getMessage(language, "main_menu");
        };
    }

    private User createUserFromSession(UserSession userSession) {
        // Generate dummy email
        String email = generateDummyEmail(userSession.getFirstName(), userSession.getLastName());
        
        // Generate random password
        String password = UUID.randomUUID().toString().substring(0, 8);
        
        // Create user registration request
        UserRegistrationRequestDto registrationRequest = new UserRegistrationRequestDto();
        registrationRequest.setFirstName(userSession.getFirstName());
        registrationRequest.setLastName(userSession.getLastName());
        registrationRequest.setMiddleName(userSession.getMiddleName());
        registrationRequest.setPhoneNumber(userSession.getPhoneNumber());
        registrationRequest.setEmail(email);
        registrationRequest.setPassword(password);
        registrationRequest.setLanguage(mapLanguageCodeToEnum(userSession.getLanguage()));
        registrationRequest.setRole(Role.CITIZEN);

        // Create user through service
        return userService.createUser(registrationRequest);
    }

    private String generateDummyEmail(String firstName, String lastName) {
        String baseEmail = (firstName + "." + lastName).toLowerCase()
                .replaceAll("[^a-zA-Z0-9]", "")
                .substring(0, Math.min(20, (firstName + lastName).length()));
        
        return baseEmail + "@citizen.ces.local";
    }

    // Issue creation and tracking methods
    private String handleIssueCreation(UserSession userSession, String input, String[] allInputs) {
        String language = userSession.getLanguage();
        
        if (allInputs.length == 1) {
            // Show issue categories
            userSession.setCurrentStep("issue_creation");
            return languageService.getMessage(language, "select_issue_category");
        }
        
        // Handle category selection
        if (allInputs.length == 2) {
            if (input.matches("[1-6]")) {
                userSession.setIssueCategory(input);
                userSession.setCurrentStep("issue_category");
                return languageService.getMessage(language, "select_issue_description");
            } else {
                return languageService.getMessage(language, "invalid_option") + "\n" +
                        languageService.getMessage(language, "select_issue_category");
            }
        }
        
        // Handle description selection
        if (allInputs.length == 3) {
            if (input.matches("[1-5]")) {
                userSession.setIssueDescription(input);
                userSession.setCurrentStep("issue_description");
                return createIssueFromSession(userSession);
            } else {
                return languageService.getMessage(language, "invalid_option") + "\n" +
                        languageService.getMessage(language, "select_issue_description");
            }
        }
        
        return languageService.getMessage(language, "invalid_input") + "\n" +
                languageService.getMessage(language, "main_menu");
    }

    private String handleIssueCategory(UserSession userSession, String input) {
        String language = userSession.getLanguage();
        
        if (input.matches("[1-6]")) {
            userSession.setIssueCategory(input);
            userSession.setCurrentStep("issue_description");
            return languageService.getMessage(language, "select_issue_description");
        } else {
            return languageService.getMessage(language, "invalid_option") + "\n" +
                    languageService.getMessage(language, "select_issue_description");
        }
    }

    private String handleIssueDescription(UserSession userSession, String input) {
        String language = userSession.getLanguage();
        
        if (input.matches("[1-5]")) {
            userSession.setIssueDescription(input);
            return createIssueFromSession(userSession);
        } else {
            return languageService.getMessage(language, "invalid_option") + "\n" +
                    languageService.getMessage(language, "select_issue_description");
        }
    }

    private String handleIssueTracking(UserSession userSession, String input) {
        String language = userSession.getLanguage();
        userSession.setCurrentStep("enter_ticket_id");
        return languageService.getMessage(language, "enter_ticket_id");
    }

    private String handleTicketIdInput(UserSession userSession, String input) {
        String language = userSession.getLanguage();
        
        if (input == null || input.trim().isEmpty()) {
            return languageService.getMessage(language, "invalid_ticket_id") + "\n" +
                    languageService.getMessage(language, "enter_ticket_id");
        }
        
        try {
            // Find issue by ticket ID
            String ticketId = input.trim();
            // This would need to be implemented in IssueService
            // For now, return a placeholder message
            return languageService.getMessage(language, "issue_status_placeholder", ticketId);
        } catch (Exception e) {
            log.error("Error tracking issue", e);
            return languageService.getMessage(language, "issue_tracking_error") + "\n" +
                    languageService.getMessage(language, "main_menu");
        }
    }

    private String createIssueFromSession(UserSession userSession) {
        String language = userSession.getLanguage();
        
        try {
            // Create issue request
            IssueRequestDto issueRequest = new IssueRequestDto();
            issueRequest.setTitle(userSession.getIssueCategory());
            issueRequest.setDescription(userSession.getIssueDescription());
            issueRequest.setLanguage(mapLanguageCodeToEnum(userSession.getLanguage()));
            issueRequest.setIssueType(IssueType.NEGATIVE_ISSUE);
            issueRequest.setCreatedById(getCurrentUserId(userSession.getPhoneNumber()));
            
            // Create issue through service
            IssueResponseDto createdIssue = issueService.createIssue(issueRequest, getCurrentUserId(userSession.getPhoneNumber()));
            
            // Reset issue session data
            userSession.setIssueCategory(null);
            userSession.setIssueDescription(null);
            userSession.setCurrentStep("main_menu");
            
            log.info("Issue created successfully: {} (Ticket: {})", 
                    createdIssue.getTitle(), createdIssue.getTicketId());
            
            return languageService.getMessage(language, "issue_created_success", 
                    createdIssue.getTicketId(), createdIssue.getTitle());
                    
        } catch (Exception e) {
            log.error("Error creating issue", e);
            userSession.setCurrentStep("issue_creation");
            return languageService.getMessage(language, "issue_creation_error") + "\n" +
                    languageService.getMessage(language, "select_issue_category");
        }
    }

    private Long getCurrentUserId(String phoneNumber) {
        return userRepository.findByPhoneNumber(phoneNumber)
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Language mapLanguageCodeToEnum(String languageCode) {
        log.debug("Mapping language code '{}' to enum", languageCode);
        Language result = switch (languageCode.toLowerCase()) {
            case "en" -> Language.ENGLISH;
            case "rw" -> Language.KINYARWANDA;
            case "fr" -> Language.FRENCH;
            default -> Language.ENGLISH; // fallback to English
        };
        log.debug("Mapped '{}' to {}", languageCode, result);
        return result;
    }

    private String mapLanguageEnumToCode(Language language) {
        log.debug("Mapping language enum '{}' to code", language);
        String result = switch (language) {
            case ENGLISH -> "en";
            case KINYARWANDA -> "rw";
            case FRENCH -> "fr";
        };
        log.debug("Mapped '{}' to '{}'", language, result);
        return result;
    }

    // Inner class for USSD session management
    public static class UserSession {
        private String sessionId;
        private String phoneNumber;
        private String currentStep;
        private String language;
        private String firstName;
        private String lastName;
        private String middleName;
        private String issueCategory;
        private String issueDescription;
        private long lastActivityTime; // Add timestamp for session cleanup

        // Getters and Setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        
        public String getPhoneNumber() { return phoneNumber; }
        public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
        
        public String getCurrentStep() { return currentStep; }
        public void setCurrentStep(String currentStep) { 
            this.currentStep = currentStep; 
            this.lastActivityTime = System.currentTimeMillis();
        }
        
        public String getLanguage() { return language; }
        public void setLanguage(String language) { 
            this.language = language; 
            this.lastActivityTime = System.currentTimeMillis();
        }
        
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { 
            this.firstName = firstName; 
            this.lastActivityTime = System.currentTimeMillis();
        }
        
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { 
            this.lastName = lastName; 
            this.lastActivityTime = System.currentTimeMillis();
        }
        
        public String getMiddleName() { return middleName; }
        public void setMiddleName(String middleName) { 
            this.middleName = middleName; 
            this.lastActivityTime = System.currentTimeMillis();
        }
        
        public String getIssueCategory() { return issueCategory; }
        public void setIssueCategory(String issueCategory) { 
            this.issueCategory = issueCategory; 
            this.lastActivityTime = System.currentTimeMillis();
        }
        
        public String getIssueDescription() { return issueDescription; }
        public void setIssueDescription(String issueDescription) { 
            this.issueDescription = issueDescription; 
            this.lastActivityTime = System.currentTimeMillis();
        }

        public long getLastActivityTime() { return lastActivityTime; }
        public void setLastActivityTime(long lastActivityTime) { this.lastActivityTime = lastActivityTime; }
    }

    // Method to clean up old sessions (call this periodically in production)
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    public void cleanupOldSessions() {
        long currentTime = System.currentTimeMillis();
        long sessionTimeout = 30 * 60 * 1000; // 30 minutes
        
        userSessions.entrySet().removeIf(entry -> {
            UserSession session = entry.getValue();
            if (currentTime - session.getLastActivityTime() > sessionTimeout) {
                log.info("Cleaning up old session: {} for phone: {}", session.getSessionId(), session.getPhoneNumber());
                return true;
            }
            return false;
        });
        
        log.info("Session cleanup completed. Active sessions: {}", userSessions.size());
    }

    // Method to get session statistics (useful for monitoring)
    public Map<String, Object> getSessionStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSessions", userSessions.size());
        stats.put("sessionsByLanguage", userSessions.values().stream()
                .collect(Collectors.groupingBy(s -> s.getLanguage(), Collectors.counting())));
        stats.put("sessionsByStep", userSessions.values().stream()
                .collect(Collectors.groupingBy(s -> s.getCurrentStep(), Collectors.counting())));
        return stats;
    }

    // Method to reset a user's session (useful for production troubleshooting)
    public String resetUserSession(String phoneNumber) {
        // Remove all sessions for this phone number
        userSessions.entrySet().removeIf(entry -> 
            entry.getValue().getPhoneNumber().equals(phoneNumber));
        
        log.info("Reset session for phone number: {}", phoneNumber);
        return "Session reset successfully for " + phoneNumber;
    }

    // Method to get session info for debugging
    public Map<String, Object> getSessionInfo(String sessionId) {
        UserSession session = userSessions.get(sessionId);
        if (session == null) {
            return Map.of("error", "Session not found");
        }
        
        Map<String, Object> info = new HashMap<>();
        info.put("sessionId", session.getSessionId());
        info.put("phoneNumber", session.getPhoneNumber());
        info.put("currentStep", session.getCurrentStep());
        info.put("language", session.getLanguage());
        info.put("firstName", session.getFirstName());
        info.put("lastName", session.getLastName());
        info.put("lastActivityTime", session.getLastActivityTime());
        info.put("issueCategory", session.getIssueCategory());
        info.put("issueDescription", session.getIssueDescription());
        
        return info;
    }
}
