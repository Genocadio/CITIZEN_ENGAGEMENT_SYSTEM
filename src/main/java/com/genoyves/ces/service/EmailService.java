package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.EmailRequestDto;
import com.genoyves.ces.dto.response.EmailResponseDto;
import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.Response;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.EmailStatus;
import com.genoyves.ces.enums.IssueStatus;
import com.genoyves.ces.enums.Language;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Async;

import java.util.Properties;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    @Value("${spring.mail.host:smtp.gmail.com}")
    private String mailHost;

    @Value("${spring.mail.port:587}")
    private int mailPort;

    @Value("${spring.mail.username}")
    private String mailUsername;

    @Value("${spring.mail.password}")
    private String mailPassword;

    @Value("${spring.mail.from}")
    private String fromEmail;

    private JavaMailSender mailSender;

    private JavaMailSender getMailSender() {
        if (mailSender == null) {
            JavaMailSenderImpl sender = new JavaMailSenderImpl();
            sender.setHost(mailHost);
            sender.setPort(mailPort);
            sender.setUsername(mailUsername);
            sender.setPassword(mailPassword);

            Properties props = sender.getJavaMailProperties();
            props.put("mail.transport.protocol", "smtp");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.debug", "false");

            mailSender = sender;
        }
        return mailSender;
    }

    public EmailResponseDto sendEmail(EmailRequestDto emailRequest) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(emailRequest.getTo().toArray(new String[0]));
            if (emailRequest.getCc() != null && !emailRequest.getCc().isEmpty()) {
                message.setCc(emailRequest.getCc().toArray(new String[0]));
            }
            if (emailRequest.getBcc() != null && !emailRequest.getBcc().isEmpty()) {
                message.setBcc(emailRequest.getBcc().toArray(new String[0]));
            }
            message.setSubject(emailRequest.getSubject());
            message.setText(emailRequest.getBody());

            getMailSender().send(message);
            log.info("Email sent successfully to: {}", emailRequest.getTo());
            
            return EmailResponseDto.builder()
                    .status(EmailStatus.SENT)
                    .message("Email sent successfully")
                    .build();
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage(), e);
            return EmailResponseDto.builder()
                    .status(EmailStatus.FAILED)
                    .message("Failed to send email: " + e.getMessage())
                    .build();
        }
    }

    @Async("emailTaskExecutor")
    public CompletableFuture<EmailResponseDto> sendIssueCreationEmail(Issue issue, User user) {
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            log.info("User {} has no email, skipping issue creation email", user.getId());
            return CompletableFuture.completedFuture(null);
        }

        try {
            // Determine language: use issue language if available, otherwise user language, fallback to English
            Language language = determineLanguage(issue.getLanguage(), user.getLanguage());
            
            String subject = getIssueCreationSubject(language);
            String body = getIssueCreationBody(issue, language);

            EmailRequestDto emailRequest = EmailRequestDto.builder()
                    .to(java.util.List.of(user.getEmail()))
                    .subject(subject)
                    .body(body)
                    .build();

            EmailResponseDto result = sendEmail(emailRequest);
            log.info("Issue creation email sent successfully to user {}", user.getId());
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            log.error("Failed to send issue creation email to user {}: {}", user.getId(), e.getMessage(), e);
            return CompletableFuture.completedFuture(EmailResponseDto.builder()
                    .status(EmailStatus.FAILED)
                    .message("Failed to send email: " + e.getMessage())
                    .build());
        }
    }

    @Async("emailTaskExecutor")
    public CompletableFuture<EmailResponseDto> sendIssueStatusUpdateEmail(Issue issue, User user, IssueStatus newStatus) {
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            log.info("User {} has no email, skipping status update email", user.getId());
            return CompletableFuture.completedFuture(null);
        }

        try {
            // Determine language: use issue language if available, otherwise user language, fallback to English
            Language language = determineLanguage(issue.getLanguage(), user.getLanguage());
            
            String subject = getIssueStatusUpdateSubject(language, newStatus);
            String body = getIssueStatusUpdateBody(issue, language, newStatus);

            EmailRequestDto emailRequest = EmailRequestDto.builder()
                    .to(java.util.List.of(user.getEmail()))
                    .subject(subject)
                    .body(body)
                    .build();

            EmailResponseDto result = sendEmail(emailRequest);
            log.info("Issue status update email sent successfully to user {}", user.getId());
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            log.error("Failed to send issue status update email to user {}: {}", user.getId(), e.getMessage(), e);
            return CompletableFuture.completedFuture(EmailResponseDto.builder()
                    .status(EmailStatus.FAILED)
                    .message("Failed to send email: " + e.getMessage())
                    .build());
        }
    }

    @Async("emailTaskExecutor")
    public CompletableFuture<EmailResponseDto> sendIssueResponseEmail(Issue issue, Response response, User user) {
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            log.info("User {} has no email, skipping response email", user.getId());
            return CompletableFuture.completedFuture(null);
        }

        try {
            // Determine language: use issue language if available, otherwise user language, fallback to English
            Language language = determineLanguage(issue.getLanguage(), user.getLanguage());
            
            String subject = getIssueResponseSubject(language);
            String body = getIssueResponseBody(issue, response, language);

            EmailRequestDto emailRequest = EmailRequestDto.builder()
                    .to(java.util.List.of(user.getEmail()))
                    .subject(subject)
                    .body(body)
                    .build();

            EmailResponseDto result = sendEmail(emailRequest);
            log.info("Issue response email sent successfully to user {}", user.getId());
            return CompletableFuture.completedFuture(result);
        } catch (Exception e) {
            log.error("Failed to send issue response email to user {}: {}", user.getId(), e.getMessage(), e);
            return CompletableFuture.completedFuture(EmailResponseDto.builder()
                    .status(EmailStatus.FAILED)
                    .message("Failed to send email: " + e.getMessage())
                    .build());
        }
    }

    /**
     * Determine the language to use for email communication.
     * Priority: Issue language > User language > English (default)
     */
    private Language determineLanguage(Language issueLanguage, Language userLanguage) {
        if (issueLanguage != null) {
            return issueLanguage;
        }
        if (userLanguage != null) {
            return userLanguage;
        }
        log.info("No language specified for issue or user, defaulting to English");
        return Language.ENGLISH;
    }

    private String getIssueCreationSubject(Language language) {
        switch (language) {
            case FRENCH:
                return "Votre problème a été créé - Ticket créé";
            case KINYARWANDA:
                return "Ikibazo cyawe cyashyizweho - Tiketi yashyizweho";
            default:
                return "Your issue has been created - Ticket created";
        }
    }

    private String getIssueCreationBody(Issue issue, Language language) {
        switch (language) {
            case FRENCH:
                return String.format("""
                    Bonjour,
                    
                    Votre problème a été créé avec succès.
                    
                    Détails du problème:
                    - Titre: %s
                    - Description: %s
                    - Numéro de ticket: %s
                    - Statut: %s
                    - Date de création: %s
                    
                    Vous pouvez suivre l'état de votre problème en utilisant ce numéro de ticket.
                    
                    Cordialement,
                    L'équipe CES
                    """, 
                    issue.getTitle(), 
                    issue.getDescription(), 
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    getStatusInLanguage(issue.getIssueStatus(), Language.FRENCH),
                    issue.getCreatedAt().toString()
                );
            case KINYARWANDA:
                return String.format("""
                    Mwaramutse,
                    
                    Ikibazo cyawe cyashyizweho neza.
                    
                    Ibisobanura by'ikibazo:
                    - Umutekano: %s
                    - Ibisobanura: %s
                    - Inomero y'ikibazo: %s
                    - Imimerere: %s
                    - Itariki yashyizweho: %s
                    
                    Urashobora gukurikirana imimerere y'ikibazo cyawe ukoresheje iyi nomero.
                    
                    Uwumva,
                    Ikipe ya CES
                    """, 
                    issue.getTitle(), 
                    issue.getDescription(), 
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    getStatusInLanguage(issue.getIssueStatus(), Language.KINYARWANDA),
                    issue.getCreatedAt().toString()
                );
            default:
                return String.format("""
                    Hello,
                    
                    Your issue has been created successfully.
                    
                    Issue Details:
                    - Title: %s
                    - Description: %s
                    - Ticket Number: %s
                    - Status: %s
                    - Created Date: %s
                    
                    You can track the status of your issue using this ticket number.
                    
                    Best regards,
                    CES Team
                    """, 
                    issue.getTitle(), 
                    issue.getDescription(), 
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    getStatusInLanguage(issue.getIssueStatus(), Language.ENGLISH),
                    issue.getCreatedAt().toString()
                );
        }
    }

    private String getIssueStatusUpdateSubject(Language language, IssueStatus status) {
        switch (language) {
            case FRENCH:
                return "Mise à jour du statut de votre problème";
            case KINYARWANDA:
                return "Guhindura imimerere y'ikibazo cyawe";
            default:
                return "Your issue status has been updated";
        }
    }

    private String getIssueStatusUpdateBody(Issue issue, Language language, IssueStatus newStatus) {
        switch (language) {
            case FRENCH:
                return String.format("""
                    Bonjour,
                    
                    Le statut de votre problème a été mis à jour.
                    
                    Détails du problème:
                    - Titre: %s
                    - Numéro de ticket: %s
                    - Nouveau statut: %s
                    - Date de mise à jour: %s
                    
                    %s
                    
                    Cordialement,
                    L'équipe CES
                    """, 
                    issue.getTitle(),
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    getStatusInLanguage(newStatus, Language.FRENCH),
                    issue.getLastStatusUpdateTime().toString(),
                    getStatusSpecificMessage(newStatus, Language.FRENCH)
                );
            case KINYARWANDA:
                return String.format("""
                    Mwaramutse,
                    
                    Imimerere y'ikibazo cyawe yahindutse.
                    
                    Ibisobanura by'ikibazo:
                    - Umutekano: %s
                    - Inomero y'ikibazo: %s
                    - Imimerere nshya: %s
                    - Itariki yahindutse: %s
                    
                    %s
                    
                    Uwumva,
                    Ikipe ya CES
                    """, 
                    issue.getTitle(),
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    getStatusInLanguage(newStatus, Language.KINYARWANDA),
                    issue.getLastStatusUpdateTime().toString(),
                    getStatusSpecificMessage(newStatus, Language.KINYARWANDA)
                );
            default:
                return String.format("""
                    Hello,
                    
                    Your issue status has been updated.
                    
                    Issue Details:
                    - Title: %s
                    - Ticket Number: %s
                    - New Status: %s
                    - Update Date: %s
                    
                    %s
                    
                    Best regards,
                    CES Team
                    """, 
                    issue.getTitle(),
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    getStatusInLanguage(newStatus, Language.ENGLISH),
                    issue.getLastStatusUpdateTime().toString(),
                    getStatusSpecificMessage(newStatus, Language.ENGLISH)
                );
        }
    }

    private String getIssueResponseSubject(Language language) {
        switch (language) {
            case FRENCH:
                return "Réponse à votre problème";
            case KINYARWANDA:
                return "Igisubizo ku kibazo cyawe";
            default:
                return "Response to your issue";
        }
    }

    private String getIssueResponseBody(Issue issue, Response response, Language language) {
        switch (language) {
            case FRENCH:
                return String.format("""
                    Bonjour,
                    
                    Une réponse a été apportée à votre problème.
                    
                    Détails du problème:
                    - Titre: %s
                    - Numéro de ticket: %s
                    
                    Réponse:
                    %s
                    
                    Date de réponse: %s
                    
                    Cordialement,
                    L'équipe CES
                    """, 
                    issue.getTitle(),
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    response.getMessage(),
                    response.getCreatedAt().toString()
                );
            case KINYARWANDA:
                return String.format("""
                    Mwaramutse,
                    
                    Igisubizo cyashyizweho ku kibazo cyawe.
                    
                    Ibisobanura by'ikibazo:
                    - Umutekano: %s
                    - Inomero y'ikibazo: %s
                    
                    Igisubizo:
                    %s
                    
                    Itariki y'igisubizo: %s
                    
                    Uwumva,
                    Ikipe ya CES
                    """, 
                    issue.getTitle(),
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    response.getMessage(),
                    response.getCreatedAt().toString()
                );
            default:
                return String.format("""
                    Hello,
                    
                    A response has been provided to your issue.
                    
                    Issue Details:
                    - Title: %s
                    - Ticket Number: %s
                    
                    Response:
                    %s
                    
                    Response Date: %s
                    
                    Best regards,
                    CES Team
                    """, 
                    issue.getTitle(),
                    issue.getTicketId() != null ? issue.getTicketId() : "N/A",
                    response.getMessage(),
                    response.getCreatedAt().toString()
                );
        }
    }

    private String getStatusInLanguage(IssueStatus status, Language language) {
        switch (language) {
            case FRENCH:
                switch (status) {
                    case RECEIVED: return "Reçu";
                    case ESCALATED: return "Escaladé";
                    case WAITING_FOR_USER_RESPONSE: return "En attente de votre réponse";
                    case CLOSED: return "Fermé";
                    case OVERDUE: return "En retard";
                    case RESOLVED: return "Résolu";
                    case IN_PROGRESS: return "En cours";
                    default: return status.name();
                }
            case KINYARWANDA:
                switch (status) {
                    case RECEIVED: return "Yakiriwe";
                    case ESCALATED: return "Yahagijwe";
                    case WAITING_FOR_USER_RESPONSE: return "Ikiteganya igisubizo cyawe";
                    case CLOSED: return "Yafunguwe";
                    case OVERDUE: return "Yarangiye";
                    case RESOLVED: return "Yarangiwe";
                    case IN_PROGRESS: return "Irakora";
                    default: return status.name();
                }
            default:
                return status.name();
        }
    }

    private String getStatusSpecificMessage(IssueStatus status, Language language) {
        switch (language) {
            case FRENCH:
                switch (status) {
                    case ESCALATED: return "Votre problème a été escaladé vers un niveau supérieur pour une résolution plus rapide.";
                    case RESOLVED: return "Votre problème a été résolu avec succès. Merci de nous avoir contactés.";
                    case CLOSED: return "Votre problème a été fermé. Si vous avez d'autres questions, n'hésitez pas à nous contacter.";
                    case IN_PROGRESS: return "Votre problème est actuellement en cours de traitement par notre équipe.";
                    default: return "";
                }
            case KINYARWANDA:
                switch (status) {
                    case ESCALATED: return "Ikibazo cyawe cyahagijwe kuri urwego rwo hejuru kugira ngo kirangirwe vuba.";
                    case RESOLVED: return "Ikibazo cyawe cyarangiwe neza. Urakoze kutwubwira.";
                    case CLOSED: return "Ikibazo cyawe cyafunguwe. Niba ufite ibindi bibazo, ntuzuhe kutwubwira.";
                    case IN_PROGRESS: return "Ikibazo cyawe gikora ubu na ikipe yacu.";
                    default: return "";
                }
            default:
                switch (status) {
                    case ESCALATED: return "Your issue has been escalated to a higher level for faster resolution.";
                    case RESOLVED: return "Your issue has been successfully resolved. Thank you for contacting us.";
                    case CLOSED: return "Your issue has been closed. If you have other questions, feel free to contact us.";
                    case IN_PROGRESS: return "Your issue is currently being processed by our team.";
                    default: return "";
                }
        }
    }
}
