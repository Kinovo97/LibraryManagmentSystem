package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class LandingView {

    private final MainApp app;

    public LandingView(MainApp app) {
        this.app = app;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("landing-root");

        root.setTop(buildTopBar());
        root.setCenter(buildCenter());

        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(
                getClass().getResource("/ui/style.css").toExternalForm()
        );
        return scene;
    }

    // ── Top bar with sign out ────────────────────────────────
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_RIGHT);
        bar.setPadding(new Insets(16, 22, 0, 22));

        Button signOut = new Button("← Sign Out");
        signOut.getStyleClass().addAll("btn", "btn-ghost");
        signOut.setStyle("-fx-font-size: 12px;");
        signOut.setOnAction(e -> app.goLogin());

        bar.getChildren().add(signOut);
        return bar;
    }

    // ── Center ───────────────────────────────────────────────
    private VBox buildCenter() {
        VBox center = new VBox(0);
        center.setAlignment(Pos.CENTER);

        VBox logoBlock = buildLogoBlock();
        VBox.setMargin(logoBlock, new Insets(0, 0, 44, 0));

        HBox cards = buildRoleCards();

        center.getChildren().addAll(logoBlock, cards);
        return center;
    }

    private VBox buildLogoBlock() {
        VBox block = new VBox(10);
        block.setAlignment(Pos.CENTER);

        Label icon = new Label("📚");
        icon.setStyle(
            "-fx-font-size: 30px; -fx-padding: 14px;" +
            "-fx-background-color: linear-gradient(to bottom right, #d4a843, #9d6f20);" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian, rgba(212,168,67,0.45), 14, 0.3, 0, 4);"
        );

        Label name = new Label("Library Management System");
        name.setStyle("-fx-font-size: 32px; -fx-font-weight: 900; -fx-text-fill: #f0c96a;");

        boolean isAdmin = app.state().isAdmin();
        String roleColor = isAdmin ? "#8b7fe8" : "#4aaee8";
        Label greeting = new Label(
            "Welcome, " + app.state().getName() + "   ·   " + (isAdmin ? "Admin" : "User")
        );
        greeting.setStyle("-fx-font-size: 13px; -fx-text-fill: " + roleColor + "; -fx-font-weight: 600;");

        block.getChildren().addAll(icon, name, greeting);
        return block;
    }

    private HBox buildRoleCards() {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER);

        boolean isAdmin = app.state().isAdmin();

        VBox searchCard = buildCard(
            "🔍", "Search Books",
            "Browse and search the full\ncatalog using LCS algorithm",
            "All Users", "#4aaee8",
            "rgba(74,174,232,0.12)", "rgba(74,174,232,0.25)",
            false, () -> app.goSearch()
        );

        VBox adminCard = buildCard(
            "🛠", "Manage Books",
            isAdmin ? "Add, delete and manage\nthe library collection"
                    : "Admin permission required\nto access this section",
            isAdmin ? "Admin Only" : "Locked",
            isAdmin ? "#8b7fe8" : "#454d6a",
            isAdmin ? "rgba(139,127,232,0.12)" : "rgba(50,55,80,0.5)",
            isAdmin ? "rgba(139,127,232,0.25)" : "#272f45",
            !isAdmin, () -> app.goAdmin()
        );

        row.getChildren().addAll(searchCard, adminCard);
        return row;
    }

    private VBox buildCard(String emoji, String title, String subtitle,
                           String badge, String accentColor,
                           String badgeBg, String badgeBorder,
                           boolean disabled, Runnable action) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(230);

        String baseStyle =
            "-fx-background-color: #1c2235;" +
            "-fx-background-radius: 22; -fx-border-radius: 22;" +
            "-fx-border-color: #272f45; -fx-border-width: 1;" +
            "-fx-padding: 36 32 36 32;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 18, 0.2, 0, 6);" +
            (disabled ? "-fx-opacity: 0.45;" : "-fx-cursor: hand;");

        card.setStyle(baseStyle);

        Label iconLbl = new Label(emoji);
        iconLbl.setStyle("-fx-font-size: 2.6em;");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: 800; -fx-text-fill: " + accentColor + ";");

        Label subLbl = new Label(subtitle);
        subLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7898; -fx-text-alignment: center;");
        subLbl.setWrapText(true);
        subLbl.setMaxWidth(170);

        Label badgeLbl = new Label(badge);
        badgeLbl.setStyle(
            "-fx-font-size: 10px; -fx-font-weight: 700; -fx-text-fill: " + accentColor + ";" +
            "-fx-background-color: " + badgeBg + "; -fx-border-color: " + badgeBorder + ";" +
            "-fx-border-width: 1; -fx-border-radius: 20; -fx-background-radius: 20;" +
            "-fx-padding: 3 10 3 10;"
        );

        card.getChildren().addAll(iconLbl, titleLbl, subLbl, badgeLbl);

        if (disabled) {
            Label lockLbl = new Label("🔒");
            lockLbl.setStyle("-fx-font-size: 1em; -fx-opacity: 0.6;");
            card.getChildren().add(lockLbl);
        } else {
            String hoverStyle =
                "-fx-background-color: #1c2235;" +
                "-fx-background-radius: 22; -fx-border-radius: 22;" +
                "-fx-border-color: " + accentColor + "; -fx-border-width: 1.5;" +
                "-fx-padding: 36 32 36 32; -fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, " + accentColor + ", 28, 0.25, 0, 8);";

            card.setOnMouseEntered(e -> card.setStyle(hoverStyle));
            card.setOnMouseExited(e  -> card.setStyle(baseStyle));
            card.setOnMouseClicked(e -> action.run());
        }

        return card;
    }
}
