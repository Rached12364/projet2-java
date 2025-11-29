package com.example.cabinetdentaire.presentation.controllers;

import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import java.net.URL;

public class HomeController {

    @FXML
    private ImageView photo1, photo2, photo3, photo4, doctorProfile;

    @FXML
    public void initialize() {
        System.out.println("🏠 HomeController initialisé - Version épurée");

        // Chargement de la photo de profil
        loadProfileImage();

        // Chargement des photos de la galerie
        loadGalleryImages();

        System.out.println("✅ Configuration de la vue d'accueil épurée terminée");
    }

    private void loadProfileImage() {
        if (doctorProfile != null) {
            try {
                String profileImagePath = "/views/1763193025056.png";
                URL imageUrl = getClass().getResource(profileImagePath);

                if (imageUrl != null) {
                    Image profileImage = new Image(imageUrl.toString(), 120, 120, true, true);
                    doctorProfile.setImage(profileImage);
                    System.out.println("✅ Photo de profil circulaire chargée");
                } else {
                    System.err.println("❌ Photo de profil introuvable");
                }
            } catch (Exception e) {
                System.err.println("💥 Erreur photo de profil : " + e.getMessage());
            }
        }
    }

    private void loadGalleryImages() {
        String[] imageFiles = {
                "appareils-dentaire.png",
                "image.png",
                "photo-1588776814546-1ffcf47267a5.png",
                "radio-dentaire.png"
        };

        ImageView[] imageViews = {photo1, photo2, photo3, photo4};

        for (int i = 0; i < imageViews.length; i++) {
            if (imageViews[i] != null) {
                try {
                    String imagePath = "/views/" + imageFiles[i];
                    URL imageUrl = getClass().getResource(imagePath);

                    if (imageUrl != null) {
                        Image image = new Image(imageUrl.toString(), 280, 200, true, true);
                        imageViews[i].setImage(image);
                        System.out.println("✅ Photo galerie chargée : " + imageFiles[i]);
                    } else {
                        System.err.println("❌ Photo galerie introuvable : " + imageFiles[i]);
                    }
                } catch (Exception e) {
                    System.err.println("💥 Erreur photo " + imageFiles[i] + " : " + e.getMessage());
                }
            }
        }
    }
}