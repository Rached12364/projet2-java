package com.example.cabinetdentaire.services;

import java.io.File;

/**
 * Manager pour gérer les différents services IA
 */
public class AIServiceManager {

    private FreeAIService freeAIService;
    private GoogleAIService googleAIService;
    private OpenAIService openAIService;

    // Type de service IA actuellement sélectionné
    private enum AIServiceType {
        FREE_AI,
        GOOGLE_AI,
        OPENAI
    }

    private AIServiceType currentService = AIServiceType.FREE_AI;

    public AIServiceManager() {
        this.freeAIService = new FreeAIService();
        this.googleAIService = new GoogleAIService();
        this.openAIService = new OpenAIService();
        System.out.println("🚀 Manager des services IA initialisé");
    }

    /**
     * Analyse une image avec le service IA actuellement sélectionné
     */
    public String analyzeImage(File imageFile, String imageType, String patientInfo) {
        switch (currentService) {
            case FREE_AI:
                return freeAIService.analyzeImage(imageFile, imageType, patientInfo);
            case GOOGLE_AI:
                return googleAIService.analyzeImage(imageFile, imageType, patientInfo);
            case OPENAI:
                return openAIService.analyzeImage(imageFile, imageType, patientInfo);
            default:
                return freeAIService.analyzeImage(imageFile, imageType, patientInfo);
        }
    }

    /**
     * Teste la connexion du service actuel
     */
    public boolean testConnection() {
        switch (currentService) {
            case FREE_AI:
                return freeAIService.testConnection();
            case GOOGLE_AI:
                return googleAIService.testConnection();
            case OPENAI:
                return openAIService.testConnection();
            default:
                return freeAIService.testConnection();
        }
    }

    /**
     * Change le service IA actif
     */
    public void setCurrentService(String serviceName) {
        if ("Google Gemini Pro".equalsIgnoreCase(serviceName)) {
            this.currentService = AIServiceType.GOOGLE_AI;
            System.out.println("🔧 Service Google AI sélectionné");
        } else if ("OpenAI GPT-4 Vision".equalsIgnoreCase(serviceName)) {
            this.currentService = AIServiceType.OPENAI;
            System.out.println("🔧 Service OpenAI sélectionné");
        } else {
            this.currentService = AIServiceType.FREE_AI;
            System.out.println("🔧 Service IA gratuit sélectionné");
        }
    }

    /**
     * Retourne le nom du service actuel
     */
    public String getCurrentServiceName() {
        switch (currentService) {
            case FREE_AI:
                return "IA Gratuite (OpenRouter)";
            case GOOGLE_AI:
                return "Google Gemini Pro";
            case OPENAI:
                return "OpenAI GPT-4 Vision";
            default:
                return "IA Gratuite (OpenRouter)";
        }
    }

    /**
     * Retourne la liste des services disponibles
     */
    public static String[] getAvailableServices() {
        return new String[] {
                "IA Gratuite (OpenRouter)",
                "Google Gemini Pro",
                "OpenAI GPT-4 Vision"
        };
    }

    // ===== GETTERS =====

    public FreeAIService getFreeAIService() {
        return freeAIService;
    }

    public GoogleAIService getGoogleAIService() {
        return googleAIService;
    }

    public OpenAIService getOpenAIService() {
        return openAIService;
    }

    /**
     * Efface tous les caches
     */
    public void clearAllCaches() {
        freeAIService.clearCache();
        googleAIService.clearCache();
        openAIService.clearCache();
        System.out.println("🗑️ Tous les caches IA ont été vidés");
    }

    /**
     * Retourne les statistiques des caches
     */
    public String getCacheStatistics() {
        return String.format(
                "📊 Statistiques des caches:\n" +
                        "• IA Gratuite: %d analyses\n" +
                        "• Google AI: %d analyses\n" +
                        "• OpenAI: %d analyses\n" +
                        "• Total: %d analyses",
                freeAIService.getCacheSize(),
                googleAIService.getCacheSize(),
                openAIService.getCacheSize(),
                freeAIService.getCacheSize() + googleAIService.getCacheSize() + openAIService.getCacheSize()
        );
    }

    /**
     * Configure le mode simulation pour tous les services
     */
    public void setAllSimulationModes(boolean enabled) {
        // FreeAIService n'a pas de mode simulation
        googleAIService.setSimulationMode(enabled);
        openAIService.setSimulationMode(enabled);
        System.out.println("🤖 Mode simulation pour tous les services: " +
                (enabled ? "Activé" : "Désactivé"));
    }

    /**
     * Configure le mode simulation pour un service spécifique
     */
    public void setServiceSimulationMode(String serviceName, boolean enabled) {
        switch (serviceName) {
            case "Google Gemini Pro":
                googleAIService.setSimulationMode(enabled);
                System.out.println("🤖 Mode simulation Google AI: " +
                        (enabled ? "Activé" : "Désactivé"));
                break;
            case "OpenAI GPT-4 Vision":
                openAIService.setSimulationMode(enabled);
                System.out.println("🤖 Mode simulation OpenAI: " +
                        (enabled ? "Activé" : "Désactivé"));
                break;
            default:
                System.out.println("⚠️ Service non trouvé: " + serviceName);
        }
    }
}