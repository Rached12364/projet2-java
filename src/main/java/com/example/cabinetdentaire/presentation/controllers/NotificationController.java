package com.example.cabinetdentaire.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class NotificationController implements Initializable {

    @FXML
    private VBox notificationsList;

    @FXML
    private Label totalNotificationsLabel;

    @FXML
    private Label unreadNotificationsLabel;

    @FXML
    private Label urgentNotificationsLabel;

    @FXML
    private Label lastUpdateLabel;

    // Déclarations pour les boutons de filtre
    @FXML
    private Button filterAllButton;
    @FXML
    private Button filterUnreadButton;
    @FXML
    private Button filterUrgentButton;
    @FXML
    private Button filterRemindersButton;

    private List<Notification> notifications = new ArrayList<>();
    private String currentFilter = "all";
    private LocalDateTime lastUpdateTime = LocalDateTime.now();

    // Classe Notification interne
    public class Notification {
        private String id;
        private String category;
        private String title;
        private String message;
        private LocalDateTime time;
        private String type; // urgent, reminder, message, system
        private boolean read;

        public Notification(String category, String title, String message,
                            LocalDateTime time, String type, boolean read) {
            this.id = "notif_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
            this.category = category;
            this.title = title;
            this.message = message;
            this.time = time;
            this.type = type;
            this.read = read;
        }

        public String getId() { return id; }
        public String getCategory() { return category; }
        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public LocalDateTime getTime() { return time; }
        public String getType() { return type; }
        public boolean isRead() { return read; }
        public void setRead(boolean read) { this.read = read; }

        public String getTypeEmoji() {
            return switch (type) {
                case "urgent" -> "🚨";
                case "reminder" -> "⏰";
                case "message" -> "💬";
                case "system" -> "⚙️";
                default -> "📢";
            };
        }

        public String getFormattedTime() {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");
            DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            if (time.toLocalDate().equals(now.toLocalDate())) {
                return "Aujourd'hui à " + time.format(timeFormat);
            } else if (time.toLocalDate().equals(now.minusDays(1).toLocalDate())) {
                return "Hier à " + time.format(timeFormat);
            } else {
                return time.format(dateTimeFormat);
            }
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadSampleNotifications();
        updateStatistics();
        loadNotifications();
        updateLastUpdateTime();
        updateFilterButtons("all");
    }

    private void loadSampleNotifications() {
        notifications.clear();

        // Notifications comme dans votre capture
        notifications.add(new Notification(
                "URGENT",
                "Annulation de rendez-vous",
                "Le patient Ahmed Hassan a annulé son rendez-vous de demain à 10h00. Veuillez contacter le patient pour reprogrammer.",
                LocalDateTime.now().minusHours(2),
                "urgent",
                false
        ));

        notifications.add(new Notification(
                "URGENT",
                "Patient en attente",
                "Mme Sophie Dubois attend depuis 20 minutes en salle d'attente. Priorité élevée.",
                LocalDateTime.now().minusMinutes(30),
                "urgent",
                false
        ));

        notifications.add(new Notification(
                "RAPPEL",
                "Rappel de traitement",
                "Le traitement orthodontique de Sofia Martinez nécessite un suivi dans 3 jours.",
                LocalDateTime.now().minusDays(1),
                "reminder",
                false
        ));

        notifications.add(new Notification(
                "RAPPEL",
                "Commande de matériel",
                "Pensez à commander des fournitures dentaires pour le mois prochain.",
                LocalDateTime.now().minusHours(12),
                "reminder",
                true
        ));

        notifications.add(new Notification(
                "MESSAGE",
                "Nouveau message du laboratoire",
                "Le laboratoire dentaire a confirmé la livraison des couronnes pour jeudi prochain.",
                LocalDateTime.now().minusDays(1).plusHours(3),
                "message",
                false
        ));

        notifications.add(new Notification(
                "SYSTÈME",
                "Mise à jour disponible",
                "Une nouvelle version du logiciel Cabinet Dentaire Pro (v2.1.0) est disponible.",
                LocalDateTime.now().minusDays(2),
                "system",
                true
        ));

        notifications.add(new Notification(
                "SYSTÈME",
                "Sauvegarde réussie",
                "La sauvegarde automatique de la base de données a été effectuée avec succès.",
                LocalDateTime.now().minusHours(6),
                "system",
                false
        ));
    }

    @FXML
    private void handleMarkAllAsRead() {
        for (Notification notification : notifications) {
            notification.setRead(true);
        }
        updateStatistics();
        loadNotifications();
        showToast("✓ Toutes les notifications marquées comme lues");
    }

    @FXML
    private void handleDeleteAll() {
        notifications.clear();
        updateStatistics();
        loadNotifications();
        showToast("✓ Toutes les notifications ont été supprimées");
    }

    @FXML
    private void handleFilterAll() {
        currentFilter = "all";
        loadNotifications();
        updateFilterButtons("all");
    }

    @FXML
    private void handleFilterUnread() {
        currentFilter = "unread";
        loadNotifications();
        updateFilterButtons("unread");
    }

    @FXML
    private void handleFilterUrgent() {
        currentFilter = "urgent";
        loadNotifications();
        updateFilterButtons("urgent");
    }

    @FXML
    private void handleFilterReminders() {
        currentFilter = "reminder";
        loadNotifications();
        updateFilterButtons("reminder");
    }

    @FXML
    private void handleRefresh() {
        lastUpdateTime = LocalDateTime.now();
        updateLastUpdateTime();
        updateStatistics();
        showToast("✓ Notifications actualisées");
    }

    @FXML
    private void handleNotificationSettings() {
        showToast("⚙️ Ouvrir les paramètres des notifications");
    }

    private void updateStatistics() {
        long total = notifications.size();
        long unread = notifications.stream().filter(n -> !n.isRead()).count();
        long urgent = notifications.stream()
                .filter(n -> "urgent".equals(n.getType()) && !n.isRead())
                .count();

        totalNotificationsLabel.setText(String.valueOf(total));
        unreadNotificationsLabel.setText(String.valueOf(unread));
        urgentNotificationsLabel.setText(String.valueOf(urgent));
    }

    private void loadNotifications() {
        notificationsList.getChildren().clear();

        List<Notification> filteredNotifications = notifications.stream()
                .filter(this::matchesFilter)
                .toList();

        for (Notification notification : filteredNotifications) {
            VBox notificationItem = createNotificationItem(notification);
            notificationsList.getChildren().add(notificationItem);
        }

        if (filteredNotifications.isEmpty()) {
            showEmptyState();
        }
    }

    private void showEmptyState() {
        VBox emptyContainer = new VBox();
        emptyContainer.setAlignment(Pos.CENTER);
        emptyContainer.setPadding(new Insets(40, 0, 40, 0));

        Label emptyIcon = new Label("📭");
        emptyIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: #8B5FBF;");

        Label emptyLabel = new Label("Aucune notification");
        emptyLabel.setStyle("-fx-text-fill: #A0AEC0; -fx-font-size: 18px; -fx-font-weight: bold;");

        Label emptySubLabel = new Label("Tout est à jour !");
        emptySubLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 14px;");

        emptyContainer.getChildren().addAll(emptyIcon, emptyLabel, emptySubLabel);
        notificationsList.getChildren().add(emptyContainer);
    }

    private boolean matchesFilter(Notification notification) {
        return switch (currentFilter) {
            case "unread" -> !notification.isRead();
            case "urgent" -> "urgent".equals(notification.getType());
            case "reminder" -> "reminder".equals(notification.getType());
            default -> true; // "all"
        };
    }

    private VBox createNotificationItem(Notification notification) {
        VBox notificationItem = new VBox();
        notificationItem.getStyleClass().add("notification-item");

        // Ajouter la classe du type
        notificationItem.getStyleClass().add(notification.getType());

        // Ajouter classe read/unread
        if (notification.isRead()) {
            notificationItem.getStyleClass().add("read");
        } else {
            notificationItem.getStyleClass().add("unread");
        }

        notificationItem.setSpacing(12);
        notificationItem.setPadding(new Insets(16));

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(10);

        // Icône
        Label iconLabel = new Label(notification.getTypeEmoji());
        iconLabel.setStyle("-fx-font-size: 20px;");

        // Type avec meilleure lisibilité
        Label typeLabel = new Label(notification.getCategory());
        typeLabel.setStyle("-fx-text-fill: " + getTypeColor(notification) +
                "; -fx-font-size: 14px; -fx-font-weight: bold;");

        header.getChildren().addAll(iconLabel, typeLabel);

        // Titre avec meilleure lisibilité
        Label titleLabel = new Label(notification.getTitle());
        titleLabel.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");
        titleLabel.setWrapText(true);

        // Message avec meilleure lisibilité
        Text messageText = new Text(notification.getMessage());
        messageText.setStyle("-fx-fill: #E0E0E0; -fx-font-size: 14px;");
        messageText.setWrappingWidth(700); // Largeur ajustée

        // Temps avec meilleure lisibilité
        Label timeLabel = new Label(notification.getFormattedTime());
        timeLabel.setStyle("-fx-text-fill: #A0AEC0; -fx-font-size: 12px; -fx-font-style: italic;");

        // Actions avec meilleur espacement
        HBox actions = new HBox();
        actions.setSpacing(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        actions.setPadding(new Insets(10, 0, 0, 0));

        if (!notification.isRead()) {
            Button markReadBtn = new Button("Marquer comme lu");
            markReadBtn.setStyle("-fx-background-color: #718096; -fx-text-fill: white; " +
                    "-fx-padding: 6 12; -fx-background-radius: 4;");
            markReadBtn.setOnAction(e -> markAsRead(notification));
            actions.getChildren().add(markReadBtn);
        }

        Button actionBtn = new Button(getActionText(notification));
        actionBtn.setStyle("-fx-background-color: " + getButtonColor(notification) +
                "; -fx-text-fill: white; -fx-padding: 6 12; -fx-background-radius: 4;");
        actionBtn.setOnAction(e -> handleNotificationAction(notification, actionBtn.getText()));
        actions.getChildren().add(actionBtn);

        Button deleteBtn = new Button("Supprimer");
        deleteBtn.setStyle("-fx-background-color: #C44569; -fx-text-fill: white; " +
                "-fx-padding: 6 12; -fx-background-radius: 4;");
        deleteBtn.setOnAction(e -> deleteNotification(notification));
        actions.getChildren().add(deleteBtn);

        // Assembler
        notificationItem.getChildren().addAll(header, titleLabel, messageText, timeLabel, actions);

        return notificationItem;
    }

    private String getTypeColor(Notification notification) {
        return switch (notification.getType()) {
            case "urgent" -> "#FF6B6B";
            case "reminder" -> "#FFA94D";
            case "message" -> "#4FC3F7";
            case "system" -> "#9F7AEA";
            default -> "#FFFFFF";
        };
    }

    private String getButtonColor(Notification notification) {
        return switch (notification.getType()) {
            case "urgent" -> "#51CF66";
            case "reminder" -> "#FFA94D";
            case "message" -> "#8B5FBF";
            default -> "#5D4B8E";
        };
    }

    private String getActionText(Notification notification) {
        return switch (notification.getType()) {
            case "urgent" -> "Voir urgence";
            case "reminder" -> "Planifier";
            case "message" -> "Répondre";
            default -> "Voir détails";
        };
    }

    // MÉTHODE MANQUANTE - AJOUTÉE ICI
    private void handleNotificationAction(Notification notification, String action) {
        switch (notification.getType()) {
            case "urgent":
                showToast("🔍 " + action + ": " + notification.getTitle());
                // Ici, vous pourriez naviguer vers la vue patient/rendez-vous
                break;
            case "reminder":
                showToast("📅 " + action + ": " + notification.getTitle());
                // Ouvrir le calendrier à la date appropriée
                break;
            case "message":
                showToast("💬 " + action + ": " + notification.getTitle());
                // Ouvrir la messagerie
                break;
            case "system":
                showToast("⚙️ " + action + ": " + notification.getTitle());
                // Ouvrir les paramètres système
                break;
        }

        // Marquer comme lu après action
        if (!notification.isRead()) {
            markAsRead(notification);
        }
    }

    private void markAsRead(Notification notification) {
        notification.setRead(true);
        updateStatistics();
        loadNotifications();
    }

    private void deleteNotification(Notification notification) {
        notifications.remove(notification);
        updateStatistics();
        loadNotifications();
        showToast("✓ Notification supprimée");
    }

    private void updateLastUpdateTime() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        lastUpdateLabel.setText("Dernière mise à jour: " + time);
    }

    private void updateFilterButtons(String activeFilter) {
        // Réinitialiser tous les boutons
        String style = "-fx-background-color: #3A2A6D; -fx-text-fill: #E2E8F0;";

        if (filterAllButton != null) filterAllButton.setStyle(style);
        if (filterUnreadButton != null) filterUnreadButton.setStyle(style);
        if (filterUrgentButton != null) filterUrgentButton.setStyle(style);
        if (filterRemindersButton != null) filterRemindersButton.setStyle(style);

        // Style actif
        String activeStyle = "-fx-background-color: #8B5FBF; -fx-text-fill: white;";

        switch (activeFilter) {
            case "all":
                if (filterAllButton != null) filterAllButton.setStyle(activeStyle);
                break;
            case "unread":
                if (filterUnreadButton != null) filterUnreadButton.setStyle(activeStyle);
                break;
            case "urgent":
                if (filterUrgentButton != null) filterUrgentButton.setStyle(activeStyle);
                break;
            case "reminder":
                if (filterRemindersButton != null) filterRemindersButton.setStyle(activeStyle);
                break;
        }
    }

    private void showToast(String message) {
        System.out.println("Notification: " + message);

        // Mettre à jour le label de dernière mise à jour temporairement
        String originalText = lastUpdateLabel.getText();
        lastUpdateLabel.setText("Action: " + message);

        // Réinitialiser après 3 secondes
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                javafx.application.Platform.runLater(() -> {
                    updateLastUpdateTime();
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // =============== MÉTHODES PUBLIQUES ===============

    /**
     * Ajoute une notification urgente
     */
    public void addUrgentNotification(String title, String message) {
        Notification notification = new Notification(
                "URGENT",
                title,
                message,
                LocalDateTime.now(),
                "urgent",
                false
        );
        notifications.add(0, notification);
        updateStatistics();
        loadNotifications();
        lastUpdateTime = LocalDateTime.now();
        updateLastUpdateTime();
    }

    /**
     * Ajoute une notification de rappel
     */
    public void addReminderNotification(String title, String message) {
        Notification notification = new Notification(
                "RAPPEL",
                title,
                message,
                LocalDateTime.now(),
                "reminder",
                false
        );
        notifications.add(0, notification);
        updateStatistics();
        loadNotifications();
        lastUpdateTime = LocalDateTime.now();
        updateLastUpdateTime();
    }

    /**
     * Récupère le nombre de notifications non lues
     */
    public int getUnreadCount() {
        return (int) notifications.stream().filter(n -> !n.isRead()).count();
    }

    /**
     * Récupère le nombre de notifications urgentes non lues
     */
    public int getUrgentCount() {
        return (int) notifications.stream()
                .filter(n -> "urgent".equals(n.getType()) && !n.isRead())
                .count();
    }

    /**
     * Rafraîchir manuellement les notifications
     */
    public void refreshNotifications() {
        handleRefresh();
    }
}