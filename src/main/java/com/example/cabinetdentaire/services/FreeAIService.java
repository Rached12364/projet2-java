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

// Import Gemini SDK
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Content;
import com.google.genai.types.Part;

/**
 * Service IA gratuit avec support OpenRouter et Google Gemini
 */
public class FreeAIService {

    private static final String OPENROUTER_API_KEY = "free";
    private static final String OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final String GEMINI_API_KEY = "AIzaSyAIY4ME-0DsWOMZt3D-FkVJKB9xBltNxfw";

    // Modèles gratuits disponibles
    public enum FreeModel {
        // Modèles OpenRouter
        CLAUDE_3_HAIKU("anthropic/claude-3-haiku:beta", "Claude 3 Haiku (gratuit)", true, true, ModelProvider.OPENROUTER),
        GPT_4O_MINI("openai/gpt-4o-mini", "GPT-4o Mini (gratuit)", true, true, ModelProvider.OPENROUTER),
        DEEPSEEK_CHAT("deepseek/deepseek-chat", "DeepSeek Chat (gratuit)", true, false, ModelProvider.OPENROUTER),
        LLAMA_3_1_8B("meta-llama/llama-3.1-8b-instruct", "Llama 3.1 8B (gratuit)", true, false, ModelProvider.OPENROUTER),

        // Modèles Gemini
        GEMINI_2_FLASH("gemini-2.0-flash-exp", "Gemini 2.0 Flash ⚡ (Google)", true, true, ModelProvider.GEMINI),
        GEMINI_1_5_FLASH("gemini-1.5-flash", "Gemini 1.5 Flash (Google)", true, true, ModelProvider.GEMINI),
        GEMINI_1_5_PRO("gemini-1.5-pro", "Gemini 1.5 Pro (Google)", true, true, ModelProvider.GEMINI);

        private final String modelId;
        private final String displayName;
        private final boolean isFree;
        private final boolean supportsImages;
        private final ModelProvider provider;

        FreeModel(String modelId, String displayName, boolean isFree, boolean supportsImages, ModelProvider provider) {
            this.modelId = modelId;
            this.displayName = displayName;
            this.isFree = isFree;
            this.supportsImages = supportsImages;
            this.provider = provider;
        }

        public String getModelId() { return modelId; }
        public String getDisplayName() { return displayName; }
        public boolean isFree() { return isFree; }
        public boolean supportsImages() { return supportsImages; }
        public ModelProvider getProvider() { return provider; }
    }

    public enum ModelProvider {
        OPENROUTER,
        GEMINI
    }

    private String currentModel = FreeModel.GEMINI_2_FLASH.getModelId();
    private double temperature = 0.3;
    private int maxTokens = 1500;
    private Map<String, String> analysisCache = new HashMap<>();
    private Client geminiClient;

    public FreeAIService() {
        System.out.println("🤖 Service IA gratuit (OpenRouter + Gemini) initialisé");
        try {
            geminiClient = new Client(GEMINI_API_KEY);
            System.out.println("✅ Client Gemini initialisé");
        } catch (Exception e) {
            System.err.println("⚠️ Erreur initialisation Gemini: " + e.getMessage());
            geminiClient = null;
        }
    }

    /**
     * Analyse une radiographie avec une IA gratuite
     */
    public String analyzeImage(File imageFile, String imageType, String patientInfo) {
        try {
            String cacheKey = imageFile.getAbsolutePath() + "_" + imageType + "_" + patientInfo;
            if (analysisCache.containsKey(cacheKey)) {
                System.out.println("📦 Utilisation du cache");
                return analysisCache.get(cacheKey);
            }

            System.out.println("🔍 Analyse avec " + getCurrentModelDisplayName());

            FreeModel model = getCurrentModelEnum();
            String analysisResult;

            if (model.getProvider() == ModelProvider.GEMINI) {
                analysisResult = analyzeWithGemini(imageFile, imageType, patientInfo, model);
            } else {
                if (model.supportsImages()) {
                    analysisResult = analyzeWithImage(imageFile, imageType, patientInfo);
                } else {
                    analysisResult = analyzeWithTextOnly(imageFile, imageType, patientInfo);
                }
            }

            analysisCache.put(cacheKey, analysisResult);
            return analysisResult;

        } catch (Exception e) {
            System.err.println("❌ Erreur analyse IA: " + e.getMessage());
            e.printStackTrace();
            return generateFallbackAnalysis(imageFile, imageType, patientInfo);
        }
    }

    /**
     * Analyse avec Google Gemini
     */
    private String analyzeWithGemini(File imageFile, String imageType, String patientInfo, FreeModel model) {
        try {
            if (geminiClient == null) {
                throw new Exception("Client Gemini non initialisé");
            }

            System.out.println("🔮 Analyse avec Google Gemini...");
            long startTime = System.currentTimeMillis();

            String prompt = buildImageAnalysisPrompt(imageType, patientInfo);

            GenerateContentResponse response;

            if (model.supportsImages()) {
                // Analyser avec image
                byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
                String base64Image = Base64.getEncoder().encodeToString(imageBytes);
                String mimeType = getMimeType(imageFile);

                // Créer le contenu avec texte + image
                Content content = Content.newBuilder()
                        .addPart(Part.text(prompt))
                        .addPart(Part.inlineData(mimeType, base64Image))
                        .build();

                response = geminiClient.models.generateContent(
                        model.getModelId(),
                        content,
                        null
                );
            } else {
                // Analyser en mode texte uniquement
                response = geminiClient.models.generateContent(
                        model.getModelId(),
                        prompt,
                        null
                );
            }

            long elapsedTime = System.currentTimeMillis() - startTime;
            System.out.println("✅ Réponse Gemini reçue en " + elapsedTime + "ms");

            String resultText = response.text();

            return formatGeminiResponse(resultText, model, elapsedTime, model.supportsImages());

        } catch (Exception e) {
            System.err.println("❌ Erreur Gemini: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de l'analyse Gemini", e);
        }
    }

    /**
     * Formate la réponse Gemini
     */
    private String formatGeminiResponse(String content, FreeModel model, long elapsedTime, boolean withImage) {
        String imageStatus = withImage ? "📸 Avec analyse d'image" : "📝 Analyse texte seulement";

        return String.format("""
            📋 RAPPORT D'ANALYSE IA DENTAIRE
            ==================================================
            🤖 Modèle: %s
            %s
            ⏱️ Temps: %.2f secondes
            🆓 Service: Google Gemini API (Gratuit)
            
            %s
            
            ⚠️ DISCLAIMER MÉDICAL:
            Cette analyse est générée par une IA et est fournie à titre informatif seulement.
            Elle ne remplace PAS le diagnostic d'un dentiste qualifié.
            Consultez toujours un professionnel de santé pour un diagnostic précis.
            ==================================================
            """, model.getDisplayName(),
                imageStatus,
                elapsedTime / 1000.0,
                content);
    }

    /**
     * Analyse avec support d'image (OpenRouter)
     */
    private String analyzeWithImage(File imageFile, String imageType, String patientInfo) throws Exception {
        String base64Image = encodeImageToBase64(imageFile);
        String mimeType = getMimeType(imageFile);

        HttpClient client = HttpClient.newHttpClient();

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", currentModel);

        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role", "user");

        JSONArray content = new JSONArray();

        JSONObject textPart = new JSONObject();
        textPart.put("type", "text");
        textPart.put("text", buildImageAnalysisPrompt(imageType, patientInfo));
        content.put(textPart);

        JSONObject imagePart = new JSONObject();
        imagePart.put("type", "image_url");
        JSONObject imageUrl = new JSONObject();
        imageUrl.put("url", "data:" + mimeType + ";base64," + base64Image);
        imagePart.put("image_url", imageUrl);
        content.put(imagePart);

        message.put("content", content);
        messages.put(message);

        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        JSONObject transforms = new JSONObject();
        transforms.put("middleware", true);
        requestBody.put("transforms", transforms);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OPENROUTER_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + OPENROUTER_API_KEY)
                .header("HTTP-Referer", "https://cabinetdentaire.app")
                .header("X-Title", "Cabinet Dentaire AI")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        long startTime = System.currentTimeMillis();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        long elapsedTime = System.currentTimeMillis() - startTime;

        System.out.println("✅ Réponse OpenRouter reçue en " + elapsedTime + "ms");

        if (response.statusCode() != 200) {
            throw new Exception("Erreur API: " + response.statusCode() + " - " + response.body());
        }

        return parseOpenRouterResponse(response.body(), elapsedTime, true);
    }

    /**
     * Prompt pour analyse d'image
     */
    private String buildImageAnalysisPrompt(String imageType, String patientInfo) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        return String.format("""
            Tu es un radiologue dentaire expert avec 20 ans d'expérience. 
            Analyse cette radiographie dentaire et fournis un rapport détaillé en français.
            
            **CONTEXTE:**
            - Type de radiographie: %s
            - Date d'analyse: %s
            - Informations patient: %s
            
            **EXIGENCES:**
            1. Utilise la nomenclature dentaire ISO
            2. Sois précis et professionnel
            3. Mentionne les limitations de l'analyse IA
            4. Réponds en français
            
            **STRUCTURE DU RAPPORT:**
            1. Description générale
            2. Observations détaillées (caries, état parodontal, racines, restaurations)
            3. Diagnostic avec niveau d'urgence (1-5)
            4. Recommandations de traitement
            5. Conseils patient
            
            **DISCLAIMER:**
            Ajoute cette note en bas: "Analyse IA - Consultez un dentiste pour diagnostic final"
            """, imageType, timestamp,
                patientInfo != null && !patientInfo.isEmpty() ? patientInfo : "Non spécifié");
    }

    /**
     * Analyse avec l'API OpenRouter (version texte uniquement)
     */
    private String analyzeWithTextOnly(File imageFile, String imageType, String patientInfo) throws Exception {
        String prompt = buildTextOnlyPrompt(imageFile, imageType, patientInfo);

        HttpClient client = HttpClient.newHttpClient();

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", currentModel);

        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", prompt);
        messages.put(message);

        requestBody.put("messages", messages);
        requestBody.put("max_tokens", maxTokens);
        requestBody.put("temperature", temperature);

        JSONObject transforms = new JSONObject();
        transforms.put("middleware", true);
        requestBody.put("transforms", transforms);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OPENROUTER_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + OPENROUTER_API_KEY)
                .header("HTTP-Referer", "https://cabinetdentaire.app")
                .header("X-Title", "Cabinet Dentaire AI")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        long startTime = System.currentTimeMillis();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        long elapsedTime = System.currentTimeMillis() - startTime;

        System.out.println("✅ Réponse texte reçue en " + elapsedTime + "ms");

        if (response.statusCode() != 200) {
            throw new Exception("Erreur API: " + response.statusCode() + " - " + response.body());
        }

        return parseOpenRouterResponse(response.body(), elapsedTime, false);
    }

    /**
     * Construit un prompt détaillé basé sur les métadonnées
     */
    private String buildTextOnlyPrompt(File imageFile, String imageType, String patientInfo) {
        String filename = imageFile.getName();
        String fileSize = String.format("%.1f", imageFile.length() / 1024.0) + " KB";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        String fileExtension = getFileExtension(imageFile).toUpperCase();

        return String.format("""
            Tu es un expert radiologue dentaire avec 20 ans d'expérience. 
            Analyse cette radiographie dentaire basée sur ses métadonnées.
            
            **MÉTADONNÉES:**
            - Fichier: %s
            - Format: %s
            - Taille: %s
            - Type de radio: %s
            - Date: %s
            - Patient: %s
            
            **TÂCHE:**
            Fournis une analyse hypothétique incluant:
            
            1. QUALITÉ TECHNIQUE ESTIMÉE
            2. STRUCTURES ATTENDUES
            3. PATHOLOGIES FRÉQUENTES
            4. RECOMMANDATIONS
            
            Utilise la nomenclature ISO et réponds en français.
            """, filename, fileExtension, fileSize, imageType, timestamp,
                patientInfo != null && !patientInfo.isEmpty() ? patientInfo : "Non spécifié");
    }

    /**
     * Parse la réponse OpenRouter
     */
    private String parseOpenRouterResponse(String jsonResponse, long elapsedTime, boolean withImage) {
        try {
            JSONObject json = new JSONObject(jsonResponse);
            JSONArray choices = json.getJSONArray("choices");
            if (choices.length() > 0) {
                JSONObject choice = choices.getJSONObject(0);
                JSONObject message = choice.getJSONObject("message");
                String content = message.getString("content");

                JSONObject usage = json.optJSONObject("usage");
                String usageInfo = "";
                if (usage != null) {
                    usageInfo = String.format(
                            "\n📊 Utilisation tokens: %d prompts | %d completion",
                            usage.optInt("prompt_tokens", 0),
                            usage.optInt("completion_tokens", 0)
                    );
                }

                String imageStatus = withImage ? "📸 Avec analyse d'image" : "📝 Analyse texte seulement";
                return String.format("""
                    📋 RAPPORT D'ANALYSE IA DENTAIRE
                    ==================================================
                    🤖 Modèle: %s
                    %s
                    ⏱️ Temps: %.2f secondes
                    🆓 Service: OpenRouter API (Gratuit)%s
                    
                    %s
                    
                    ⚠️ DISCLAIMER MÉDICAL:
                    Cette analyse est générée par une IA et est fournie à titre informatif seulement.
                    Elle ne remplace PAS le diagnostic d'un dentiste qualifié.
                    Consultez toujours un professionnel de santé pour un diagnostic précis.
                    ==================================================
                    """, getCurrentModelDisplayName(),
                        imageStatus,
                        elapsedTime / 1000.0,
                        usageInfo,
                        content);
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur parsing OpenRouter: " + e.getMessage());
            e.printStackTrace();
        }
        return generateFallbackAnalysis(null, null, null);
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
        return "image/jpeg";
    }

    /**
     * Obtient l'extension du fichier
     */
    private String getFileExtension(File file) {
        String name = file.getName();
        int lastIndexOf = name.lastIndexOf(".");
        if (lastIndexOf == -1) {
            return "";
        }
        return name.substring(lastIndexOf + 1);
    }

    /**
     * Analyse de secours si l'API échoue
     */
    private String generateFallbackAnalysis(File imageFile, String imageType, String patientInfo) {
        String filename = imageFile != null ? imageFile.getName() : "Fichier inconnu";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        return String.format("""
            📋 ANALYSE LOCALE DE RADIOGRAPHIE DENTAIRE
            ===============================================
            ⚠️ NOTE: API non disponible - Analyse locale générée
            
            📊 INFORMATIONS:
            • Fichier: %s
            • Type: %s
            • Date: %s
            • Patient: %s
            
            🔍 OBSERVATIONS GÉNÉRIQUES:
            
            1. ÉTAT GÉNÉRAL ESTIMÉ
               • 28-32 dents typiquement présentes
               • Occlusion: Normale (par défaut)
               • État général: Nécessite examen clinique
            
            2. PATHOLOGIES À VÉRIFIER:
               • Caries: Surfaces occlusales et interproximinales
               • Parodontite: Perte osseuse alvéolaire
               • Lésions apicales: Granulomes, kystes
               • Dents de sagesse: Inclusion, position
            
            3. RECOMMANDATIONS STANDARD:
               • Consultation dentaire obligatoire
               • Examen clinique complet
               • Détartrage si nécessaire
               • Contrôle annuel
            
            📞 PRENDRE RENDEZ-VOUS: 01 23 45 67 89
            ===============================================
            """, filename,
                imageType != null ? imageType : "Non spécifié",
                timestamp,
                patientInfo != null && !patientInfo.isEmpty() ? patientInfo : "Non spécifié");
    }

    /**
     * Teste la connexion aux APIs
     */
    public boolean testConnection() {
        try {
            FreeModel model = getCurrentModelEnum();

            if (model.getProvider() == ModelProvider.GEMINI) {
                return testGeminiConnection();
            } else {
                return testOpenRouterConnection();
            }
        } catch (Exception e) {
            System.err.println("❌ Test connexion échoué: " + e.getMessage());
            return false;
        }
    }

    private boolean testGeminiConnection() {
        try {
            if (geminiClient == null) {
                return false;
            }

            long startTime = System.currentTimeMillis();
            GenerateContentResponse response = geminiClient.models.generateContent(
                    getCurrentModel(),
                    "Test de connexion. Réponds 'Connecté'.",
                    null
            );
            long elapsedTime = System.currentTimeMillis() - startTime;

            System.out.println("✅ Test Gemini: OK en " + elapsedTime + "ms");
            System.out.println("✅ Réponse: " + response.text().substring(0, Math.min(50, response.text().length())));
            return true;
        } catch (Exception e) {
            System.err.println("❌ Test Gemini échoué: " + e.getMessage());
            return false;
        }
    }

    private boolean testOpenRouterConnection() {
        try {
            HttpClient client = HttpClient.newHttpClient();

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", currentModel);

            JSONArray messages = new JSONArray();
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", "Test de connexion. Réponds 'Connecté'.");
            messages.put(message);

            requestBody.put("messages", messages);
            requestBody.put("max_tokens", 20);
            requestBody.put("temperature", 0.1);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OPENROUTER_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + OPENROUTER_API_KEY)
                    .header("HTTP-Referer", "https://cabinetdentaire.app")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                    .build();

            long startTime = System.currentTimeMillis();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            long elapsedTime = System.currentTimeMillis() - startTime;

            System.out.println("✅ Test OpenRouter: " + response.statusCode() + " en " + elapsedTime + "ms");
            return response.statusCode() == 200;

        } catch (Exception e) {
            System.err.println("❌ Test OpenRouter échoué: " + e.getMessage());
            return false;
        }
    }

    // ===== GETTERS ET SETTERS =====

    private FreeModel getCurrentModelEnum() {
        for (FreeModel model : FreeModel.values()) {
            if (model.getModelId().equals(currentModel)) {
                return model;
            }
        }
        return FreeModel.GEMINI_2_FLASH;
    }

    public void setCurrentModel(String modelId) {
        for (FreeModel model : FreeModel.values()) {
            if (model.getModelId().equals(modelId)) {
                this.currentModel = modelId;
                System.out.println("🤖 Modèle IA sélectionné: " + model.getDisplayName() +
                        " (Provider: " + model.getProvider() +
                        ", Support images: " + (model.supportsImages() ? "Oui" : "Non") + ")");
                return;
            }
        }
        this.currentModel = FreeModel.GEMINI_2_FLASH.getModelId();
    }

    public String getCurrentModel() {
        return currentModel;
    }

    public String getCurrentModelDisplayName() {
        return getCurrentModelEnum().getDisplayName();
    }

    public String[] getAvailableModels() {
        FreeModel[] models = FreeModel.values();
        String[] displayNames = new String[models.length];
        for (int i = 0; i < models.length; i++) {
            displayNames[i] = models[i].getDisplayName() +
                    (models[i].supportsImages() ? " 📸" : "");
        }
        return displayNames;
    }

    public String[] getAvailableModelIds() {
        FreeModel[] models = FreeModel.values();
        String[] ids = new String[models.length];
        for (int i = 0; i < models.length; i++) {
            ids[i] = models[i].getModelId();
        }
        return ids;
    }

    public void setTemperature(double temperature) {
        this.temperature = Math.max(0.0, Math.min(2.0, temperature));
    }

    public double getTemperature() {
        return temperature;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = Math.max(100, Math.min(4000, maxTokens));
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public void clearCache() {
        analysisCache.clear();
        System.out.println("🗑️ Cache IA vidé");
    }

    public int getCacheSize() {
        return analysisCache.size();
    }
}