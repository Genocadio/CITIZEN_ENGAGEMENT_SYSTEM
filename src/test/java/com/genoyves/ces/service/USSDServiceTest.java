package com.genoyves.ces.service;

import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Language;
import com.genoyves.ces.enums.Role;
import com.genoyves.ces.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.genoyves.ces.dto.request.UserRegistrationRequestDto;
import com.genoyves.ces.dto.response.UserResponseDto;

@ExtendWith(MockitoExtension.class)
class USSDServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private LanguageService languageService;

    @InjectMocks
    private USSDService ussdService;

    @BeforeEach
    void setUp() {
        // Setup default language service responses
        when(languageService.getMessage("en", "welcome"))
                .thenReturn("CON Welcome to Citizen Engagement System!\nPlease select your language:\n1. English\n2. Kinyarwanda\n3. French");
        when(languageService.getMessage("en", "enter_first_name"))
                .thenReturn("CON Please enter your first name:");
        when(languageService.getMessage("en", "enter_last_name"))
                .thenReturn("CON Please enter your last name:");
        when(languageService.getMessage("en", "enter_middle_name_optional"))
                .thenReturn("CON Please enter your middle name (optional):\nPress # to skip");
        when(languageService.getMessage("en", "main_menu"))
                .thenReturn("CON Welcome to CES!\n1. Report Issue\n2. View Announcements\n3. Participate in Polls\n4. Help\n5. Change Language");
        when(languageService.getMessage("en", "registration_success"))
                .thenReturn("END Registration successful!");
        when(languageService.getMessage("en", "welcome_back", "John"))
                .thenReturn("END Welcome back John!");
        when(languageService.getLanguageFromChoice("1"))
                .thenReturn("en");
    }

    @Test
    void testFirstTimeUserShowsLanguageSelection() {
        // Arrange
        String sessionId = "test123";
        String phoneNumber = "+250123456789";
        String text = "";

        when(userRepository.findByPhoneNumber(phoneNumber))
                .thenReturn(Optional.empty());

        // Act
        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);

        // Assert
        assertTrue(response.contains("Welcome to Citizen Engagement System"));
        assertTrue(response.contains("Please select your language"));
        verify(languageService).getMessage("en", "welcome");
    }

    @Test
    void testExistingUserShowsWelcomeBack() {
        // Arrange
        String sessionId = "test123";
        String phoneNumber = "+250123456789";
        String text = "";

        User existingUser = new User();
        existingUser.setFirstName("John");
        existingUser.setLanguage(Language.ENGLISH);

        when(userRepository.findByPhoneNumber(phoneNumber))
                .thenReturn(Optional.of(existingUser));

        // Act
        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);

        // Assert
        assertTrue(response.contains("Welcome back John"));
        verify(languageService).getMessage("en", "welcome_back", "John");
    }

    @Test
    void testLanguageSelection() {
        // Arrange
        String sessionId = "test123";
        String phoneNumber = "+250123456789";
        String text = "1";

        when(userRepository.findByPhoneNumber(phoneNumber))
                .thenReturn(Optional.empty());

        // Act
        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);

        // Assert
        assertTrue(response.contains("Please enter your first name"));
        verify(languageService).getMessage("en", "enter_first_name");
    }

    @Test
    void testFirstNameInput() {
        // Arrange
        String sessionId = "test123";
        String phoneNumber = "+250123456789";
        String text = "1*John";

        when(userRepository.findByPhoneNumber(phoneNumber))
                .thenReturn(Optional.empty());

        // Act
        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);

        // Assert
        assertTrue(response.contains("Please enter your last name"));
        verify(languageService).getMessage("en", "enter_last_name");
    }

    @Test
    void testLastNameInput() {
        // Arrange
        String sessionId = "test123";
        String phoneNumber = "+250123456789";
        String text = "1*John*Doe";

        when(userRepository.findByPhoneNumber(phoneNumber))
                .thenReturn(Optional.empty());

        // Act
        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);

        // Assert
        assertTrue(response.contains("Please enter your middle name (optional)"));
        verify(languageService).getMessage("en", "enter_middle_name_optional");
    }

    @Test
    void testCompleteRegistration() {
        // Arrange
        String sessionId = "test123";
        String phoneNumber = "+250123456789";
        String text = "1*John*Doe*#";

        when(userRepository.findByPhoneNumber(phoneNumber))
                .thenReturn(Optional.empty());

        User createdUser = new User();
        createdUser.setFirstName("John");
        createdUser.setLastName("Doe");
        createdUser.setPhoneNumber(phoneNumber);
        createdUser.setLanguage(Language.ENGLISH);
        createdUser.setRole(Role.CITIZEN);

        when(userService.createUser(any(UserRegistrationRequestDto.class)))
                .thenReturn(createdUser);

        // Act
        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);

        // Assert
        assertTrue(response.contains("Registration successful"));
        assertTrue(response.contains("Welcome to CES"));
        verify(userService).createUser(any(UserRegistrationRequestDto.class));
    }

    @Test
    void testInvalidLanguageSelection() {
        // Arrange
        String sessionId = "test123";
        String phoneNumber = "+250123456789";
        String text = "5"; // Invalid option

        when(userRepository.findByPhoneNumber(phoneNumber))
                .thenReturn(Optional.empty());

        when(languageService.getMessage("en", "invalid_option"))
                .thenReturn("CON Invalid option. Please try again:");
        when(languageService.getMessage("en", "welcome"))
                .thenReturn("CON Welcome to Citizen Engagement System!\nPlease select your language:\n1. English\n2. Kinyarwanda\n3. French");

        // Act
        String response = ussdService.processUSSDRequest(sessionId, phoneNumber, text);

        // Assert
        assertTrue(response.contains("Invalid option"));
        assertTrue(response.contains("Welcome to Citizen Engagement System"));
    }
}
