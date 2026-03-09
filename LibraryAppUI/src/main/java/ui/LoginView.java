package ui;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class LoginView {

    private static final String ADMIN_PASSWORD = "admin123";

    private final MainApp app;

    public LoginView(MainApp app) {
        this.app = app;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1c2545 0%, #0f1117 60%);");
        root.setCenter(buildCard());

        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(
                getClass().getResource("/ui/style.css").toExternalForm()
        );
        return scene;
    }

    private VBox buildCard() {
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(420);
        card.setStyle(
            "-fx-background-color: #1c2235;" +
            "-fx-background-radius: 24; -fx-border-radius: 24;" +
            "-fx-border-color: #272f45; -fx-border-width: 1;" +
            "-fx-padding: 48 44 48 44;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 40, 0.3, 0, 12);"
        );

        Label icon = new Label("📚");
        icon.setStyle(
            "-fx-font-size: 34px; -fx-padding: 14px;" +
            "-fx-background-color: linear-gradient(to bottom right, #d4a843, #9d6f20);" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(212,168,67,0.45), 14, 0.3, 0, 4);"
        );

        Label title = new Label("Welcome");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: 900; -fx-text-fill: #f0c96a;");

        Label sub = new Label("Please enter your details to continue");
        sub.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7898;");

        Separator sep = new Separator();
        sep.setStyle("-fx-padding: 4 0 4 0;");

        // Role selection
        Label roleLabel = new Label("SELECT ROLE");
        roleLabel.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: 700;" +
            "-fx-text-fill: #6b7898; -fx-letter-spacing: 0.1em;"
        );

        HBox roleRow = new HBox(12);
        roleRow.setAlignment(Pos.CENTER);
        ToggleGroup roleGroup = new ToggleGroup();

        ToggleButton btnAdmin = buildRoleToggle("🛠  Admin", "ADMIN", roleGroup,
                "#8b7fe8", "rgba(139,127,232,0.15)", "rgba(139,127,232,0.4)");
        ToggleButton btnUser  = buildRoleToggle("👤  User",  "USER",  roleGroup,
                "#4aaee8", "rgba(74,174,232,0.15)",  "rgba(74,174,232,0.4)");

        if ("ADMIN".equals(app.state().getRole())) {
            btnAdmin.setSelected(true);
        } else {
            btnUser.setSelected(true);
        }

        roleRow.getChildren().addAll(btnAdmin, btnUser);

        // Name field
        Label nameLabel = new Label("YOUR NAME");
        nameLabel.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: 700;" +
            "-fx-text-fill: #6b7898; -fx-letter-spacing: 0.1em;"
        );

        TextField nameField = new TextField();
        nameField.textProperty().bindBidirectional(app.state().nameProperty());
        nameField.setPromptText("Enter your name…");
        nameField.setMaxWidth(Double.MAX_VALUE);
        nameField.setStyle("-fx-font-size: 14px; -fx-padding: 12 14 12 14;");

        // Password field - only shown for Admin
        Label passLabel = new Label("ADMIN PASSWORD");
        passLabel.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: 700;" +
            "-fx-text-fill: #6b7898; -fx-letter-spacing: 0.1em;"
        );

        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter admin password…");
        passField.setMaxWidth(Double.MAX_VALUE);
        passField.setStyle("-fx-font-size: 14px; -fx-padding: 12 14 12 14;");

        // Show password field only when Admin is selected
        boolean isAdmin = "ADMIN".equals(app.state().getRole());
        passLabel.setVisible(isAdmin);
        passLabel.setManaged(isAdmin);
        passField.setVisible(isAdmin);
        passField.setManaged(isAdmin);

        roleGroup.selectedToggleProperty().addListener((obs, old, nw) -> {
            if (nw == null) { old.setSelected(true); return; }
            String role = (String) nw.getUserData();
            app.state().setRole(role);
            boolean admin = "ADMIN".equals(role);
            passLabel.setVisible(admin);
            passLabel.setManaged(admin);
            passField.setVisible(admin);
            passField.setManaged(admin);
            if (!admin) passField.clear();
        });

        // Continue button
        Button btnContinue = new Button("Continue  →");
        btnContinue.setMaxWidth(Double.MAX_VALUE);
        btnContinue.getStyleClass().addAll("btn", "btn-gold");
        btnContinue.setStyle("-fx-font-size: 15px; -fx-padding: 13 0 13 0; -fx-font-weight: 700;");
        btnContinue.setOnAction(e -> proceed(passField));
        nameField.setOnAction(e -> proceed(passField));

        card.getChildren().addAll(
            icon, title, sub, sep,
            roleLabel, roleRow,
            nameLabel, nameField,
            passLabel, passField,
            btnContinue
        );

        VBox wrapper = new VBox(card);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(40));
        VBox.setVgrow(card, Priority.NEVER);

        return wrapper;
    }

    private ToggleButton buildRoleToggle(String text, String role, ToggleGroup group,
                                         String color, String bg, String borderSelected) {
        ToggleButton btn = new ToggleButton(text);
        btn.setToggleGroup(group);
        btn.setUserData(role);
        btn.setPrefWidth(160);

        String baseStyle =
            "-fx-background-color: " + bg + ";" +
            "-fx-border-color: #272f45; -fx-border-width: 1.5;" +
            "-fx-border-radius: 12; -fx-background-radius: 12;" +
            "-fx-text-fill: " + color + "; -fx-font-size: 13px; -fx-font-weight: 700;" +
            "-fx-padding: 12 0 12 0; -fx-cursor: hand;";

        String selectedStyle =
            "-fx-background-color: " + bg + ";" +
            "-fx-border-color: " + color + "; -fx-border-width: 2;" +
            "-fx-border-radius: 12; -fx-background-radius: 12;" +
            "-fx-text-fill: " + color + "; -fx-font-size: 13px; -fx-font-weight: 700;" +
            "-fx-padding: 12 0 12 0;" +
            "-fx-effect: dropshadow(gaussian, " + color + ", 10, 0.2, 0, 0);";

        btn.setStyle(baseStyle);
        btn.selectedProperty().addListener((obs, wasSelected, isSelected) ->
            btn.setStyle(isSelected ? selectedStyle : baseStyle)
        );

        return btn;
    }

    private void proceed(PasswordField passField) {
        String name = app.state().getName();
        if (name == null || name.isBlank()) {
            showAlert("Please enter your name to continue.");
            return;
        }

        // If admin selected, check password
        if ("ADMIN".equals(app.state().getRole())) {
            String password = passField.getText();
            if (password == null || password.isBlank()) {
                showAlert("Please enter the admin password.");
                return;
            }
            if (!ADMIN_PASSWORD.equals(password)) {
                showAlert("Wrong admin password. Please try again.");
                passField.clear();
                return;
            }
        }

        app.goLanding();
    }

    private void showAlert(String message) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Login");
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}
