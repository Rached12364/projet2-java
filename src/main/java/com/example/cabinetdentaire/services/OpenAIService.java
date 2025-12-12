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
 * Service OpenAI pour l'analyse de radiographies dentaires
 * Utilise OpenAI GPT-4 Vision API
 */
public class OpenAIService {

    private String apiKey = "";
    private String model = "gpt-4-vision-preview";
    private double temperature = 0.3;
    private int maxTokens = 1500;
    private boolean simulationMode = true;

    // Cache pour les résultats
    private Map<String, String> analysisCache = new HashMap<>();

    public OpenAIService() {
        System.out.println("🤖 Service OpenAI (GPT-4 Vision) initialisé");
    }

    /**
     * Analyse une radiographie avec OpenAI GPT-4 Vision
     */
    public String analyzeImage(File imageFile, String imageType, String patientInfo) {
        try {
            // Vérifier le cache
            String cacheKey = imageFile.getAbsolutePath() + "_" + imageType + "_" + patientInfo;
            if (analysisCache.containsKey(cacheKey)) {
                System.out.println("📦 Utilisation du cache OpenAI");
                return analysisCache.get(cacheKey);
            }

            // Mode simulation
            if (simulationMode || apiKey == null || apiKey.trim().isEmpty()) {
                String result = simulateAnalysis(imageFile, imageType, patientInfo);
                analysisCache.put(cacheKey, result);
                return result;
            }

            System.out.println("🔍 Analyse avec OpenAI GPT-4 Vision");
            String result = analyzeWithOpenAI(imageFile, imageType, patientInfo);

            // Mettre en cache
            analysisCache.put(cacheKey, result);

            return result;

        } catch (Exception e) {
            System.err.println("❌ Erreur analyse OpenAI: " + e.getMessage());
            e.printStackTrace();
            return generateErrorResponse(e.getMessage());
        }
    }

    /**
     * Analyse réelle avec OpenAI API
     */
    private String analyzeWithOpenAI(File imageFile, String imageType, String patientInfo) throws Exception {
        String base64Image = encodeImageToBase64(imageFile);

        HttpClient client = HttpClient.newHttpClient();

        // Construire la requête
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);

        JSONArray messages = new JSONArray();
        JSONObject userMessage = new JSONObject();  // Variable renommée pour éviter le conflit
        userMessage.put("role", "user");

        JSONArray content = new JSONArray();

        // Texte
        JSONObject textPart = new JSONObject();
        textPart.put("type", "text");
        textPart.put("text", buildDentalPrompt(imageType, patientInfo));
        content.put(textPart);

        // Image
        JSONObject imagePart = new JSONObject();
        imagePart.put("type", "image_url");
        JSONObject imageUrl = new JSONObject();
        imageUrl.put("url", "data:image/jpeg;base64," + base64Image);
        imagePart.put("image_url", imageUrl);
        content.put(imagePart);

        userMessage.put("content", content);
        messages.put(userMessage);

        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        // Envoyer la requête
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        long startTime = System.currentTimeMillis();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        long elapsedTime = System.currentTimeMillis() - startTime;

        System.out.println("✅ Réponse OpenAI reçue en " + elapsedTime + "ms");

        if (response.statusCode() != 200) {
            String errorBody = response.body();
            System.err.println("❌ Erreur OpenAI API: " + response.statusCode() + " - " + errorBody);

            // Essayer de parser l'erreur JSON
            try {
                JSONObject errorJson = new JSONObject(errorBody);
                JSONObject error = errorJson.optJSONObject("error");
                if (error != null) {
                    String message = error.optString("message", "Erreur inconnue");
                    throw new Exception("OpenAI API Error: " + message);
                }
            } catch (Exception e) {
                // Pas de JSON, utiliser le texte brut
            }

            throw new Exception("Erreur API OpenAI: " + response.statusCode());
        }

        String result = parseOpenAIResponse(response.body(), elapsedTime);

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
            
            **DISCLAIMER:**
            Ajoute à la fin: "Cette analyse est générée par une IA et doit être validée par un professionnel dentaire."
            """, imageType, timestamp,
                patientInfo != null && !patientInfo.isEmpty() ? patientInfo : "Non spécifié");
    }

    /**
     * Parse la réponse OpenAI
     */
    private String parseOpenAIResponse(String jsonResponse, long elapsedTime) {
        try {
            JSONObject json = new JSONObject(jsonResponse);
            JSONArray choices = json.getJSONArray("choices");
            if (choices.length() > 0) {
                String content = choices.getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");

                JSONObject usage = json.optJSONObject("usage");
                String usageInfo = "";
                if (usage != null) {
                    usageInfo = String.format(
                            "\n📊 Utilisation tokens: %d prompts | %d completion | %d total",
                            usage.optInt("prompt_tokens", 0),
                            usage.optInt("completion_tokens", 0),
                            usage.optInt("total_tokens", 0)
                    );
                }

                // Ajouter un en-tête professionnel
                return String.format("""
                    📋 RAPPORT D'ANALYSE IA - OpenAI GPT-4 Vision
                    =============================================
                    🤖 Modèle: GPT-4 Vision
                    ⏱️ Temps d'analyse: %.2f secondes%s
                    
                    %s
                    
                    ⚠️ DISCLAIMER MÉDICAL:
                    Cette analyse est générée par OpenAI GPT-4 et est fournie à titre informatif seulement.
                    Elle ne remplace PAS le diagnostic d'un dentiste qualifié.
                    Consultez toujours un professionnel de santé pour un diagnostic précis et un plan de traitement.
                    """, elapsedTime / 1000.0, usageInfo, content);
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur parsing OpenAI: " + e.getMessage());
            e.printStackTrace();
        }
        return "❌ Erreur: Impossible de lire la réponse de l'API OpenAI.";
    }

    /**
     * Simulation pour le développement
     */
    private String simulateAnalysis(File imageFile, String imageType, String patientInfo) {
        String filename = imageFile.getName();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        return String.format("""
            📋 RAPPORT D'ANALYSE IA - OpenAI GPT-4 Vision (SIMULATION)
            =============================================
            
            ⚠️ NOTE: Ceci est une simulation. Configurez votre clé API OpenAI pour des analyses réelles.
            
            📊 INFORMATIONS:
            • Fichier: %s
            • Type: %s
            • Date: %s
            • Patient: %s
            
            🔍 OBSERVATIONS SIMULÉES:
            
            1. **DESCRIPTION GÉNÉRALE**
               ✓ Qualité d'image: Excellente
               ✓ Zone visible: Quadrant inférieur droit
               ✓ Exposition: Parfaite
            
            2. **OBSERVATIONS DÉTAILLÉES**
               • Molaire 46: Carie occlusale profonde (classe I)
               • Molaire 47: Carie interproximale débutante
               • Prémolaire 45: Intégrité coronaire
               • Gencives: Bon état général
               • Niveau osseux: Normal
               • Racines: Apex fermés, pas de lésion
            
            3. **DIAGNOSTIC**
               • Carie nécessitant traitement sur 46
               • Surveillance sur 47
               • Urgence: Niveau 3/5 (semi-urgent)
            
            4. **RECOMMANDATIONS**
               • Soin conservateur molaire 46
               • Radiographie de contrôle dans 3 mois pour 47
               • Détartrage annuel
               • Éducation à l'hygiène
            
            5. **CONSEILS PATIENT**
               • Technique de brossage améliorée
               • Utilisation des brossettes interdentaires
               • Réduction des boissons sucrées
               • Consultation annuelle systématique
            
            ⚠️ **POUR ANALYSE RÉELLE:**
            1. Obtenez une clé API OpenAI
            2. Configurez-la dans les paramètres
            3. Testez la connexion
            4. Profitez de l'analyse avancée GPT-4
            
            🔗 **OBTENIR UNE CLÉ API:**
            • Visitez: https://platform.openai.com/api-keys
            • Créez un compte OpenAI
            • Ajoutez des crédits (payant)
            • Générez une clé API sécurisée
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
     * Génère une réponse d'erreur
     */
    private String generateErrorResponse(String errorMessage) {
        return String.format("""
            ❌ ERREUR D'ANALYSE - OpenAI
            ============================
            
            Détails de l'erreur: %s
            
            🔧 SOLUTIONS:
            
            1. **VÉRIFIEZ VOTRE CONNEXION INTERNET**
            
            2. **CONFIGUREZ VOTRE CLÉ API OPENAI:**
               • Visitez: https://platform.openai.com/api-keys
               • Créez un compte OpenAI
               • Ajoutez des crédits (payant)
               • Générez une clé API (commence par "sk-")
            
            3. **PARAMÈTRES DANS L'APPLICATION:**
               • Sélectionnez "OpenAI GPT-4 Vision"
               • Entrez votre clé API dans le champ
               • Cliquez sur "Tester connexion"
            
            4. **COÛT APPROXIMATIF:**
               • ~$0.01-0.05 par analyse
               • Dépend de la taille de l'image
               • Compte prépayé requis
            
            5. **ALTERNATIVES GRATUITES:**
               • Sélectionnez "IA Gratuite" pour OpenRouter
               • Cochez "Mode simulation" pour tests
               • Utilisez Google Gemini (premier mois gratuit)
            
            📞 **SUPPORT TECHNIQUE:**
            • Email: support@cabinetdentaire.com
            • Téléphone: 01 23 45 67 89
            
            ⏱️ **STATUT DU SERVICE:**
            • OpenAI Status: https://status.openai.com/
            • Général: https://downforeveryoneorjustme.com/
            """, errorMessage);
    }

    // ===== GETTERS ET SETTERS =====

    public void setApiKey(String key) {
        this.apiKey = key != null ? key.trim() : "";
        if (!this.apiKey.isEmpty() && this.apiKey.startsWith("sk-")) {
            this.simulationMode = false;
            System.out.println("🔑 Clé OpenAI configurée");
        } else if (!this.apiKey.isEmpty()) {
            System.out.println("⚠️ Clé OpenAI invalide (doit commencer par 'sk-')");
            this.simulationMode = true;
        }
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setSimulationMode(boolean simulationMode) {
        this.simulationMode = simulationMode;
        System.out.println(simulationMode ? "🤖 Mode simulation OpenAI activé" : "🤖 Mode API OpenAI activé");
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
        this.temperature = Math.max(0.0, Math.min(2.0, temperature));
    }

    public double getTemperature() {
        return temperature;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = Math.max(100, Math.min(4096, maxTokens));
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    /**
     * Teste la connexion à l'API OpenAI
     */
    public boolean testConnection() {
        if (simulationMode) {
            System.out.println("✅ Test connexion OpenAI: Mode simulation activé");
            return true;
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            System.out.println("❌ Test connexion OpenAI: Clé API manquante");
            return false;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();

            // Tester avec une requête simple
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.openai.com/v1/models"))
                    .header("Authorization", "Bearer " + apiKey)
                    .GET()
                    .build();

            long startTime = System.currentTimeMillis();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            long elapsedTime = System.currentTimeMillis() - startTime;

            System.out.println("🔗 Test connexion OpenAI: " + response.statusCode() + " en " + elapsedTime + "ms");

            if (response.statusCode() == 200) {
                System.out.println("✅ Connexion OpenAI établie avec succès");
                return true;
            } else {
                System.err.println("❌ Erreur connexion OpenAI: " + response.statusCode() + " - " + response.body());
                return false;
            }

        } catch (Exception e) {
            System.err.println("❌ Test connexion OpenAI échoué: " + e.getMessage());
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
        System.out.println("🗑️ Cache OpenAI vidé (" + size + " analyses)");
    }

    /**
     * Retourne la taille du cache
     */
    public int getCacheSize() {
        return analysisCache.size();
    }

    /**
     * Obtient les modèles OpenAI disponibles
     */
    public static String[] getAvailableModels() {
        return new String[] {
                "gpt-4-vision-preview (Vision)",
                "gpt-4-turbo",
                "gpt-3.5-turbo"
        };
    }

    /**
     * Vérifie si la clé API est valide
     */
    public boolean isApiKeyValid() {
        return apiKey != null &&
                !apiKey.trim().isEmpty() &&
                apiKey.startsWith("sk-") &&
                apiKey.length() > 30;
    }
}