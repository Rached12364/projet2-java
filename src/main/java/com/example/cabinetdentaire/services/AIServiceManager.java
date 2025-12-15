package com.example.cabinetdentaire.services;

import java.io.File;

/**
 * Manager pour gérer le service IA Gemini
 */
public class AIServiceManager {

    private FreeAIService freeAIService;

    public AIServiceManager() {
        this.freeAIService = new FreeAIService();
        System.out.println("🚀 Manager du service IA Gemini initialisé");
    }

    /**
     * Analyse une image avec Gemini Flash
     */
    public String analyzeImage(File imageFile, String imageType, String patientInfo) {
        return freeAIService.analyzeImage(imageFile, imageType, patientInfo);
    }

    /**
     * Teste la connexion du service IA
     */
    public boolean testConnection() {
        System.out.println("ℹ️ testConnection() : test basique effectué");
        return freeAIService != null;
    }

    /**
     * Retourne le nom du service actuel
     */
    public String getCurrentServiceName() {
        return "Gemini 2.5 Flash";
    }

    /**
     * Retourne le modèle utilisé
     */


    /**
     * Retourne la liste des services disponibles
     */
    public static String[] getAvailableServices() {
        return new String[] {
                "Gemini 2.5 Flash"
        };
    }

    // ===== GETTERS =====

    public FreeAIService getFreeAIService() {
        return freeAIService;
    }

    /**
     * Efface le cache
     */
    public void clearAllCaches() {
        freeAIService.clearCache();
        System.out.println("🗑️ Cache Gemini Flash vidé");
    }


    /**
     * Retourne les statistiques du cache
     */
    public String getCacheStatistics() {
        return String.format(
                "📊 Statistiques du cache:\n" +
                        "• Gemini Flash: %d analyses en cache\n" +
                        "• Total: %d analyses",
                freeAIService.getCacheSize(),
                freeAIService.getCacheSize()
        );
    }

    /**
     * Affiche les statistiques complètes
     */
    public void printStatistics() {
        System.out.println("\n" + getCacheStatistics());
        // freeAIService.printStats();
    }

    public void setTemperature(double temperature) {
        freeAIService.setTemperature(temperature);
    }

    public void setMaxTokens(int maxTokens) {
        freeAIService.setMaxTokens(maxTokens);
    }

    public double getTemperature() {
        return freeAIService.getTemperature();
    }

    public int getMaxTokens() {
        return freeAIService.getMaxTokens();
    }

    public int getCacheSize() {
        return freeAIService.getCacheSize();
    }
}
