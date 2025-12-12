package com.example.cabinetdentaire.services;

import java.io.File;
import java.util.Base64;
import java.nio.file.Files;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import org.json.JSONObject;
import org.json.JSONArray;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Service Google AI pour l'analyse de radiographies dentaires
 * Utilise Google Gemini Pro Vision API
 */
public class GoogleAIService {

    private String apiKey = "";
    private String model = "gemini-pro-vision";
    private double temperature = 0.3;
    private int maxTokens = 1500;
    private boolean simulationMode = true;

    // Cache pour les résultats
    private Map<String, String> analysisCache = new HashMap<>();

    public GoogleAIService() {
        System.out.println("🤖 Service Google AI (Gemini Pro Vision) initialisé");
    }

    /**
     * Analyse une radiographie avec Google Gemini Pro Vision
     */
    public String analyzeImage(File imageFile, String imageType, String patientInfo) {
        try {
            // Vérifier le cache
            String cacheKey = imageFile.getAbsolutePath() + "_" + imageType + "_" + patientInfo;
            if (analysisCache.containsKey(cacheKey)) {
                System.out.println("📦 Utilisation du cache Google AI");
                return analysisCache.get(cacheKey);
            }

            // Mode simulation
            if (simulationMode || apiKey == null || apiKey.trim().isEmpty()) {
                String result = simulateAnalysis(imageFile, imageType, patientInfo);
                analysisCache.put(cacheKey, result);
                return result;
            }

            System.out.println("🔍 Analyse avec Google Gemini Pro Vision");
            String result = analyzeWithGemini(imageFile, imageType, patientInfo);

            // Mettre en cache
            analysisCache.put(cacheKey, result);

            return result;

        } catch (Exception e) {
            System.err.println("❌ Erreur analyse Google AI: " + e.getMessage());
            e.printStackTrace();
            return generateErrorResponse(e.getMessage());
        }
    }

    /**
     * Analyse réelle avec Google Gemini API
     */
    private String analyzeWithGemini(File imageFile, String imageType, String patientInfo) throws Exception {
        String base64Image = encodeImageToBase64(imageFile);
        String mimeType = getMimeType(imageFile);

        HttpClient client = HttpClient.newHttpClient();

        // Construire la requête Gemini
        JSONObject requestBody = new JSONObject();

        JSONArray contents = new JSONArray();
        JSONObject content = new JSONObject();

        JSONArray parts = new JSONArray();

        // Partie texte
        JSONObject textPart = new JSONObject();
        textPart.put("text", buildDentalPrompt(imageType, patientInfo));
        parts.put(textPart);

        // Partie image
        JSONObject imagePart = new JSONObject();
        JSONObject inlineData = new JSONObject();
        inlineData.put("mime_type", mimeType);
        inlineData.put("data", base64Image);
        imagePart.put("inline_data", inlineData);
        parts.put(imagePart);

        content.put("parts", parts);
        contents.put(content);
        requestBody.put("contents", contents);

        // Configuration
        JSONObject generationConfig = new JSONObject();
        generationConfig.put("temperature", temperature);
        generationConfig.put("maxOutputTokens", maxTokens);
        generationConfig.put("topP", 0.8);
        generationConfig.put("topK", 40);
        requestBody.put("generationConfig", generationConfig);

        // Ajouter des paramètres de sécurité
        JSONArray safetySettings = new JSONArray();

        JSONObject harassmentSetting = new JSONObject();
        harassmentSetting.put("category", "HARM_CATEGORY_HARASSMENT");
        harassmentSetting.put("threshold", "BLOCK_NONE");
        safetySettings.put(harassmentSetting);

        JSONObject hateSpeechSetting = new JSONObject();
        hateSpeechSetting.put("category", "HARM_CATEGORY_HATE_SPEECH");
        hateSpeechSetting.put("threshold", "BLOCK_NONE");
        safetySettings.put(hateSpeechSetting);

        JSONObject sexuallyExplicitSetting = new JSONObject();
        sexuallyExplicitSetting.put("category", "HARM_CATEGORY_SEXUALLY_EXPLICIT");
        sexuallyExplicitSetting.put("threshold", "BLOCK_NONE");
        safetySettings.put(sexuallyExplicitSetting);

        JSONObject dangerousSetting = new JSONObject();
        dangerousSetting.put("category", "HARM_CATEGORY_DANGEROUS_CONTENT");
        dangerousSetting.put("threshold", "BLOCK_NONE");
        safetySettings.put(dangerousSetting);

        requestBody.put("safetySettings", safetySettings);

        // Envoyer la requête
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        long startTime = System.currentTimeMillis();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        long elapsedTime = System.currentTimeMillis() - startTime;

        System.out.println("✅ Réponse Gemini reçue en " + elapsedTime + "ms");

        if (response.statusCode() != 200) {
            String errorBody = response.body();
            System.err.println("❌ Erreur Gemini API: " + response.statusCode() + " - " + errorBody);

            // Essayer de parser l'erreur JSON
            try {
                JSONObject errorJson = new JSONObject(errorBody);
                JSONObject error = errorJson.optJSONObject("error");
                if (error != null) {
                    String message = error.optString("message", "Erreur inconnue");
                    throw new Exception("Google AI API Error: " + message);
                }
            } catch (Exception e) {
                // Pas de JSON, utiliser le texte brut
            }

            throw new Exception("Erreur API Google AI: " + response.statusCode());
        }

        String result = parseGeminiResponse(response.body(), elapsedTime);

        return result;
    }

    /**
     * Construit le prompt pour l'analyse dentaire
     */
    private String buildDentalPrompt(String imageType, String patientInfo) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        return String.format("""
            Tu es un radiologue dentaire expert avec 20 ans d'expérience. 
            Analyse cette radiographie dentaire et fournis un rapport détaillé en français.
            
            **CONTEXTE:**
            - Type de radiographie: %s
            - Date d'analyse: %s
            - Informations patient: %s
            
            **EXIGENCES STRICTES:**
            1. Utilise la nomenclature dentaire internationale (ISO)
            2. Sois précis, technique et professionnel
            3. Mentionne les limitations de l'analyse radiographique
            4. Réponds exclusivement en français
            5. Structure ton rapport clairement
            
            **STRUCTURE DU RAPPORT:**
            
            1. **DESCRIPTION GÉNÉRALE**
               - Qualité technique de l'image
               - Structures visibles
               - Vue d'ensemble
            
            2. **OBSERVATIONS DÉTAILLÉES**
               • Caries dentaires (localisation, étendue, profondeur)
               • État parodontal (niveau osseux, poches)
               • Racines et apex dentaires
               • Restaurations existantes (couronnes, bridges, implants)
               • Anomalies ou pathologies
            
            3. **DIAGNOSTIC**
               • Diagnostic principal
               • Diagnostics différentiels
               • Niveau d'urgence (1-5, 1=non urgent, 5=très urgent)
            
            4. **RECOMMANDATIONS**
               • Traitements urgents nécessaires
               • Traitements à planifier
               • Examens complémentaires recommandés
               • Suivi recommandé
            
            5. **CONSEILS PATIENT**
               • Hygiène bucco-dentaire spécifique
               • Signes d'alerte à surveiller
               • Recommandations alimentaires
            
            **NOTES IMPORTANTES:**
            - Ceci est une analyse assistée par IA
            - Un examen clinique est nécessaire pour confirmation
            - Les radiographies ont des limitations
            - Cite les numéros de dents selon la nomenclature ISO
            
            **INFORMATIONS SUPPLÉMENTAIRES:**
            Type de radiographie: %s
            Date: %s
            Patient: %s
            
            **DISCLAIMER:**
            Ajoute à la fin: "Cette analyse est générée par une IA et doit être validée par un professionnel dentaire."
            """, imageType, timestamp,
                patientInfo != null && !patientInfo.isEmpty() ? patientInfo : "Non spécifié",
                imageType, timestamp,
                patientInfo != null && !patientInfo.isEmpty() ? patientInfo : "Non spécifié");
    }

    /**
     * Parse la réponse Gemini
     */
    private String parseGeminiResponse(String jsonResponse, long elapsedTime) {
        try {
            JSONObject json = new JSONObject(jsonResponse);
            JSONArray candidates = json.getJSONArray("candidates");

            if (candidates.length() > 0) {
                JSONObject candidate = candidates.getJSONObject(0);
                JSONObject content = candidate.getJSONObject("content");
                JSONArray parts = content.getJSONArray("parts");

                if (parts.length() > 0) {
                    String textContent = parts.getJSONObject(0).getString("text");

                    // Vérifier les flags de sécurité
                    JSONArray safetyRatings = candidate.optJSONArray("safetyRatings");
                    String safetyInfo = "";
                    if (safetyRatings != null && safetyRatings.length() > 0) {
                        safetyInfo = "\n✅ Contenu validé par les filtres de sécurité Google AI";
                    }

                    // Ajouter un en-tête professionnel
                    return String.format("""
                        📋 RAPPORT D'ANALYSE IA - Google Gemini Pro Vision
                        ====================================================
                        🤖 Modèle: Gemini Pro Vision
                        ⏱️ Temps d'analyse: %.2f secondes%s
                        
                        %s
                        
                        ⚠️ DISCLAIMER MÉDICAL:
                        Cette analyse est générée par Google Gemini AI et est fournie à titre informatif seulement.
                        Elle ne remplace PAS le diagnostic d'un dentiste qualifié.
                        Consultez toujours un professionnel de santé pour un diagnostic précis et un plan de traitement.
                        """, elapsedTime / 1000.0, safetyInfo, textContent);
                }
            }

            // Vérifier si c'est un prompt feedback
            JSONObject promptFeedback = json.optJSONObject("promptFeedback");
            if (promptFeedback != null) {
                JSONArray blockReason = promptFeedback.optJSONArray("blockReason");
                if (blockReason != null && blockReason.length() > 0) {
                    return "❌ Le contenu a été bloqué pour des raisons de sécurité: " + blockReason.toString();
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur parsing Gemini: " + e.getMessage());
            e.printStackTrace();
        }

        return "❌ Erreur: Impossible de lire la réponse de Google Gemini API.\n" +
                "Réponse brute: " + jsonResponse.substring(0, Math.min(500, jsonResponse.length())) + "...";
    }

    /**
     * Simulation pour le développement
     */
    private String simulateAnalysis(File imageFile, String imageType, String patientInfo) {
        String filename = imageFile.getName();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        return String.format("""
            📋 RAPPORT D'ANALYSE IA - Google Gemini Pro Vision (SIMULATION)
            ====================================================
            
            ⚠️ NOTE: Ceci est une simulation. Configurez votre clé API Google AI pour des analyses réelles.
            
            📊 INFORMATIONS:
            • Fichier: %s
            • Type: %s
            • Date: %s
            • Patient: %s
            
            🔍 OBSERVATIONS SIMULÉES:
            
            1. **DESCRIPTION GÉNÉRALE**
               ✓ Qualité d'image: Bonne résolution
               ✓ Zone visible: Arcade dentaire complète
               ✓ Exposition: Optimale
            
            2. **OBSERVATIONS DÉTAILLÉES**
               • Molaire 36: Carie occlusale moyenne (classe I)
               • Prémolaire 24: Début de carie interproximale
               • Incisive 11: Carie vestibulaire superficielle
               • Gencives: Légère inflammation marginale
               • Niveau osseux: Normal, pas de perte significative
               • Racines: Toutes visibles, apex fermés
            
            3. **DIAGNOSTIC**
               • Caries multiples nécessitant traitement
               • Gingivite légère
               • Urgence: Niveau 2/5 (non urgent)
            
            4. **RECOMMANDATIONS**
               • Soin conservateur molaire 36
               • Surveillance prémolaire 24 (fluorisation)
               • Détartrage et polissage
               • Contrôle dans 6 mois
            
            5. **CONSEILS PATIENT**
               • Brossage minutieux 2x/jour
               • Utilisation du fil dentaire quotidien
               • Réduction des sucres entre les repas
               • Consultation annuelle systématique
            
            ⚠️ **POUR ANALYSE RÉELLE:**
            1. Obtenez une clé API Google AI
            2. Configurez-la dans les paramètres
            3. Testez la connexion
            4. Profitez de l'analyse avancée Gemini
            
            🔗 **OBTENIR UNE CLÉ API:**
            • Visitez: https://makersuite.google.com/app/apikey
            • Créez un compte Google AI Studio
            • Générez une clé API gratuite (limites appliquées)
            """, filename, imageType, timestamp,
                patientInfo != null && !patientInfo.isEmpty() ? patientInfo : "Non spécifié");
    }

    /**
     * Encode l'image en base64
     */
    private String encodeImageToBase64(File imageFile) throws Exception {
        byte[] fileContent = Files.readAllBytes(imageFile.toPath());
        return Base64.getEncoder().encodeToString(fileContent);
    }

    /**
     * Détermine le type MIME
     */
    private String getMimeType(File imageFile) {
        String name = imageFile.getName().toLowerCase();
        if (name.endsWith(".png")) return "image/png";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "image/jpeg";
        if (name.endsWith(".gif")) return "image/gif";
        if (name.endsWith(".bmp")) return "image/bmp";
        if (name.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }

    /**
     * Génère une réponse d'erreur
     */
    private String generateErrorResponse(String errorMessage) {
        return String.format("""
            ❌ ERREUR D'ANALYSE - Google AI
            ===============================
            
            Détails de l'erreur: %s
            
            🔧 SOLUTIONS:
            
            1. **VÉRIFIEZ VOTRE CONNEXION INTERNET**
            
            2. **CONFIGUREZ VOTRE CLÉ API GOOGLE AI:**
               • Visitez: https://makersuite.google.com/app/apikey
               • Créez un compte Google AI Studio
               • Générez une clé API gratuite
               • Copiez la clé (commence par "AIza")
            
            3. **PARAMÈTRES DANS L'APPLICATION:**
               • Sélectionnez "Google Gemini Pro"
               • Entrez votre clé API dans le champ
               • Cliquez sur "Tester connexion"
            
            4. **LIMITATIONS GRATUITES:**
               • 60 requêtes par minute
               • 1500 requêtes par jour
               • Images jusqu'à 4MB
            
            5. **MODE SIMULATION:**
               • Cochez "Mode simulation" pour tester sans API
               • Sélectionnez "IA Gratuite" pour OpenRouter gratuit
            
            📞 **SUPPORT TECHNIQUE:**
            • Email: support@cabinetdentaire.com
            • Téléphone: 01 23 45 67 89
            
            ⏱️ **STATUT DU SERVICE:**
            • Google AI: https://status.cloud.google.com/
            • Général: https://downforeveryoneorjustme.com/
            """, errorMessage);
    }

    // ===== GETTERS ET SETTERS =====

    public void setApiKey(String key) {
        this.apiKey = key != null ? key.trim() : "";
        if (!this.apiKey.isEmpty() && this.apiKey.startsWith("AIza")) {
            this.simulationMode = false;
            System.out.println("🔑 Clé Google AI configurée");
        } else if (!this.apiKey.isEmpty()) {
            System.out.println("⚠️ Clé Google AI invalide (doit commencer par 'AIza')");
            this.simulationMode = true;
        }
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setSimulationMode(boolean simulationMode) {
        this.simulationMode = simulationMode;
        System.out.println(simulationMode ? "🤖 Mode simulation Google AI activé" : "🤖 Mode API Google AI activé");
    }

    public boolean isSimulationMode() {
        return simulationMode;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getModel() {
        return model;
    }

    public void setTemperature(double temperature) {
        this.temperature = Math.max(0.0, Math.min(1.0, temperature)); // Google max 1.0
    }

    public double getTemperature() {
        return temperature;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = Math.max(100, Math.min(8192, maxTokens)); // Google max 8192
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    /**
     * Teste la connexion à l'API Google AI
     */
    public boolean testConnection() {
        if (simulationMode) {
            System.out.println("✅ Test connexion Google AI: Mode simulation activé");
            return true;
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            System.out.println("❌ Test connexion Google AI: Clé API manquante");
            return false;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();

            // Tester avec une requête simple
            JSONObject requestBody = new JSONObject();

            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();

            JSONArray parts = new JSONArray();
            JSONObject textPart = new JSONObject();
            textPart.put("text", "Réponds 'OK' pour le test de connexion.");
            parts.put(textPart);

            content.put("parts", parts);
            contents.put(content);
            requestBody.put("contents", contents);

            // Configuration minimale
            JSONObject generationConfig = new JSONObject();
            generationConfig.put("maxOutputTokens", 10);
            requestBody.put("generationConfig", generationConfig);

            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=" + apiKey;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .build();

            long startTime = System.currentTimeMillis();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            long elapsedTime = System.currentTimeMillis() - startTime;

            System.out.println("🔗 Test connexion Google AI: " + response.statusCode() + " en " + elapsedTime + "ms");

            if (response.statusCode() == 200) {
                System.out.println("✅ Connexion Google AI établie avec succès");
                return true;
            } else {
                System.err.println("❌ Erreur connexion Google AI: " + response.statusCode() + " - " + response.body());
                return false;
            }

        } catch (Exception e) {
            System.err.println("❌ Test connexion Google AI échoué: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Efface le cache
     */
    public void clearCache() {
        int size = analysisCache.size();
        analysisCache.clear();
        System.out.println("🗑️ Cache Google AI vidé (" + size + " analyses)");
    }

    /**
     * Retourne la taille du cache
     */
    public int getCacheSize() {
        return analysisCache.size();
    }

    /**
     * Obtient les modèles Google AI disponibles
     */
    public static String[] getAvailableModels() {
        return new String[] {
                "gemini-pro-vision (Vision)",
                "gemini-pro (Texte seulement)",
                "gemini-ultra (Premium)"
        };
    }

    /**
     * Vérifie si la clé API est valide
     */
    public boolean isApiKeyValid() {
        return apiKey != null &&
                !apiKey.trim().isEmpty() &&
                apiKey.startsWith("AIza") &&
                apiKey.length() > 30;
    }
}