package com.example.cabinetdentaire.presentation.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class ChatController implements Initializable {

    @FXML
    private VBox chatContainer;

    @FXML
    private ScrollPane chatScrollPane;

    @FXML
    private TextArea messageInput;

    @FXML
    private Button sendButton;

    @FXML
    private Label chatTitleLabel;

    @FXML
    private ComboBox<String> recipientComboBox;

    @FXML
    private Button attachButton;

    @FXML
    private Button emojiButton;

    @FXML
    private Label onlineStatusLabel;

    private List<ChatMessage> messages = new ArrayList<>();
    private String currentRecipient = "Secrétariat";

    // Classe pour représenter un message
    public static class ChatMessage {
        private String sender;
        private String content;
        private LocalDateTime timestamp;
        private boolean isMe; // true si c'est le médecin qui envoie
        private boolean isRead;
        private MessageType type; // TEXT, IMAGE, FILE

        public ChatMessage(String sender, String content, boolean isMe) {
            this.sender = sender;
            this.content = content;
            this.timestamp = LocalDateTime.now();
            this.isMe = isMe;
            this.isRead = false;
            this.type = MessageType.TEXT;
        }

        public enum MessageType {
            TEXT, IMAGE, FILE
        }

        // Getters
        public String getSender() { return sender; }
        public String getContent() { return content; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public boolean isMe() { return isMe; }
        public boolean isRead() { return isRead; }
        public MessageType getType() { return type; }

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
        System.out.println("🎯 ChatController initialisé");
        setupChat();
        loadSampleMessages();
        setupListeners();
    }

    private void setupChat() {
        // Configuration du TextArea
        messageInput.setWrapText(true);
        messageInput.setPromptText("Tapez votre message ici...");

        // Configuration du ScrollPane
        chatScrollPane.setFitToWidth(true);
        // ❌ LIAISON INCORRECTE SUPPRIMÉE
        // chatScrollPane.vvalueProperty().bind(chatContainer.heightProperty());

        // Remplir le ComboBox des destinataires
        recipientComboBox.getItems().addAll(
                "Secrétariat",
                "Dr. Martin (Collègue)",
                "Laboratoire Dentaire",
                "Infirmière Sarah",
                "Toute l'équipe"
        );
        recipientComboBox.setValue("Secrétariat");

        // Configurer les boutons
        sendButton.setGraphic(new Label("📤"));
        attachButton.setGraphic(new Label("📎"));
        emojiButton.setGraphic(new Label("😊"));

        // Statut en ligne
        onlineStatusLabel.setText("● En ligne");
        onlineStatusLabel.setStyle("-fx-text-fill: #51CF66; -fx-font-weight: bold;");

        // Titre du chat
        chatTitleLabel.setText("Chat - " + currentRecipient);
    }

    private void loadSampleMessages() {
        // Messages d'exemple pour simulation
        messages.add(new ChatMessage("Secrétariat",
                "Bonjour Docteur, le patient M. Dupont a confirmé son rendez-vous de demain à 14h.",
                false));

        messages.add(new ChatMessage("Dr. Rachel",
                "Merci, pouvez-vous préparer son dossier médical ?",
                true));

        messages.add(new ChatMessage("Secrétariat",
                "Bien sûr, tout est prêt. Avez-vous besoin des dernières radiographies ?",
                false));

        messages.add(new ChatMessage("Dr. Rachel",
                "Oui, et préparez aussi le devis pour le traitement orthodontique.",
                true));

        messages.add(new ChatMessage("Secrétariat",
                "Le laboratoire vient de confirmer la livraison des couronnes pour jeudi.",
                false));

        refreshChatDisplay();
    }

    private void setupListeners() {
        // Envoyer avec Entrée
        messageInput.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER") && !event.isShiftDown()) {
                event.consume();
                sendMessage();
            }
        });

        // Changer de destinataire
        recipientComboBox.setOnAction(e -> {
            currentRecipient = recipientComboBox.getValue();
            chatTitleLabel.setText("Chat - " + currentRecipient);
            System.out.println("📞 Destinataire changé pour: " + currentRecipient);
        });

        // Bouton envoyer
        sendButton.setOnAction(e -> sendMessage());

        // Bouton pièce jointe
        attachButton.setOnAction(e -> attachFile());

        // Bouton emoji
        emojiButton.setOnAction(e -> showEmojiPicker());
    }

    @FXML
    private void sendMessage() {
        String text = messageInput.getText().trim();
        if (!text.isEmpty()) {
            System.out.println("✉️ Envoi du message: " + text);
            ChatMessage newMessage = new ChatMessage("Dr. Rachel", text, true);
            messages.add(newMessage);
            messageInput.clear();
            refreshChatDisplay();

            // Simuler une réponse automatique du secrétariat
            simulateSecretaryResponse(text);
        }
    }

    private void simulateSecretaryResponse(String userMessage) {
        String response = "";

        if (userMessage.toLowerCase().contains("rendez-vous") ||
                userMessage.toLowerCase().contains("rdv")) {
            response = "Je vérifie l'agenda et vous confirme dans quelques instants.";
        } else if (userMessage.toLowerCase().contains("patient") ||
                userMessage.toLowerCase().contains("dossier")) {
            response = "Je prépare le dossier médical immédiatement.";
        } else if (userMessage.toLowerCase().contains("commande") ||
                userMessage.toLowerCase().contains("fournitures")) {
            response = "La commande sera passée aujourd'hui même.";
        } else if (userMessage.toLowerCase().contains("urgence")) {
            response = "Je m'occupe de l'urgence tout de suite.";
        } else {
            response = "Message reçu, je traite votre demande.";
        }

        final String finalResponse = response;

        new Thread(() -> {
            try {
                Thread.sleep(1500);
                javafx.application.Platform.runLater(() -> {
                    ChatMessage reply = new ChatMessage(currentRecipient, finalResponse, false);
                    messages.add(reply);
                    refreshChatDisplay();
                    System.out.println("🤖 Réponse automatique: " + finalResponse);
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void refreshChatDisplay() {
        chatContainer.getChildren().clear();

        String lastDate = "";

        for (ChatMessage message : messages) {
            String messageDate = message.getFormattedDate();

            // Afficher la date si elle a changé
            if (!messageDate.equals(lastDate)) {
                Label dateLabel = new Label(messageDate);
                dateLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 12px; " +
                        "-fx-padding: 10 0; -fx-alignment: center;");
                dateLabel.setMaxWidth(Double.MAX_VALUE);
                dateLabel.setAlignment(Pos.CENTER);
                chatContainer.getChildren().add(dateLabel);
                lastDate = messageDate;
            }

            // Créer le conteneur du message
            HBox messageContainer = new HBox();
            messageContainer.setPadding(new Insets(5, 10, 5, 10));
            messageContainer.setAlignment(message.isMe() ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

            // Contenu du message
            VBox messageContent = new VBox();
            messageContent.setSpacing(2);
            messageContent.setPadding(new Insets(10, 15, 10, 15));

            // Style selon l'expéditeur
            if (message.isMe()) {
                // Message envoyé par moi (médecin)
                messageContent.setStyle("-fx-background-color: #8B5FBF; " +
                        "-fx-background-radius: 15 15 5 15; " +
                        "-fx-border-radius: 15 15 5 15;");

                VBox messageBubble = new VBox();
                messageBubble.setAlignment(Pos.CENTER_RIGHT);

                // Texte du message
                Label messageLabel = new Label(message.getContent());
                messageLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; " +
                        "-fx-wrap-text: true; -fx-max-width: 400;");
                messageLabel.setWrapText(true);

                // Heure
                Label timeLabel = new Label(message.getFormattedTime());
                timeLabel.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 11px;");

                messageContent.getChildren().addAll(messageLabel, timeLabel);
                messageBubble.getChildren().add(messageContent);
                messageContainer.getChildren().add(messageBubble);

            } else {
                // Message reçu
                HBox receivedMessage = new HBox();
                receivedMessage.setSpacing(10);
                receivedMessage.setAlignment(Pos.CENTER_LEFT);

                // Avatar de l'expéditeur
                Circle avatar = new Circle(20);
                avatar.setFill(Color.web("#4A3A7D"));

                VBox avatarContainer = new VBox(avatar);
                avatarContainer.setAlignment(Pos.TOP_CENTER);

                // Bulle de message
                VBox messageBubble = new VBox();
                messageBubble.setSpacing(5);

                // Nom de l'expéditeur
                Label senderLabel = new Label(message.getSender());
                senderLabel.setStyle("-fx-text-fill: #A0AEC0; -fx-font-size: 12px; " +
                        "-fx-font-weight: bold;");

                // Contenu du message
                VBox bubbleContent = new VBox();
                bubbleContent.setPadding(new Insets(10, 15, 10, 15));
                bubbleContent.setStyle("-fx-background-color: #3A2A6D; " +
                        "-fx-background-radius: 15 15 15 5; " +
                        "-fx-border-radius: 15 15 15 5;");

                Label messageLabel = new Label(message.getContent());
                messageLabel.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 14px; " +
                        "-fx-wrap-text: true; -fx-max-width: 400;");
                messageLabel.setWrapText(true);

                // Heure et statut de lecture
                HBox messageFooter = new HBox();
                messageFooter.setSpacing(10);

                Label timeLabel = new Label(message.getFormattedTime());
                timeLabel.setStyle("-fx-text-fill: #CBD5E0; -fx-font-size: 11px;");

                if (message.isRead()) {
                    Label readLabel = new Label("✓✓");
                    readLabel.setStyle("-fx-text-fill: #51CF66; -fx-font-size: 11px;");
                    messageFooter.getChildren().add(readLabel);
                }

                messageFooter.getChildren().add(timeLabel);

                bubbleContent.getChildren().addAll(messageLabel, messageFooter);
                messageBubble.getChildren().addAll(senderLabel, bubbleContent);
                receivedMessage.getChildren().addAll(avatarContainer, messageBubble);
                messageContainer.getChildren().add(receivedMessage);
            }

            chatContainer.getChildren().add(messageContainer);
        }

        // ✅ CORRECTION : Scroll vers le bas après rendu
        javafx.application.Platform.runLater(() -> {
            if (chatScrollPane != null) {
                chatScrollPane.setVvalue(1.0);
            }
        });
    }

    @FXML
    private void attachFile() {
        showToast("📎 Fonctionnalité pièce jointe - À implémenter avec FileChooser");
        System.out.println("📎 Bouton pièce jointe cliqué");
    }

    @FXML
    private void showEmojiPicker() {
        showToast("😊 Sélecteur d'emoji - À implémenter");
        System.out.println("😊 Bouton emoji cliqué");
    }

    @FXML
    private void clearChat() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Effacer le chat");
        confirmAlert.setHeaderText("Êtes-vous sûr de vouloir effacer tout le chat ?");
        confirmAlert.setContentText("Cette action est irréversible.");

        ButtonType ouiButton = new ButtonType("Oui");
        ButtonType nonButton = new ButtonType("Non", ButtonType.CANCEL.getButtonData());
        confirmAlert.getButtonTypes().setAll(ouiButton, nonButton);

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ouiButton) {
                messages.clear();
                refreshChatDisplay();
                showToast("🗑️ Chat effacé");
                System.out.println("🗑️ Chat effacé par l'utilisateur");
            }
        });
    }

    @FXML
    private void exportChat() {
        showToast("📤 Export du chat - À implémenter");
        System.out.println("📤 Export du chat demandé");
    }

    @FXML
    private void toggleNotifications() {
        showToast("🔔 Notifications du chat - À implémenter");
        System.out.println("🔔 Notifications du chat modifiées");
    }

    @FXML
    private void handleBack() {
        System.out.println("🔙 Retour demandé");
        showToast("🔙 Retour - À implémenter");
    }

    @FXML
    private void handleCall() {
        showToast("📞 Appel en cours...");
        System.out.println("📞 Appel lancé");
    }

    @FXML
    private void handleVideo() {
        showToast("📹 Appel vidéo en cours...");
        System.out.println("📹 Appel vidéo lancé");
    }

    @FXML
    private void handleSettings() {
        showToast("⚙️ Paramètres du chat");
        System.out.println("⚙️ Paramètres du chat ouverts");
    }

    private void showToast(String message) {
        System.out.println("[CHAT TOAST] " + message);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Chat");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Méthodes publiques pour interagir avec d'autres parties de l'application
    public void sendMessageToSecretary(String message) {
        ChatMessage newMessage = new ChatMessage("Dr. Rachel", message, true);
        messages.add(newMessage);
        refreshChatDisplay();
        simulateSecretaryResponse(message);
    }

    public void setRecipient(String recipient) {
        currentRecipient = recipient;
        recipientComboBox.setValue(recipient);
        chatTitleLabel.setText("Chat - " + recipient);
        System.out.println("📞 Destinataire défini sur: " + recipient);
    }

    public int getUnreadMessagesCount() {
        return (int) messages.stream().filter(m -> !m.isRead() && !m.isMe()).count();
    }

    public void markAllAsRead() {
        messages.forEach(ChatMessage::markAsRead);
        refreshChatDisplay();
        System.out.println("✓✓ Tous les messages marqués comme lus");
    }

    public List<ChatMessage> getMessages() {
        return new ArrayList<>(messages);
    }
}