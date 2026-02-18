package controllers.back.shell;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import models.users.User;
import services.users.UserService;

import java.io.IOException;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BackDashboardController {

    private static final String DASHBOARD_VIEW_PATH = "/fxml/back/dashboard/DashboardAdmin.fxml";
    private static final String USERS_VIEW_PATH = "/fxml/back/users/UserDashboard.fxml";
    private static final String SORTIES_VIEW_PATH = "/fxml/back/sorties/SortiesAdmin.fxml";
    private static final String LIEUX_VIEW_PATH = "/fxml/back/lieux/LieuxAdmin.fxml";
    private static final String OFFRES_VIEW_PATH = "/fxml/back/offres/OffresAdmin.fxml";
    private static final String EVENTS_VIEW_PATH = "/fxml/back/evenements/EvenementsAdmin.fxml";
    private static final String LOGIN_VIEW_PATH = "/fxml/common/auth/Login.fxml";

    @FXML private StackPane dynamicContent;

    @FXML private Label pageTitle;
    @FXML private Label pageSubtitle;

    @FXML private Label userName;
    @FXML private Label userRole;

    @FXML private Button btnDashboard;
    @FXML private Button btnUtilisateurs;
    @FXML private Button btnSorties;
    @FXML private Button btnLieux;
    @FXML private Button btnOffres;
    @FXML private Button btnEvents;
    @FXML private Button btnGoFront;

    private Stage primaryStage;
    private User currentUser;

    private final Map<String, Node> viewCache = new HashMap<>();
    private final Map<String, Object> controllerCache = new HashMap<>();

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        refreshHeaderUser();
        disableButtonsBasedOnRole();
    }

    @FXML
    private void initialize() {
        refreshHeaderUser();
        showDashboard();
    }

    @FXML
    public void showDashboard() {
        setActive(btnDashboard);
        setHeader("Dashboard", "Vue d’ensemble");
<<<<<<< HEAD
        loadDashboardStats();
=======
        loadAndSetCachedView("dashboard", DASHBOARD_VIEW_PATH);
>>>>>>> d794e22 (Integrate local work into founoun based on user branch)
    }

    @FXML
    public void showUsers() {
        if (!checkAuthorization("admin")) {
            showError("Accès refusé", "Espace réservé aux admins", "");
            return;
        }
        setActive(btnUtilisateurs);
        setHeader("Gestion des Utilisateurs", "Recherche, ajout, modification et suppression");
        loadAndSetCachedView("users", USERS_VIEW_PATH);
    }

    @FXML
    public void showSorties() {
        setActive(btnSorties);
        setHeader("Gestion des Sorties", "Catalogue, annonces, participations");
        loadAndSetCachedView("sorties", SORTIES_VIEW_PATH);
    }

    @FXML
<<<<<<< HEAD
    public void showSorties() {        if (!checkAuthorization("admin")) {
            showError("Accès refusé", "Espace réservé aux admins", "");
            return;
        }        setActive(btnSorties);
        setHeader("Gestion des Sorties", "Module à brancher");
        setContent(buildSimpleCard("Gestion des Sorties", "Branche ici l’écran CRUD des sorties عندما يكون جاهz."));
=======
    public void showLieux() {
        setActive(btnLieux);
        setHeader("Gestion des Lieux", "Catalogue, recherche, ajout, modification et suppression");
        loadAndSetCachedView("lieux", LIEUX_VIEW_PATH);
>>>>>>> d794e22 (Integrate local work into founoun based on user branch)
    }

    @FXML
    public void showOffres() {
        setActive(btnOffres);
        setHeader("Gestion des Offres", "Promos, partenariats, coupons");
        loadAndSetCachedView("offres", OFFRES_VIEW_PATH);
    }

    @FXML
    public void showEvents() {
        setActive(btnEvents);
        setHeader("Gestion des Événements", "Agenda, inscriptions, gestion");
        loadAndSetCachedView("events", EVENTS_VIEW_PATH);
    }

    @FXML
    public void goToFront() {
        try {
            Stage stage = resolveStage();
            currentUser = null;
            viewCache.clear();
            controllerCache.clear();

            FXMLLoader loader = new FXMLLoader(getClass().getResource(LOGIN_VIEW_PATH));
            Parent root = loader.load();

            Object controller = loader.getController();
            invokeIfExists(controller, "setPrimaryStage", Stage.class, stage);

            Scene scene = new Scene(root, 900, 700);
            stage.setTitle("Fin Tokhroj - Login");
            stage.setScene(scene);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.show();

        } catch (Exception e) {
            showError("Erreur", "Impossible de revenir au Login", e.getMessage());
        }
    }

    // ===== Authorization & Role Management =====

    private boolean checkAuthorization(String requiredRole) {
        if (currentUser == null) return false;
        String userRole = safe(currentUser.getRole()).trim().toLowerCase();
        return userRole.equalsIgnoreCase(requiredRole);
    }

    private void disableButtonsBasedOnRole() {
        if (currentUser == null) return;

        String userRole = safe(currentUser.getRole()).trim().toLowerCase();

        // ADMIN : tous les boutons actifs
        if (userRole.equalsIgnoreCase("admin")) {
            if (btnDashboard != null) btnDashboard.setDisable(false);
            if (btnUtilisateurs != null) btnUtilisateurs.setDisable(false);
            if (btnSorties != null) btnSorties.setDisable(false);
            if (btnLieux != null) btnLieux.setDisable(false);
            if (btnOffres != null) btnOffres.setDisable(false);
            if (btnEvents != null) btnEvents.setDisable(false);
            if (btnGoFront != null) btnGoFront.setDisable(false);
        }
        // PARTENAIRE : seulement Offres, Lieux, Events
        else if (userRole.equalsIgnoreCase("partenaire")) {
            if (btnDashboard != null) btnDashboard.setDisable(false);  // Garder actif pour voir home
            if (btnUtilisateurs != null) btnUtilisateurs.setDisable(true);
            if (btnSorties != null) btnSorties.setDisable(true);
            if (btnLieux != null) btnLieux.setDisable(false);
            if (btnOffres != null) btnOffres.setDisable(false);
            if (btnEvents != null) btnEvents.setDisable(false);
            if (btnGoFront != null) btnGoFront.setDisable(false);  // Partenaire peut logout
        }
        // Autres rôles : désactiver tout
        else {
            if (btnUtilisateurs != null) btnUtilisateurs.setDisable(true);
            if (btnSorties != null) btnSorties.setDisable(true);
            if (btnLieux != null) btnLieux.setDisable(true);
            if (btnOffres != null) btnOffres.setDisable(true);
            if (btnEvents != null) btnEvents.setDisable(true);
            if (btnGoFront != null) btnGoFront.setDisable(true);
        }
    }

    private void loadDashboardStats() {
        new Thread(() -> {
            try {
                UserService userService = new UserService();
                List<User> users = userService.obtenirTous();

                long totalUsers = users.size();
                long nbAdmins = users.stream().filter(u -> "admin".equalsIgnoreCase(u.getRole())).count();
                long nbPartenaires = users.stream().filter(u -> "partenaire".equalsIgnoreCase(u.getRole())).count();
                long nbAbonnes = users.stream().filter(u -> "abonne".equalsIgnoreCase(u.getRole())).count();

                Platform.runLater(() -> {
                    VBox statsContainer = buildDashboardWithStats(totalUsers, nbAdmins, nbPartenaires, nbAbonnes);
                    setContent(statsContainer);
                });
            } catch (SQLException e) {
                Platform.runLater(() -> showError("Erreur", "Impossible de charger les statistiques", e.getMessage()));
            }
        }).start();
    }

    private VBox buildDashboardWithStats(long totalUsers, long nbAdmins, long nbPartenaires, long nbAbonnes) {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(30, 40, 30, 40));
        mainContainer.setStyle("-fx-background-color: transparent;");

        // Titre
        Label titleLabel = new Label("Statistiques des Utilisateurs");
        titleLabel.setStyle("-fx-font-size: 26; -fx-font-weight: bold; -fx-text-fill: #163a5c;");

        // Graphique en barres
        BarChart<String, Number> barChart = createBarChart(nbAdmins, nbPartenaires, nbAbonnes);
        barChart.setPrefHeight(450);
        barChart.setMaxWidth(Double.MAX_VALUE);

        mainContainer.getChildren().addAll(titleLabel, barChart);
        VBox.setVgrow(barChart, javafx.scene.layout.Priority.ALWAYS);
        return mainContainer;
    }

    private BarChart<String, Number> createBarChart(long nbAdmins, long nbPartenaires, long nbAbonnes) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Catégories d'utilisateurs");
        xAxis.setStyle("-fx-text-fill: #2c3e50; -fx-font-size: 12; -fx-font-weight: bold;");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Nombre");
        yAxis.setStyle("-fx-text-fill: #2c3e50; -fx-font-size: 12; -fx-font-weight: bold;");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("");
        barChart.setLegendVisible(false);
        barChart.setAnimated(true);
        barChart.setBarGap(20);
        barChart.setCategoryGap(40);
        barChart.setStyle(
                "-fx-background-color: rgba(255,255,255,0.85);" +
                "-fx-background-radius: 16;" +
                "-fx-padding: 25;" +
                "-fx-border-radius: 16;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 12, 0, 0, 4);"
        );

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Utilisateurs");
        
        XYChart.Data<String, Number> adminData = new XYChart.Data<>("Admins", nbAdmins);
        XYChart.Data<String, Number> partenaireData = new XYChart.Data<>("Partenaires", nbPartenaires);
        XYChart.Data<String, Number> abonneData = new XYChart.Data<>("Abonnés", nbAbonnes);

        series.getData().addAll(adminData, partenaireData, abonneData);
        barChart.getData().add(series);

        // Appliquer les couleurs après l'ajout
        adminData.getNode().setStyle("-fx-bar-fill: #d4af37;");
        partenaireData.getNode().setStyle("-fx-bar-fill: #27ae60;");
        abonneData.getNode().setStyle("-fx-bar-fill: #3498db;");

        return barChart;
    }

    // ===== Helpers =====

    private Stage resolveStage() {
        if (primaryStage != null) return primaryStage;
        if (dynamicContent != null && dynamicContent.getScene() != null) {
            return (Stage) dynamicContent.getScene().getWindow();
        }
        return new Stage();
    }

    private void setHeader(String title, String subtitle) {
        if (pageTitle != null) pageTitle.setText(title);
        if (pageSubtitle != null) pageSubtitle.setText(subtitle);
    }

    private void setActive(Button activeBtn) {
        Button[] all = {btnDashboard, btnUtilisateurs, btnSorties, btnLieux, btnOffres, btnEvents, btnGoFront};
        for (Button b : all) {
            if (b == null) continue;
            b.getStyleClass().remove("active");
        }
        if (activeBtn != null && !activeBtn.getStyleClass().contains("active")) {
            activeBtn.getStyleClass().add("active");
        }
    }

    private void setContent(Node node) {
        if (dynamicContent == null) return;
        dynamicContent.getChildren().setAll(node);
    }

    private void refreshHeaderUser() {
        if (userName == null || userRole == null) return;

        String displayName = "Utilisateur";
        String role = "ROLE";

        if (currentUser != null) {
            String full = (safe(currentUser.getPrenom()) + " " + safe(currentUser.getNom())).trim();
            if (!full.isEmpty()) displayName = full;

            String r = safe(currentUser.getRole()).trim();
            if (!r.isEmpty()) role = r.toUpperCase();
        }

        userName.setText(displayName);
        userRole.setText(role);
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private void loadAndSetCachedView(String cacheKey, String fxmlPath) {
        Node cached = viewCache.get(cacheKey);
        if (cached != null) {
            Object controller = controllerCache.get(cacheKey);
            invokeIfExists(controller, "setPrimaryStage", Stage.class, resolveStage());
            invokeIfExists(controller, "setCurrentUser", User.class, currentUser);
            setContent(cached);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            if (loader.getLocation() == null) throw new RuntimeException("FXML introuvable: " + fxmlPath);

            Node view = loader.load();
            Object controller = loader.getController();

            invokeIfExists(controller, "setPrimaryStage", Stage.class, resolveStage());
            invokeIfExists(controller, "setCurrentUser", User.class, currentUser);

            viewCache.put(cacheKey, view);
            controllerCache.put(cacheKey, controller);
            setContent(view);

        } catch (IOException e) {
            showError("Erreur de chargement", "Impossible de charger la vue", e.getMessage());
        }
    }

    private void invokeIfExists(Object target, String methodName, Class<?> paramType, Object value) {
        if (target == null || value == null) return;
        try {
            Method m = target.getClass().getMethod(methodName, paramType);
            m.invoke(target, value);
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            showError("Erreur", "Injection controller", "Problème lors de " + methodName + "(): " + e.getMessage());
        }
    }

    private void showError(String title, String header, String details) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(details);
        alert.showAndWait();
    }
}