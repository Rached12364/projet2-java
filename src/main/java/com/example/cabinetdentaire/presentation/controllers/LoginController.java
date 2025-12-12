// src/main/java/com/example/cabinetdentaire/presentation/controllers/LoginController.java
package com.example.cabinetdentaire.presentation.controllers;

import com.example.cabinetdentaire.presentation.MainApplication;
import com.example.cabinetdentaire.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorMessage;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Champs requis");
            return;
        }

        var user = AuthService.authenticate(username, password);
        if (user != null) {
            AuthService.setCurrentUser(user);
            // Fermer la fenêtre de login
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.close();
            // Charger la vue principale SANS argument
            MainApplication.loadMainView(); // ✅ CORRIGÉ : appel sans paramètre
        } else {
            showError("Identifiants invalides");
        }
    }

    private void showError(String message) {
        errorMessage.setText(message);
        errorMessage.setVisible(true);
    }

    public static class ChatController implements Initializable {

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
        public class ChatMessage {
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

            public String getFormattedTime() {
                return timestamp.format(DateTimeFormatter.ofPattern("HH:mm"));
            }

            public String getFormattedDate() {
                return timestamp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            }
        }

        @Override
        public void initialize(URL location, ResourceBundle resources) {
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
            chatScrollPane.vvalueProperty().bind(chatContainer.heightProperty());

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
                // Dans une vraie app, on chargerait l'historique avec ce destinataire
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
                ChatMessage newMessage = new ChatMessage("Dr. Rachel", text, true);
                messages.add(newMessage);
                messageInput.clear();
                refreshChatDisplay();

                // Simuler une réponse automatique du secrétariat
                simulateSecretaryResponse(text);
            }
        }

        private void simulateSecretaryResponse(String userMessage) {
            // Simulation de réponses automatiques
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

            // CORRECTION: Créer une copie finale de la variable pour l'utiliser dans la lambda
            final String finalResponse = response;

            // Ajouter la réponse après un délai
            new Thread(() -> {
                try {
                    Thread.sleep(1500); // 1.5 secondes de délai
                    javafx.application.Platform.runLater(() -> {
                        ChatMessage reply = new ChatMessage(currentRecipient, finalResponse, false);
                        messages.add(reply);
                        refreshChatDisplay();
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
        }

        @FXML
        private void attachFile() {
            // Dans une vraie application, on utiliserait FileChooser
            showToast("Fonctionnalité pièce jointe - À implémenter avec FileChooser");
        }

        @FXML
        private void showEmojiPicker() {
            // Dans une vraie application, on afficherait un sélecteur d'emoji
            showToast("Sélecteur d'emoji - À implémenter");
        }

        @FXML
        private void clearChat() {
            messages.clear();
            refreshChatDisplay();
            showToast("Chat effacé");
        }

        @FXML
        private void exportChat() {
            showToast("Export du chat - À implémenter");
        }

        @FXML
        private void toggleNotifications() {
            showToast("Notifications du chat - À implémenter");
        }

        private void showToast(String message) {
            System.out.println("[CHAT] " + message);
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
        }

        public int getUnreadMessagesCount() {
            return (int) messages.stream().filter(m -> !m.isRead() && !m.isMe()).count();
        }
    }
}