package com.example.cabinetdentaire.presentation.controllers;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;

public class ChatController implements Initializable {

    @FXML private VBox chatContainer;
    @FXML private ScrollPane chatScrollPane;
    @FXML private TextArea messageInput;
    @FXML private Button sendButton;
    @FXML private Label chatTitleLabel;
    @FXML private ComboBox<String> recipientComboBox;
    @FXML private Label onlineStatusLabel;
    @FXML private Label typingIndicator;
    @FXML private Label messageCountLabel;
    @FXML private Label connectionStatus;
    @FXML private Label timeLabel;
    @FXML private Label dateLabel;

    // Nouvelles références pour les ToggleButtons
    @FXML private ToggleButton boldToggle;
    @FXML private ToggleButton italicToggle;
    @FXML private ToggleButton underlineToggle;

    private List<ChatMessage> messages = new ArrayList<>();
    private String currentRecipient = "Secrétariat";
    private Random random = new Random();
    private Timeline clockTimeline;

    // Messages prédéfinis en français
    private final String[] frenchGreetings = {
            "Bonjour", "Salut", "Bon matin", "Bonsoir", "Comment ça va", "Où êtes-vous",
            "Qu'est-ce qui manque", "Merci", "Merci beaucoup", "Dieu vous bénisse",
            "Inchallah", "Avec vous", "Ça va", "Vivez", "Cher", "Salut", "CV", "Bien",
            "Vous voulez venir", "Beaucoup", "Bien", "Excellent", "Bravo", "Même",
            "Où", "Quoi", "Comment allez-vous", "Quand", "Y a-t-il", "Pas", "Oui",
            "Non", "De", "Maintenant", "Après", "Demain", "Avant", "Ajouter",
            "Soustraire", "Aider", "Regarder", "Écouter", "Vouloir", "Aimer", "Histoire"
    };

    private final String[] secretaryResponses = {
            "Bonjour Dr. Rachel! Comment ça va?",
            "Bonjour à vous! Comment allez-vous?",
            "Oui Dr. Où êtes-vous?",
            "Merci! Ça va avec vous",
            "Inchallah tout va bien",
            "Excellent! Je reviens tout de suite",
            "D'accord Dr. Inchallah",
            "Beaucoup Dr. je vais le mettre",
            "Vivez! Je reviens vers vous",
            "Inchallah Dr. vous pouvez venir",
            "Bravo! Inchallah ça va marcher",
            "Merci Dr. Dieu vous bénisse",
            "Pas de problème! Même",
            "Oui Dr. Inchallah ça va marcher",
            "Où Dr. Quoi?",
            "Non Dr. ça va dans la religion"
    };

    public static class ChatMessage {
        private String sender;
        private String content;
        private LocalDateTime timestamp;
        private boolean isMe;
        private boolean isRead;

        public ChatMessage(String sender, String content, boolean isMe) {
            this.sender = sender;
            this.content = content;
            this.timestamp = LocalDateTime.now();
            this.isMe = isMe;
            this.isRead = false;
        }

        public String getSender() { return sender; }
        public String getContent() { return content; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public boolean isMe() { return isMe; }
        public boolean isRead() { return isRead; }

        public void markAsRead() { this.isRead = true; }

        public String getFormattedTime() {
            return timestamp.format(DateTimeFormatter.ofPattern("HH:mm"));
        }

        public String getFormattedDate() {
            return timestamp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("🎯 ChatController français initialisé");
        setupChat();
        loadSampleFrenchMessages();
        setupListeners();
        initializeClock();
        setupFormattingButtons();
    }

    private void setupChat() {
        // Configuration
        if (messageInput != null) {
            messageInput.setWrapText(true);
            messageInput.setPromptText("🎤 Tapez votre message ici... (Ctrl+Entrée pour envoyer)");
        }

        if (chatScrollPane != null) {
            chatScrollPane.setFitToWidth(true);
            chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        }

        // Remplir le ComboBox
        if (recipientComboBox != null) {
            recipientComboBox.getItems().addAll(
                    "Secrétariat",
                    "Dr. Martin",
                    "Laboratoire Dentaire",
                    "Infirmière Sarah",
                    "Toute l'équipe"
            );
            recipientComboBox.setValue("Secrétariat");

            // Ajouter un écouteur pour changer le destinataire
            recipientComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    currentRecipient = newVal;
                    if (chatTitleLabel != null) {
                        chatTitleLabel.setText("💬 Chat - " + currentRecipient);
                    }
                    System.out.println("📞 Destinataire changé pour: " + currentRecipient);
                }
            });
        }

        // Titre du chat
        if (chatTitleLabel != null) chatTitleLabel.setText("💬 Chat - " + currentRecipient);
        if (onlineStatusLabel != null) onlineStatusLabel.setText("🟢 Connecté - Cabinet Dentaire");
        if (connectionStatus != null) connectionStatus.setText("🟢 Connecté");

        // Mettre à jour le compteur
        updateMessageCount();
    }

    private void setupFormattingButtons() {
        // Configuration des boutons de formatage
        if (boldToggle != null) {
            boldToggle.setOnAction(e -> toggleBoldFormatting());
        }

        if (italicToggle != null) {
            italicToggle.setOnAction(e -> toggleItalicFormatting());
        }

        if (underlineToggle != null) {
            underlineToggle.setOnAction(e -> toggleUnderlineFormatting());
        }
    }

    private void initializeClock() {
        // Mettre à jour l'heure et la date en temps réel
        clockTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            LocalDateTime now = LocalDateTime.now();
            if (timeLabel != null) {
                timeLabel.setText("🕐 " + now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            }
            if (dateLabel != null) {
                dateLabel.setText("📅 " + now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        }));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();
    }

    private void loadSampleFrenchMessages() {
        // Messages d'exemple en français
        messages.add(new ChatMessage("Secrétariat", "Bonjour Dr. Rachel! Bonne matinée 🌞", false));
        messages.add(new ChatMessage("Dr. Rachel", "Bonne matinée! Comment allez-vous? 😊", true));
        messages.add(new ChatMessage("Secrétariat", "Ça va bien, grâce à Dieu! Et vous? 💼", false));
        messages.add(new ChatMessage("Dr. Rachel", "Ça va! Où avez-vous rendez-vous maintenant? 📅", true));
        messages.add(new ChatMessage("Secrétariat", "Vous avez un patient à 10h et à 14h ⏰", false));
        messages.add(new ChatMessage("Dr. Rachel", "Excellent! Dieu vous bénisse 🙏", true));
        messages.add(new ChatMessage("Secrétariat", "Beaucoup Dr.! Inchallah ça va marcher 🤲", false));

        refreshChatDisplay();
    }

    private void setupListeners() {
        // Envoyer avec Entrée
        if (messageInput != null) {
            messageInput.setOnKeyPressed(event -> {
                if (event.getCode().toString().equals("ENTER") && event.isControlDown()) {
                    event.consume();
                    sendMessage();
                }
            });
        }

        // Changer de destinataire (déjà fait dans setupChat)

        // Indicateur de frappe
        if (messageInput != null && typingIndicator != null) {
            messageInput.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal.trim().isEmpty()) {
                    typingIndicator.setText("💭 En train d'écrire...");
                } else {
                    typingIndicator.setText("");
                }
            });
        }
    }

    @FXML
    private void sendMessage() {
        if (messageInput != null) {
            String text = messageInput.getText().trim();
            if (!text.isEmpty()) {
                System.out.println("✉️ Envoi du message: " + text);

                // Appliquer le formatage si nécessaire
                String formattedText = applyFormatting(text);

                ChatMessage newMessage = new ChatMessage("Dr. Rachel", formattedText + " 🇫🇷", true);
                messages.add(newMessage);
                messageInput.clear();

                // Réinitialiser les boutons de formatage
                resetFormattingButtons();

                if (typingIndicator != null) typingIndicator.setText("");
                refreshChatDisplay();
                updateMessageCount();

                // Simuler une réponse
                simulateSecretaryResponse(text);
            }
        }
    }

    private String applyFormatting(String text) {
        StringBuilder formattedText = new StringBuilder(text);

        // Appliquer le gras
        if (boldToggle != null && boldToggle.isSelected()) {
            formattedText.insert(0, "**").append("**");
        }

        // Appliquer l'italique
        if (italicToggle != null && italicToggle.isSelected()) {
            formattedText.insert(0, "*").append("*");
        }

        // Appliquer le souligné
        if (underlineToggle != null && underlineToggle.isSelected()) {
            formattedText.insert(0, "__").append("__");
        }

        return formattedText.toString();
    }

    private void resetFormattingButtons() {
        if (boldToggle != null) boldToggle.setSelected(false);
        if (italicToggle != null) italicToggle.setSelected(false);
        if (underlineToggle != null) underlineToggle.setSelected(false);
    }

    private void toggleBoldFormatting() {
        if (boldToggle != null && messageInput != null) {
            int start = messageInput.getSelection().getStart();
            int end = messageInput.getSelection().getEnd();

            if (start != end) {
                String selectedText = messageInput.getSelectedText();
                messageInput.replaceSelection("**" + selectedText + "**");
            }
        }
    }

    private void toggleItalicFormatting() {
        if (italicToggle != null && messageInput != null) {
            int start = messageInput.getSelection().getStart();
            int end = messageInput.getSelection().getEnd();

            if (start != end) {
                String selectedText = messageInput.getSelectedText();
                messageInput.replaceSelection("*" + selectedText + "*");
            }
        }
    }

    private void toggleUnderlineFormatting() {
        if (underlineToggle != null && messageInput != null) {
            int start = messageInput.getSelection().getStart();
            int end = messageInput.getSelection().getEnd();

            if (start != end) {
                String selectedText = messageInput.getSelectedText();
                messageInput.replaceSelection("__" + selectedText + "__");
            }
        }
    }

    // Méthodes pour les suggestions
    @FXML
    private void sendSuggestion1() {
        if (messageInput != null) {
            messageInput.setText("Bonjour 😊");
            sendMessage();
        }
    }

    @FXML
    private void sendSuggestion2() {
        if (messageInput != null) {
            messageInput.setText("Rendez-vous ? 📅");
            sendMessage();
        }
    }

    @FXML
    private void sendSuggestion3() {
        if (messageInput != null) {
            messageInput.setText("Merci ! 💙");
            sendMessage();
        }
    }

    @FXML
    private void sendSuggestion4() {
        if (messageInput != null) {
            messageInput.setText("Urgent ! 🚨");
            sendMessage();
        }
    }

    @FXML
    private void addTunisianFlag() {
        if (messageInput != null) {
            String currentText = messageInput.getText();
            messageInput.setText(currentText + " 🇫🇷");
            messageInput.positionCaret(messageInput.getText().length());
        }
    }

    @FXML
    private void clearMessage() {
        if (messageInput != null) {
            messageInput.clear();
        }
        if (typingIndicator != null) {
            typingIndicator.setText("");
        }
        resetFormattingButtons();
        System.out.println("🧹 Message effacé");
    }

    @FXML
    private void takePhoto() {
        showFrenchAlert("📷 Photo", "Fonctionnalité photo à implémenter! 📸", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void startVoiceRecording() {
        showFrenchAlert("🎤 Enregistrement", "Enregistrement vocal démarré! 🎵", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void copyText() {
        if (messageInput != null && messageInput.getSelectedText() != null && !messageInput.getSelectedText().isEmpty()) {
            messageInput.copy();
            showFrenchAlert("📋 Copier", "Texte copié! ✅", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void cutText() {
        if (messageInput != null && messageInput.getSelectedText() != null && !messageInput.getSelectedText().isEmpty()) {
            messageInput.cut();
            showFrenchAlert("✂️ Couper", "Texte coupé! ✅", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void checkSpelling() {
        if (messageInput != null && !messageInput.getText().trim().isEmpty()) {
            showFrenchAlert("📝 Orthographe", "Vérification orthographique démarrée! 🔍", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void pasteText() {
        if (messageInput != null) {
            messageInput.paste();
        }
    }

    private void simulateSecretaryResponse(String userMessage) {
        String response = getFrenchResponse(userMessage);

        new Thread(() -> {
            try {
                // Simuler un délai de frappe
                Thread.sleep(1000);
                Platform.runLater(() -> {
                    if (typingIndicator != null) {
                        typingIndicator.setText("💭 " + currentRecipient + " écrit...");
                    }
                });

                Thread.sleep(1500);
                Platform.runLater(() -> {
                    ChatMessage reply = new ChatMessage(currentRecipient, response, false);
                    messages.add(reply);
                    refreshChatDisplay();
                    updateMessageCount();
                    if (typingIndicator != null) typingIndicator.setText("");
                    System.out.println("🤖 Réponse du secrétariat: " + response);
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private String getFrenchResponse(String userMessage) {
        userMessage = userMessage.toLowerCase();

        if (userMessage.contains("bonjour") || userMessage.contains("salut")) {
            return "Bonjour Dr.! Comment ça va? 😊";
        } else if (userMessage.contains("comment") || userMessage.contains("ça va")) {
            return "Ça va bien, grâce à Dieu! Et vous? 💼";
        } else if (userMessage.contains("où") || userMessage.contains("lieu")) {
            return "Ici Dr.! Quoi? 🤔";
        } else if (userMessage.contains("rendez") || userMessage.contains("rdv")) {
            return "Vous avez un patient maintenant à " + (10 + random.nextInt(6)) + "h ⏰";
        } else if (userMessage.contains("merci") || userMessage.contains("dieu")) {
            return "Dieu vous bénisse Dr.! Beaucoup 🙏";
        } else if (userMessage.contains("urgence") || userMessage.contains("problème")) {
            return "Oui Dr.! Je reviens tout de suite 🚨";
        } else if (userMessage.contains("patient") || userMessage.contains("malade")) {
            return "Excellent! Inchallah ça va marcher 🤲";
        } else if (userMessage.contains("**") || userMessage.contains("*") || userMessage.contains("__")) {
            return "Wow! Votre formatage est excellent! 👍";
        } else {
            // Réponse aléatoire
            return secretaryResponses[random.nextInt(secretaryResponses.length)];
        }
    }

    private void refreshChatDisplay() {
        if (chatContainer == null) return;

        chatContainer.getChildren().clear();

        String lastDate = "";

        for (ChatMessage message : messages) {
            String messageDate = message.getFormattedDate();

            // Afficher la date si elle a changé
            if (!messageDate.equals(lastDate)) {
                Label dateLabel = new Label(messageDate + " 🇫🇷");
                dateLabel.setStyle("-fx-text-fill: #8B5FBF; -fx-font-size: 12px; " +
                        "-fx-padding: 10 0; -fx-alignment: center; -fx-font-weight: bold;");
                dateLabel.setMaxWidth(Double.MAX_VALUE);
                dateLabel.setAlignment(Pos.CENTER);
                chatContainer.getChildren().add(dateLabel);
                lastDate = messageDate;
            }

            // Créer le conteneur du message
            HBox messageContainer = new HBox();
            messageContainer.setPadding(new Insets(5, 10, 5, 10));
            messageContainer.setAlignment(message.isMe() ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

            if (message.isMe()) {
                // Message envoyé (médecin)
                VBox messageBubble = new VBox();
                messageBubble.setAlignment(Pos.CENTER_RIGHT);
                messageBubble.setPadding(new Insets(0, 0, 0, 50));

                HBox bubbleContent = new HBox();
                bubbleContent.setAlignment(Pos.CENTER_RIGHT);
                bubbleContent.setStyle("-fx-background-color: linear-gradient(to right, #8B5FBF, #6A11CB); " +
                        "-fx-background-radius: 20 20 5 20; " +
                        "-fx-padding: 10 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");

                VBox textContent = new VBox();
                textContent.setSpacing(3);

                // Gérer le formatage Markdown simple
                String content = message.getContent();
                content = content.replace("**", "").replace("*", "").replace("__", "");

                Label messageLabel = new Label(content);
                messageLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; " +
                        "-fx-wrap-text: true; -fx-max-width: 300;");
                messageLabel.setWrapText(true);

                Label timeLabel = new Label(message.getFormattedTime());
                timeLabel.setStyle("-fx-text-fill: #e0e0e0; -fx-font-size: 11px; -fx-alignment: center-right;");

                textContent.getChildren().addAll(messageLabel, timeLabel);
                bubbleContent.getChildren().add(textContent);
                messageBubble.getChildren().add(bubbleContent);
                messageContainer.getChildren().add(messageBubble);

            } else {
                // Message reçu
                HBox receivedMessage = new HBox();
                receivedMessage.setSpacing(10);
                receivedMessage.setAlignment(Pos.CENTER_LEFT);
                receivedMessage.setPadding(new Insets(0, 50, 0, 0));

                // Avatar avec effet
                Circle avatar = new Circle(20);
                avatar.setFill(Color.web("#6A11CB"));
                avatar.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);");

                // Bulle de message
                VBox messageBubble = new VBox();
                messageBubble.setSpacing(5);

                Label senderLabel = new Label(message.getSender());
                senderLabel.setStyle("-fx-text-fill: #6A11CB; -fx-font-size: 12px; " +
                        "-fx-font-weight: bold; -fx-padding: 0 0 0 10;");

                HBox bubbleContent = new HBox();
                bubbleContent.setStyle("-fx-background-color: #f0e6ff; " +
                        "-fx-background-radius: 20 20 20 5; " +
                        "-fx-padding: 10 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 3, 0, 0, 1);");

                VBox textContent = new VBox();
                textContent.setSpacing(3);

                Label messageLabel = new Label(message.getContent());
                messageLabel.setStyle("-fx-text-fill: #2c3e50; -fx-font-size: 14px; " +
                        "-fx-wrap-text: true; -fx-max-width: 300;");
                messageLabel.setWrapText(true);

                HBox messageFooter = new HBox();
                messageFooter.setSpacing(10);
                messageFooter.setAlignment(Pos.CENTER_LEFT);

                Label timeLabel = new Label(message.getFormattedTime());
                timeLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

                if (message.isRead()) {
                    Label readLabel = new Label("✓✓");
                    readLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 11px; -fx-font-weight: bold;");
                    messageFooter.getChildren().add(readLabel);
                }

                messageFooter.getChildren().add(timeLabel);
                textContent.getChildren().addAll(messageLabel, messageFooter);
                bubbleContent.getChildren().add(textContent);
                messageBubble.getChildren().addAll(senderLabel, bubbleContent);
                receivedMessage.getChildren().addAll(avatar, messageBubble);
                messageContainer.getChildren().add(receivedMessage);
            }

            chatContainer.getChildren().add(messageContainer);
        }

        // Scroll vers le bas
        Platform.runLater(() -> {
            if (chatScrollPane != null) {
                chatScrollPane.setVvalue(1.0);
            }
        });
    }

    private void updateMessageCount() {
        if (messageCountLabel != null) {
            int total = messages.size();
            int unread = (int) messages.stream().filter(m -> !m.isRead() && !m.isMe()).count();
            messageCountLabel.setText("📊 " + total + " messages (" + unread + " non lus)");
        }
    }

    // === MÉTHODES FXML ===

    @FXML
    private void handleBack() {
        System.out.println("🔙 Retour demandé depuis le chat");
        showFrenchAlert("🔙 Retour", "Vous voulez partir? d'accord! 👌", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleCall() {
        showFrenchAlert("📞 Appel", "Votre appel apparaît! 📱", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleVideo() {
        showFrenchAlert("📹 Vidéo", "Appel vidéo commence! 🎥", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void handleSettings() {
        showFrenchAlert("⚙️ Paramètres", "Paramètres du chat! ⚙️", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void attachFile() {
        showFrenchAlert("📎 Pièce jointe", "Voulez-vous ajouter un fichier? Inchallah!", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void showEmojiPicker() {
        showFrenchAlert("😊 Emojis", "Choisissez un emoji! 💙", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void clearChat() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Effacer Chat");
        confirmAlert.setHeaderText("Voulez-vous effacer tout le chat?");
        confirmAlert.setContentText("Vous ne pourrez pas le récupérer!");

        ButtonType ouiButton = new ButtonType("Oui");
        ButtonType nonButton = new ButtonType("Non", ButtonType.CANCEL.getButtonData());
        confirmAlert.getButtonTypes().setAll(ouiButton, nonButton);

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ouiButton) {
                messages.clear();
                refreshChatDisplay();
                updateMessageCount();
                showFrenchAlert("🗑️ Chat", "Chat effacé! 👍", Alert.AlertType.INFORMATION);
            }
        });
    }

    @FXML
    private void exportChat() {
        showFrenchAlert("💾 Export", "Chat va être exporté! 📤", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void toggleNotifications() {
        showFrenchAlert("🔔 Notifications", "Notifications activées! ✅", Alert.AlertType.INFORMATION);
    }

    private void showFrenchAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title + " 🇫🇷");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Nettoyage des ressources
    public void cleanup() {
        if (clockTimeline != null) {
            clockTimeline.stop();
        }
        System.out.println("🧹 ChatController nettoyé");
    }

    // Getters pour les tests
    public int getMessageCount() {
        return messages.size();
    }

    public void markAllAsRead() {
        messages.forEach(ChatMessage::markAsRead);
        refreshChatDisplay();
        updateMessageCount();
    }
}