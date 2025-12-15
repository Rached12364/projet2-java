package com.example.cabinetdentaire.presentation.controllers;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.web.WebView;
import javafx.scene.web.WebEngine;
import javafx.concurrent.Worker;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.effect.Glow;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.Lighting;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.util.Duration;
import javafx.scene.paint.Color;
import javafx.scene.chart.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Group;
import javafx.scene.text.Text;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class HomeController implements Initializable {

    // === Références FXML ===
    @FXML private WebView model3dWebView;
    @FXML private StackPane model3dPane;
    @FXML private Label viewModeLabel;
    @FXML private Label renderModeLabel;
    @FXML private Label triangleCountLabel;
    @FXML private Label vertexCountLabel;
    @FXML private Label fpsLabel;
    @FXML private Label memoryLabel;
    @FXML private Label rotationStatusText;
    @FXML private Label fpsStatusText;
    @FXML private Label triangleStatusText;
    @FXML private Label zoomValueLabel;
    @FXML private Label opacityValueLabel;
    @FXML private Label cubeRotationLabel;
    @FXML private Label cubeColorLabel;
    @FXML private Label cubeFpsLabel;
    @FXML private Label cubeModeLabel;

    @FXML private Slider zoomSlider;
    @FXML private Slider opacitySlider;
    @FXML private ToggleButton wireframeToggle;
    @FXML private ToggleButton fullViewBtn;
    @FXML private ToggleButton upperViewBtn;
    @FXML private ToggleButton lowerViewBtn;
    @FXML private ToggleButton explodedViewBtn;
    @FXML private Button autoRotateBtn;
    @FXML private Button stopRotationBtn;
    @FXML private Button resetRotationBtn;
    @FXML private Button screenshotBtn;
    @FXML private Button fullscreenBtn;
    @FXML private Button resetAllBtn;

    // === Références pour le Cube 3D ===
    @FXML private StackPane cube3dContainer;
    @FXML private Group cubeGroup;
    @FXML private Rectangle cubeFront;
    @FXML private Rectangle cubeBack;
    @FXML private Rectangle cubeTop;
    @FXML private Rectangle cubeBottom;
    @FXML private Rectangle cubeLeft;
    @FXML private Rectangle cubeRight;
    @FXML private Button cubeToggleBtn;
    @FXML private Button cubeResetBtn;
    @FXML private Button cubeColorBtn;
    @FXML private Button axisToggleBtn;

    // === Références Graphiques ===
    @FXML private LineChart<String, Number> consultationChart;
    @FXML private PieChart statusChart;

    // === Références pour les cartes de statistiques ===
    @FXML private Text statValue1;
    @FXML private Text statValue2;
    @FXML private Text statValue3;
    @FXML private Text statValue4;

    // === Références pour les boutons de couleur WebView ===
    @FXML private Button colorBtnBlue;
    @FXML private Button colorBtnGreen;
    @FXML private Button colorBtnPink;
    @FXML private Button colorBtnPurple;
    @FXML private Button colorBtnOrange;
    @FXML private Button colorBtnCyan;

    private WebEngine webEngine;
    private boolean isAutoRotating = true;

    // Variables pour l'animation du cube
    private RotateTransition cubeRotationX;
    private RotateTransition cubeRotationY;
    private RotateTransition cubeRotationZ;
    private boolean isCubeRotating = true;
    private boolean isMultiAxis = true;
    private Random random = new Random();
    private String[] cubeColors = {"Violet", "Bleu", "Rose", "Vert", "Orange", "Cyan"};
    private int currentColorIndex = 0;

    // Timeline pour les mises à jour des FPS
    private Timeline fpsUpdateTimeline;
    private AtomicInteger frameCounter = new AtomicInteger(0);
    private long lastFPSCheck = System.currentTimeMillis();

    // Propriétés pour les statistiques dynamiques
    private StringProperty cubeRotationStatus = new SimpleStringProperty("Active (XYZ)");
    private StringProperty cubeColorStatus = new SimpleStringProperty("Violet");
    private StringProperty cubeModeStatus = new SimpleStringProperty("3D Multi-Axes");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("✅ HomeController initialisé");

        // Initialiser les bindings
        initializeBindings();

        // Initialiser WebView pour le modèle dentaire 3D
        webEngine = model3dWebView.getEngine();
        webEngine.setJavaScriptEnabled(true);

        // Charger la page 3D avec gestion de l'état
        URL modelUrl = getClass().getResource("/web/3d-mouth.html");
        if (modelUrl != null) {
            webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    System.out.println("✅ Page HTML chargée avec succès");
                    // Attendre que la page soit complètement chargée avant d'exécuter le script
                    Platform.runLater(() -> {
                        try {
                            // Vérifier si la fonction existe avant de l'appeler
                            Object result = webEngine.executeScript("typeof setupCube3D");
                            if (result != null && "function".equals(result.toString())) {
                                webEngine.executeScript("setupCube3D();");
                                System.out.println("✅ Fonction setupCube3D appelée avec succès");
                            } else {
                                System.out.println("⚠️ Fonction setupCube3D non trouvée dans le HTML");
                                // Créer la fonction si elle n'existe pas
                                webEngine.executeScript(
                                        "function setupCube3D() { console.log('Fonction setupCube3D appelée'); }" +
                                                "setupCube3D();"
                                );
                            }
                        } catch (Exception e) {
                            System.err.println("⚠️ Erreur lors de l'exécution du script: " + e.getMessage());
                            // Créer une fonction de secours
                            webEngine.executeScript(
                                    "console.log('Script de secours exécuté');" +
                                            "window.setupCube3D = function() { console.log('Setup 3D activé'); };"
                            );
                        }
                    });
                } else if (newState == Worker.State.FAILED) {
                    System.err.println("❌ Échec du chargement de la page HTML");
                }
            });

            webEngine.load(modelUrl.toString());
            System.out.println("🌐 Modèle 3D chargé : " + modelUrl);
        } else {
            System.out.println("⚠️ Fichier 3D non trouvé");
            webEngine.loadContent("<html><body style='background: #1e1e2e; color: white; display: flex; justify-content: center; align-items: center; height: 100%;'>" +
                    "<div style='text-align: center;'>" +
                    "<h3>Modèle 3D Dentaire</h3>" +
                    "<p>Chargement en cours...</p>" +
                    "</div></body></html>");
        }

        setupControls();
        initializeValues();
        initializeCube3D();
        initializeCharts();
        initializeFPSUpdater();
    }

    private void initializeBindings() {
        // Liaisons pour les labels du cube
        if (cubeRotationLabel != null) {
            cubeRotationLabel.textProperty().bind(cubeRotationStatus);
        }
        if (cubeColorLabel != null) {
            cubeColorLabel.textProperty().bind(cubeColorStatus);
        }
        if (cubeModeLabel != null) {
            cubeModeLabel.textProperty().bind(cubeModeStatus);
        }
    }

    private void setupControls() {
        // Configuration des sliders
        if (zoomSlider != null) {
            zoomSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                int zoomValue = newVal.intValue();
                if (zoomValueLabel != null) {
                    zoomValueLabel.setText(zoomValue + "%");
                }
                if (webEngine != null) {
                    try {
                        webEngine.executeScript("setZoomLevel(" + zoomValue + ")");
                    } catch (Exception e) {
                        System.err.println("⚠️ Erreur lors du zoom: " + e.getMessage());
                    }
                }
            });
        }

        if (opacitySlider != null) {
            opacitySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                int opacityValue = newVal.intValue();
                if (opacityValueLabel != null) {
                    opacityValueLabel.setText(opacityValue + "%");
                }
                if (triangleStatusText != null) {
                    triangleStatusText.setText("Transparence: " + opacityValue + "%");
                }
                if (webEngine != null) {
                    try {
                        webEngine.executeScript("setModelOpacity(" + (opacityValue / 100.0) + ")");
                    } catch (Exception e) {
                        System.err.println("⚠️ Erreur lors du réglage de l'opacité: " + e.getMessage());
                    }
                }
            });
        }

        // Wireframe toggle
        if (wireframeToggle != null) {
            wireframeToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (renderModeLabel != null) {
                    renderModeLabel.setText(newVal ? "Mode: Fil de Fer" : "Mode: Réel");
                }
                if (webEngine != null) {
                    try {
                        webEngine.executeScript("toggleWireframe(" + newVal + ")");
                    } catch (Exception e) {
                        System.err.println("⚠️ Erreur lors du changement de mode: " + e.getMessage());
                    }
                }
            });
        }

        // Groupe de boutons pour les vues
        ToggleGroup viewToggleGroup = new ToggleGroup();
        if (fullViewBtn != null) fullViewBtn.setToggleGroup(viewToggleGroup);
        if (upperViewBtn != null) upperViewBtn.setToggleGroup(viewToggleGroup);
        if (lowerViewBtn != null) lowerViewBtn.setToggleGroup(viewToggleGroup);
        if (explodedViewBtn != null) explodedViewBtn.setToggleGroup(viewToggleGroup);

        // Initialiser la vue par défaut
        if (fullViewBtn != null) {
            fullViewBtn.setSelected(true);
        }
    }

    private void initializeValues() {
        // Valeurs par défaut
        if (zoomSlider != null) zoomSlider.setValue(100);
        if (opacitySlider != null) opacitySlider.setValue(60);
        if (zoomValueLabel != null) zoomValueLabel.setText("100%");
        if (opacityValueLabel != null) opacityValueLabel.setText("60%");
        if (viewModeLabel != null) viewModeLabel.setText("Vue: Bouche Complète");
        if (renderModeLabel != null) renderModeLabel.setText("Mode: Réel");

        // Statistiques initiales
        updateStats(15600, 23400, 60, 128);

        // Rotation automatique
        isAutoRotating = true;
        if (rotationStatusText != null) rotationStatusText.setText("Rotation: Auto");
        if (autoRotateBtn != null) autoRotateBtn.getStyleClass().add("active");

        // Initialiser les valeurs des statistiques
        if (statValue1 != null) statValue1.setText("156");
        if (statValue2 != null) statValue2.setText("48");
        if (statValue3 != null) statValue3.setText("23");
        if (statValue4 != null) statValue4.setText("12");
    }

    /**
     * Initialise l'animation 3D du cube
     */
    private void initializeCube3D() {
        System.out.println("🎲 Initialisation de la fenêtre cube 3D...");

        // Appliquer des effets initiaux aux faces du cube
        applyCubeGlowEffect();

        // Rotation sur l'axe X
        cubeRotationX = new RotateTransition(Duration.seconds(6), cube3dContainer);
        cubeRotationX.setAxis(Rotate.X_AXIS);
        cubeRotationX.setFromAngle(0);
        cubeRotationX.setToAngle(360);
        cubeRotationX.setCycleCount(Animation.INDEFINITE);
        cubeRotationX.setInterpolator(javafx.animation.Interpolator.LINEAR);

        // Rotation sur l'axe Y
        cubeRotationY = new RotateTransition(Duration.seconds(8), cube3dContainer);
        cubeRotationY.setAxis(Rotate.Y_AXIS);
        cubeRotationY.setFromAngle(0);
        cubeRotationY.setToAngle(360);
        cubeRotationY.setCycleCount(Animation.INDEFINITE);
        cubeRotationY.setInterpolator(javafx.animation.Interpolator.LINEAR);

        // Rotation sur l'axe Z
        cubeRotationZ = new RotateTransition(Duration.seconds(10), cube3dContainer);
        cubeRotationZ.setAxis(Rotate.Z_AXIS);
        cubeRotationZ.setFromAngle(0);
        cubeRotationZ.setToAngle(360);
        cubeRotationZ.setCycleCount(Animation.INDEFINITE);
        cubeRotationZ.setInterpolator(javafx.animation.Interpolator.LINEAR);

        // Démarrer les animations
        cubeRotationX.play();
        cubeRotationY.play();
        cubeRotationZ.play();

        // Mettre à jour les labels via les propriétés
        cubeRotationStatus.set("Active (XYZ)");
        cubeColorStatus.set("Violet");
        cubeModeStatus.set("3D Multi-Axes");

        // Ajouter la classe d'animation
        if (cube3dContainer != null) {
            cube3dContainer.getStyleClass().add("cube-rotating");
        }

        System.out.println("✅ Fenêtre cube 3D initialisée et en rotation");
    }

    /**
     * Initialise les graphiques
     */
    private void initializeCharts() {
        // Graphique des consultations
        if (consultationChart != null) {
            CategoryAxis xAxis = new CategoryAxis();
            NumberAxis yAxis = new NumberAxis();
            xAxis.setLabel("Mois");
            yAxis.setLabel("Nombre de consultations");

            // Style des axes
            xAxis.setTickLabelFill(Color.web("#b4a5d8"));
            yAxis.setTickLabelFill(Color.web("#b4a5d8"));

            ObservableList<XYChart.Series<String, Number>> chartData = FXCollections.observableArrayList();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Consultations 2024");

            series.getData().add(new XYChart.Data<>("Jan", 45));
            series.getData().add(new XYChart.Data<>("Fév", 52));
            series.getData().add(new XYChart.Data<>("Mar", 48));
            series.getData().add(new XYChart.Data<>("Avr", 56));
            series.getData().add(new XYChart.Data<>("Mai", 62));
            series.getData().add(new XYChart.Data<>("Juin", 58));

            chartData.add(series);
            consultationChart.setData(chartData);
            consultationChart.setTitle("Tendance des consultations mensuelles");
            consultationChart.setLegendVisible(false);
        }

        // Pie Chart des statuts
        if (statusChart != null) {
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                    new PieChart.Data("Terminés", 65),
                    new PieChart.Data("En cours", 20),
                    new PieChart.Data("Planifiés", 10),
                    new PieChart.Data("Annulés", 5)
            );
            statusChart.setData(pieChartData);
            statusChart.setTitle("Distribution des statuts");
            statusChart.setLegendVisible(false);
        }
    }

    /**
     * Initialise la mise à jour des FPS
     */
    private void initializeFPSUpdater() {
        fpsUpdateTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            long currentTime = System.currentTimeMillis();
            long elapsed = currentTime - lastFPSCheck;

            if (elapsed > 0) {
                int frames = frameCounter.getAndSet(0);
                int fps = (int) ((frames * 1000) / elapsed);

                // Mettre à jour les labels FPS
                Platform.runLater(() -> {
                    if (fpsLabel != null) fpsLabel.setText(String.valueOf(fps));
                    if (fpsStatusText != null) fpsStatusText.setText("FPS: " + fps);
                    if (cubeFpsLabel != null) cubeFpsLabel.setText(String.valueOf(fps));
                });

                lastFPSCheck = currentTime;
            }
        }));

        fpsUpdateTimeline.setCycleCount(Animation.INDEFINITE);
        fpsUpdateTimeline.play();

        // Animation pour compter les frames
        Timeline frameCounterTimeline = new Timeline(new KeyFrame(Duration.millis(16), event -> {
            frameCounter.incrementAndGet();
        }));
        frameCounterTimeline.setCycleCount(Animation.INDEFINITE);
        frameCounterTimeline.play();
    }

    /**
     * Applique un effet de brillance aux faces du cube
     */
    private void applyCubeGlowEffect() {
        if (cubeFront == null) return;

        Glow glow = new Glow();
        glow.setLevel(0.4);

        cubeFront.setEffect(glow);
        if (cubeBack != null) cubeBack.setEffect(glow);
        if (cubeTop != null) cubeTop.setEffect(glow);
        if (cubeBottom != null) cubeBottom.setEffect(glow);
        if (cubeLeft != null) cubeLeft.setEffect(glow);
        if (cubeRight != null) cubeRight.setEffect(glow);
    }

    // ==================== MÉTHODES FXML POUR LE CUBE ====================

    /**
     * Arrête ou démarre la rotation du cube
     */
    @FXML
    private void toggleCubeRotation() {
        if (isCubeRotating) {
            stopCubeRotation();
        } else {
            startCubeRotation();
        }
    }

    private void startCubeRotation() {
        if (cubeRotationX != null && cubeRotationY != null && cubeRotationZ != null) {
            cubeRotationX.play();
            cubeRotationY.play();
            cubeRotationZ.play();
            isCubeRotating = true;

            cubeRotationStatus.set(isMultiAxis ? "Active (XYZ)" : "Active (Y)");
            if (cubeToggleBtn != null) cubeToggleBtn.setText("⏸️");
            if (cube3dContainer != null) {
                cube3dContainer.getStyleClass().add("cube-rotating");
                cube3dContainer.getStyleClass().remove("cube-paused");
            }
            applyCubeGlowEffect();

            System.out.println("▶️ Rotation du cube démarrée");
        }
    }

    private void stopCubeRotation() {
        if (cubeRotationX != null && cubeRotationY != null && cubeRotationZ != null) {
            cubeRotationX.pause();
            cubeRotationY.pause();
            cubeRotationZ.pause();
            isCubeRotating = false;

            cubeRotationStatus.set("Arrêtée");
            if (cubeToggleBtn != null) cubeToggleBtn.setText("▶️");
            if (cube3dContainer != null) {
                cube3dContainer.getStyleClass().remove("cube-rotating");
                cube3dContainer.getStyleClass().add("cube-paused");
            }

            // Effet d'assombrissement
            ColorAdjust darken = new ColorAdjust();
            darken.setBrightness(-0.3);
            darken.setContrast(0.1);

            if (cubeFront != null) cubeFront.setEffect(darken);
            if (cubeBack != null) cubeBack.setEffect(darken);
            if (cubeTop != null) cubeTop.setEffect(darken);
            if (cubeBottom != null) cubeBottom.setEffect(darken);
            if (cubeLeft != null) cubeLeft.setEffect(darken);
            if (cubeRight != null) cubeRight.setEffect(darken);

            System.out.println("⏸️ Rotation du cube arrêtée");
        }
    }

    /**
     * Change la couleur du cube
     */
    @FXML
    private void changeCubeColor() {
        currentColorIndex = (currentColorIndex + 1) % cubeColors.length;
        String colorName = cubeColors[currentColorIndex];

        cubeColorStatus.set(colorName);

        // Changer les couleurs selon la sélection
        String[] colors = new String[3];
        switch (currentColorIndex) {
            case 0: // Violet (défaut)
                colors = new String[]{"#8A2BE2", "#6A11CB", "#4A148C"};
                break;
            case 1: // Bleu
                colors = new String[]{"#2196F3", "#1976D2", "#0D47A1"};
                break;
            case 2: // Rose
                colors = new String[]{"#FF4081", "#F50057", "#C51162"};
                break;
            case 3: // Vert
                colors = new String[]{"#00C853", "#2E7D32", "#1B5E20"};
                break;
            case 4: // Orange
                colors = new String[]{"#FF9800", "#F57C00", "#E65100"};
                break;
            case 5: // Cyan
                colors = new String[]{"#00BCD4", "#0097A7", "#006064"};
                break;
        }

        setCubeColor(colors[0], colors[1], colors[2]);
        System.out.println("🎨 Couleur du cube changée en: " + colorName);
    }

    private void setCubeColor(String primary, String secondary, String dark) {
        if (cubeFront == null) return;

        String frontStyle = String.format(
                "-fx-fill: linear-gradient(from 0%% 0%% to 100%% 100%%, %s, %s); -fx-stroke: %s;",
                primary, secondary, dark
        );

        String backStyle = String.format(
                "-fx-fill: linear-gradient(from 0%% 0%% to 100%% 100%%, %s, %s); -fx-stroke: %s;",
                secondary, dark, primary
        );

        cubeFront.setStyle(frontStyle);
        if (cubeBack != null) cubeBack.setStyle(backStyle);
        if (cubeTop != null) cubeTop.setStyle(frontStyle);
        if (cubeBottom != null) cubeBottom.setStyle(backStyle);
        if (cubeLeft != null) cubeLeft.setStyle(frontStyle);
        if (cubeRight != null) cubeRight.setStyle(backStyle);
    }

    /**
     * Réinitialise le cube
     */
    @FXML
    private void resetCube() {
        // Arrêter et redémarrer la rotation
        if (isCubeRotating) {
            stopCubeRotation();
            startCubeRotation();
        }

        // Remettre la couleur par défaut
        currentColorIndex = 0;
        cubeColorStatus.set("Violet");
        setCubeColor("#8A2BE2", "#6A11CB", "#4A148C");

        // Réinitialiser la rotation
        if (cube3dContainer != null) {
            cube3dContainer.setRotate(0);
        }

        // Remettre en mode multi-axes
        isMultiAxis = true;
        cubeModeStatus.set("3D Multi-Axes");

        System.out.println("🔄 Cube réinitialisé");
        showAlert("Cube 3D", "Cube réinitialisé avec succès", AlertType.INFORMATION);
    }

    /**
     * Change l'axe de rotation
     */
    @FXML
    private void toggleRotationAxis() {
        isMultiAxis = !isMultiAxis;

        if (cubeRotationX != null && cubeRotationY != null && cubeRotationZ != null) {
            if (isMultiAxis) {
                // Mode multi-axes
                cubeRotationX.setAxis(Rotate.X_AXIS);
                cubeRotationY.setAxis(Rotate.Y_AXIS);
                cubeRotationZ.setAxis(Rotate.Z_AXIS);
                cubeModeStatus.set("3D Multi-Axes");
                cubeRotationStatus.set("Active (XYZ)");
            } else {
                // Mode axe unique (Y seulement)
                cubeRotationX.setAxis(Rotate.Y_AXIS);
                cubeRotationY.setAxis(Rotate.Y_AXIS);
                cubeRotationZ.setAxis(Rotate.Y_AXIS);
                cubeModeStatus.set("Rotation Y");
                cubeRotationStatus.set("Active (Y)");
            }

            System.out.println("🌐 Mode de rotation changé: " + (isMultiAxis ? "Multi-Axes" : "Axe Y uniquement"));
        }
    }

    // ==================== MÉTHODES FXML POUR LE MODÈLE 3D ====================

    @FXML
    private void toggleAutoRotation() {
        isAutoRotating = !isAutoRotating;
        if (rotationStatusText != null) {
            rotationStatusText.setText("Rotation: " + (isAutoRotating ? "Auto" : "Arrêtée"));
        }

        if (webEngine != null) {
            try {
                webEngine.executeScript("toggleAutoRotation(" + isAutoRotating + ")");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors du toggle rotation: " + e.getMessage());
            }
        }

        if (isAutoRotating) {
            if (autoRotateBtn != null) autoRotateBtn.getStyleClass().add("active");
            if (stopRotationBtn != null) stopRotationBtn.getStyleClass().remove("active");
        } else {
            if (autoRotateBtn != null) autoRotateBtn.getStyleClass().remove("active");
            if (stopRotationBtn != null) stopRotationBtn.getStyleClass().add("active");
        }
    }

    @FXML
    private void stopRotation() {
        isAutoRotating = false;
        if (rotationStatusText != null) {
            rotationStatusText.setText("Rotation: Arrêtée");
        }

        if (webEngine != null) {
            try {
                webEngine.executeScript("toggleAutoRotation(false)");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors de l'arrêt de la rotation: " + e.getMessage());
            }
        }

        if (autoRotateBtn != null) autoRotateBtn.getStyleClass().remove("active");
        if (stopRotationBtn != null) stopRotationBtn.getStyleClass().add("active");
    }

    @FXML
    private void resetView() {
        if (webEngine != null) {
            try {
                webEngine.executeScript("resetView()");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors de la réinitialisation: " + e.getMessage());
            }
        }
        showAlert("Réinitialisation", "Vue réinitialisée avec succès", AlertType.INFORMATION);
    }

    @FXML
    private void zoomIn() {
        if (zoomSlider != null) {
            double current = zoomSlider.getValue();
            double newValue = Math.min(zoomSlider.getMax(), current + 10);
            zoomSlider.setValue(newValue);
        }
    }

    @FXML
    private void zoomOut() {
        if (zoomSlider != null) {
            double current = zoomSlider.getValue();
            double newValue = Math.max(zoomSlider.getMin(), current - 10);
            zoomSlider.setValue(newValue);
        }
    }

    @FXML
    private void setFullView() {
        if (viewModeLabel != null) viewModeLabel.setText("Vue: Bouche Complète");
        if (webEngine != null) {
            try {
                webEngine.executeScript("setViewMode('full')");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors du changement de vue: " + e.getMessage());
            }
        }
        if (fullViewBtn != null) fullViewBtn.setSelected(true);
    }

    @FXML
    private void setUpperView() {
        if (viewModeLabel != null) viewModeLabel.setText("Vue: Arcade Supérieure");
        if (webEngine != null) {
            try {
                webEngine.executeScript("setViewMode('upper')");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors du changement de vue: " + e.getMessage());
            }
        }
        if (upperViewBtn != null) upperViewBtn.setSelected(true);
    }

    @FXML
    private void setLowerView() {
        if (viewModeLabel != null) viewModeLabel.setText("Vue: Arcade Inférieure");
        if (webEngine != null) {
            try {
                webEngine.executeScript("setViewMode('lower')");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors du changement de vue: " + e.getMessage());
            }
        }
        if (lowerViewBtn != null) lowerViewBtn.setSelected(true);
    }

    @FXML
    private void setExplodedView() {
        if (viewModeLabel != null) viewModeLabel.setText("Vue: Explosée");
        if (webEngine != null) {
            try {
                webEngine.executeScript("setViewMode('exploded')");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors du changement de vue: " + e.getMessage());
            }
        }
        if (explodedViewBtn != null) explodedViewBtn.setSelected(true);
    }

    @FXML
    private void toggleWireframe() {
        // Géré par le listener
    }

    // Méthodes pour les couleurs
    @FXML
    private void setColorBlue() {
        executeColorScript("#2196F3");
    }

    @FXML
    private void setColorGreen() {
        executeColorScript("#00C853");
    }

    @FXML
    private void setColorPink() {
        executeColorScript("#FF4081");
    }

    @FXML
    private void setColorPurple() {
        executeColorScript("#8A2BE2");
    }

    @FXML
    private void setColorOrange() {
        executeColorScript("#FF9800");
    }

    @FXML
    private void setColorCyan() {
        executeColorScript("#00BCD4");
    }

    private void executeColorScript(String color) {
        if (webEngine != null) {
            try {
                webEngine.executeScript("setModelColor('" + color + "')");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors du changement de couleur: " + e.getMessage());
            }
        }
    }

    @FXML
    private void takeScreenshot() {
        showAlert("Capture", "Fonctionnalité de capture à implémenter", AlertType.INFORMATION);
    }

    @FXML
    private void toggleFullscreen() {
        if (model3dPane != null && model3dPane.getScene() != null) {
            Stage stage = (Stage) model3dPane.getScene().getWindow();
            stage.setFullScreen(!stage.isFullScreen());
        }
    }

    @FXML
    private void resetAll() {
        // Réinitialiser les contrôles
        if (zoomSlider != null) zoomSlider.setValue(100);
        if (opacitySlider != null) opacitySlider.setValue(60);
        if (wireframeToggle != null) wireframeToggle.setSelected(false);
        if (fullViewBtn != null) fullViewBtn.setSelected(true);
        isAutoRotating = true;

        // Mettre à jour les labels
        if (zoomValueLabel != null) zoomValueLabel.setText("100%");
        if (opacityValueLabel != null) opacityValueLabel.setText("60%");
        if (viewModeLabel != null) viewModeLabel.setText("Vue: Bouche Complète");
        if (renderModeLabel != null) renderModeLabel.setText("Mode: Réel");
        if (rotationStatusText != null) rotationStatusText.setText("Rotation: Auto");

        // Mettre à jour les boutons
        if (autoRotateBtn != null) autoRotateBtn.getStyleClass().add("active");
        if (stopRotationBtn != null) stopRotationBtn.getStyleClass().remove("active");

        // Réinitialiser la vue 3D
        if (webEngine != null) {
            try {
                webEngine.executeScript("resetAll()");
            } catch (Exception e) {
                System.err.println("⚠️ Erreur lors de la réinitialisation totale: " + e.getMessage());
            }
        }

        // Réinitialiser le cube
        resetCube();

        showAlert("Réinitialisation", "Tous les paramètres ont été réinitialisés", AlertType.INFORMATION);
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    private void updateStats(int triangles, int vertices, int fps, int memoryMB) {
        Platform.runLater(() -> {
            if (triangleCountLabel != null) triangleCountLabel.setText(String.format("%,d", triangles));
            if (vertexCountLabel != null) vertexCountLabel.setText(String.format("%,d", vertices));
            if (fpsLabel != null) fpsLabel.setText(fps + "");
            if (memoryLabel != null) memoryLabel.setText(memoryMB + " MB");
            if (triangleStatusText != null) triangleStatusText.setText("Triangles: " + String.format("%,d", triangles));
            if (fpsStatusText != null) fpsStatusText.setText("FPS: " + fps);
        });
    }

    private void showAlert(String title, String message, AlertType type) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    /**
     * Méthode appelée lors de la fermeture pour nettoyer les ressources
     */
    public void cleanup() {
        if (cubeRotationX != null) cubeRotationX.stop();
        if (cubeRotationY != null) cubeRotationY.stop();
        if (cubeRotationZ != null) cubeRotationZ.stop();
        if (fpsUpdateTimeline != null) fpsUpdateTimeline.stop();
        System.out.println("🧹 Ressources du cube 3D nettoyées");
    }
}