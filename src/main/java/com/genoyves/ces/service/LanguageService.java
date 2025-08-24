package com.genoyves.ces.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class LanguageService {

    private final Map<String, Map<String, String>> messages;

    public LanguageService() {
        this.messages = new HashMap<>();
        initializeMessages();
    }

    private void initializeMessages() {
        // English messages
        Map<String, String> englishMessages = new HashMap<>();
        englishMessages.put("welcome", "CON Welcome to Citizen Engagement System!\nPlease select your language:\n1. English\n2. Kinyarwanda\n3. French");
        englishMessages.put("enter_first_name", "CON Please enter your first name:");
        englishMessages.put("enter_last_name", "CON Please enter your last name:");
        englishMessages.put("enter_middle_name_optional", "CON Please enter your middle name (optional):\nPress # to skip");
        englishMessages.put("main_menu", "CON Welcome to CES!\n1. Report Issue\n2. Track Issue\n3. View Announcements\n4. Help\n5. Change Language");
        englishMessages.put("registration_success", "END Registration successful!");
        englishMessages.put("registration_error", "CON Registration failed. Please try again.");
        englishMessages.put("welcome_back", "END Welcome back %s!");
        englishMessages.put("feature_coming_soon", "CON This feature is coming soon!");
        englishMessages.put("help", "END Help: Use this service to engage with your community. Follow the prompts to navigate through the system.");
        englishMessages.put("invalid_option", "CON Invalid option. Please try again:");
        englishMessages.put("invalid_first_name", "CON Please enter a valid first name.");
        englishMessages.put("invalid_last_name", "CON Please enter a valid last name.");
        englishMessages.put("issue_creation_menu", "CON Report an Issue:\n1. Health\n2. Security\n3. Infrastructure\n4. Education\n5. Environment\n6. Other");
        englishMessages.put("select_issue_category", "CON Please select issue category:\n1. Health\n2. Security\n3. Infrastructure\n4. Education\n5. Environment\n6. Other");
        englishMessages.put("select_issue_description", "CON Please select description:\n1. Poor service quality\n2. Safety concerns\n3. Maintenance needed\n4. Access issues\n5. Other");
        englishMessages.put("issue_created_success", "END Issue created successfully!\nTicket ID: %s\nCategory: %s\nPlease save this ticket ID to track your issue.");
        englishMessages.put("issue_creation_error", "CON Failed to create issue. Please try again.");
        englishMessages.put("enter_ticket_id", "CON Please enter your ticket ID:");
        englishMessages.put("invalid_ticket_id", "CON Invalid ticket ID. Please try again.");
        englishMessages.put("issue_status_placeholder", "END Issue Status for Ticket: %s\nStatus: Under Review\nResponse: Your issue is being processed. We will contact you soon.");
        englishMessages.put("issue_tracking_error", "CON Error tracking issue. Please try again.");
        englishMessages.put("invalid_input", "CON Invalid input. Please try again.");

        // Kinyarwanda messages
        Map<String, String> kinyarwandaMessages = new HashMap<>();
        kinyarwandaMessages.put("welcome", "CON Murakaza neza kuri Sisitemu yo Guhuza Abaturage!\nHitamo ururimi rwawe:\n1. Icyongereza\n2. Ikinyarwanda\n3. Igifaransa");
        kinyarwandaMessages.put("enter_first_name", "CON Nyamuneka andika izina ryawe rya mbere:");
        kinyarwandaMessages.put("enter_last_name", "CON Nyamuneka andika izina ryawe rya nyuma:");
        kinyarwandaMessages.put("enter_middle_name_optional", "CON Nyamuneka andika izina ryawe rya hagati (ntiby'uburenganzira):\nKanda # kugira ngo ureke");
        kinyarwandaMessages.put("main_menu", "CON Murakaza neza kuri CES!\n1. Menya Ikibazo\n2. Reba Ikibazo\n3. Reba Amatangazo\n4. Ubufasha\n5. Hindura Ururimi");
        kinyarwandaMessages.put("registration_success", "END Kwiyandikisha byagenze neza!");
        kinyarwandaMessages.put("registration_error", "CON Kwiyandikisha byanze. Nyamuneka ongera ugerageze.");
        kinyarwandaMessages.put("welcome_back", "END Murakaza neza %s!");
        kinyarwandaMessages.put("feature_coming_soon", "CON Iki gikorwa kiza vuba!");
        kinyarwandaMessages.put("help", "END Ubufasha: Koresha iki gikorwa kugira ngo uhuze na komine yawe. Kurikiza ibikubiye kugira ngo ugenzurure muri sisitemu.");
        kinyarwandaMessages.put("invalid_option", "CON Ihitamo ridafite. Nyamuneka ongera ugerageze:");
        kinyarwandaMessages.put("invalid_first_name", "CON Nyamuneka andika izina rya mbere rifite.");
        kinyarwandaMessages.put("invalid_last_name", "CON Nyamuneka andika izina rya nyuma rifite.");
        kinyarwandaMessages.put("issue_creation_menu", "CON Menya Ikibazo:\n1. Ubuzima\n2. Ubwishingizi\n3. Ibikorwa\n4. Amashuri\n5. Ibidukikije\n6. Ibindi");
        kinyarwandaMessages.put("select_issue_category", "CON Hitamo ubwoko bw'ikibazo:\n1. Ubuzima\n2. Ubwishingizi\n3. Ibikorwa\n4. Amashuri\n5. Ibidukikije\n6. Ibindi");
        kinyarwandaMessages.put("select_issue_description", "CON Hitamo uko ubyandika:\n1. Serivisi mbi\n2. Ibibazo by'umutekano\n3. Gukosora ibikenewe\n4. Ibibazo byo kujya\n5. Ibindi");
        kinyarwandaMessages.put("issue_created_success", "END Ikibazo cyanditswe neza!\nTicket ID: %s\nUbwoko: %s\nNyamuneka bika iyi ticket ID kugira ngo urebe ikibazo cyawe.");
        kinyarwandaMessages.put("issue_creation_error", "CON Kutandika ikibazo byanze. Nyamuneka ongera ugerageze.");
        kinyarwandaMessages.put("enter_ticket_id", "CON Nyamuneka andika ticket ID yawe:");
        kinyarwandaMessages.put("invalid_ticket_id", "CON Ticket ID idafite. Nyamuneka ongera ugerageze.");
        kinyarwandaMessages.put("issue_status_placeholder", "END Icyerekezo cy'ikibazo kuri Ticket: %s\nIcyerekezo: Birararebwa\nIgisubizo: Ikibazo cyawe gikora. Tuzakumenyesha vuba.");
        kinyarwandaMessages.put("issue_tracking_error", "CON Ikosa mu gusuzuma ikibazo. Nyamuneka ongera ugerageze.");
        kinyarwandaMessages.put("invalid_input", "CON Ibyandika bidafite. Nyamuneka ongera ugerageze.");

        // French messages
        Map<String, String> frenchMessages = new HashMap<>();
        frenchMessages.put("welcome", "CON Bienvenue au Système d'Engagement Citoyen!\nVeuillez sélectionner votre langue:\n1. Anglais\n2. Kinyarwanda\n3. Français");
        frenchMessages.put("enter_first_name", "CON Veuillez entrer votre prénom:");
        frenchMessages.put("enter_last_name", "CON Veuillez entrer votre nom de famille:");
        frenchMessages.put("enter_middle_name_optional", "CON Veuillez entrer votre nom du milieu (optionnel):\nAppuyez sur # pour passer");
        frenchMessages.put("main_menu", "CON Bienvenue au CES!\n1. Signaler un Problème\n2. Suivre un Problème\n3. Voir les Annonces\n4. Aide\n5. Changer de Langue");
        frenchMessages.put("registration_success", "END Inscription réussie!");
        frenchMessages.put("registration_error", "CON L'inscription a échoué. Veuillez réessayer.");
        frenchMessages.put("welcome_back", "END Bon retour %s!");
        frenchMessages.put("feature_coming_soon", "CON Cette fonctionnalité arrive bientôt!");
        frenchMessages.put("help", "END Aide: Utilisez ce service pour vous engager avec votre communauté. Suivez les instructions pour naviguer dans le système.");
        frenchMessages.put("invalid_option", "CON Option invalide. Veuillez réessayer:");
        frenchMessages.put("invalid_first_name", "CON Veuillez entrer un prénom valide.");
        frenchMessages.put("invalid_last_name", "CON Veuillez entrer un nom de famille valide.");
        frenchMessages.put("issue_creation_menu", "CON Signaler un Problème:\n1. Santé\n2. Sécurité\n3. Infrastructure\n4. Éducation\n5. Environnement\n6. Autre");
        frenchMessages.put("select_issue_category", "CON Veuillez sélectionner la catégorie:\n1. Santé\n2. Sécurité\n3. Infrastructure\n4. Éducation\n5. Environnement\n6. Autre");
        frenchMessages.put("select_issue_description", "CON Veuillez sélectionner la description:\n1. Mauvaise qualité de service\n2. Problèmes de sécurité\n3. Maintenance nécessaire\n4. Problèmes d'accès\n5. Autre");
        frenchMessages.put("issue_created_success", "END Problème créé avec succès!\nNuméro de ticket: %s\nCatégorie: %s\nVeuillez sauvegarder ce numéro de ticket pour suivre votre problème.");
        frenchMessages.put("issue_creation_error", "CON Échec de la création du problème. Veuillez réessayer.");
        frenchMessages.put("enter_ticket_id", "CON Veuillez entrer votre numéro de ticket:");
        frenchMessages.put("invalid_ticket_id", "CON Numéro de ticket invalide. Veuillez réessayer.");
        frenchMessages.put("issue_status_placeholder", "END Statut du problème pour le ticket: %s\nStatut: En cours d'examen\nRéponse: Votre problème est en cours de traitement. Nous vous contacterons bientôt.");
        frenchMessages.put("issue_tracking_error", "CON Erreur lors du suivi du problème. Veuillez réessayer.");
        frenchMessages.put("invalid_input", "CON Entrée invalide. Veuillez réessayer.");

        messages.put("en", englishMessages);
        messages.put("rw", kinyarwandaMessages);
        messages.put("fr", frenchMessages);
    }

    public String getMessage(String language, String key, Object... args) {
        String message = messages.getOrDefault(language, messages.get("en"))
                .getOrDefault(key, messages.get("en").get(key));
        return args.length > 0 ? String.format(message, args) : message;
    }

    // Overloaded method for single argument
    public String getMessage(String language, String key, String arg) {
        return getMessage(language, key, (Object) arg);
    }

    public String getLanguageFromChoice(String choice) {
        return switch (choice) {
            case "1" -> "en";
            case "2" -> "rw";
            case "3" -> "fr";
            default -> "en";
        };
    }
}
