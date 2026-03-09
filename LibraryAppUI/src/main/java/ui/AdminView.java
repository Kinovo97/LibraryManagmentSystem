package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.BookDTO;

public class AdminView {

    private final MainApp app;

    private final TableView<BookDTO> table       = new TableView<>();
    private final TextField idField     = new TextField();
    private final TextField titleField  = new TextField();
    private final TextField authorField = new TextField();
    private final TextField yearField   = new TextField();
    private final Label     statusLabel = new Label("Ready");
    private final ProgressIndicator loading = new ProgressIndicator();

    public AdminView(MainApp app) {
        this.app = app;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0f1117;");
        root.setTop(buildTopbar());
        root.setCenter(buildCenter());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1150, 720);
        scene.getStylesheets().add(
                getClass().getResource("/ui/style.css").toExternalForm()
        );

        refresh();
        return scene;
    }

    // ── Top bar ──────────────────────────────────────────────
    private HBox buildTopbar() {
        HBox bar = new HBox(14);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("topbar");

        Button back = new Button("← Home");
        back.getStyleClass().addAll("btn", "btn-ghost");
        back.setOnAction(e -> app.goLanding());

        Label title = new Label("Book Management");
        title.getStyleClass().add("topbar-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label sortHint = new Label("💡 Click any column header to sort");
        sortHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #454d6a;");

        Label adminBadge = new Label("🛠  Admin Mode");
        adminBadge.getStyleClass().add("badge-admin");

        Label who = new Label();
        who.textProperty().bind(
            app.state().nameProperty().concat("  ·  ").concat(app.state().roleProperty())
        );
        who.getStyleClass().add("muted");
        who.setStyle("-fx-font-size: 12px;");

        bar.getChildren().addAll(back, title, spacer, sortHint, adminBadge, who);
        return bar;
    }

    // ── Center ───────────────────────────────────────────────
    private HBox buildCenter() {
        if (!app.state().isAdmin()) return buildForbiddenPanel();
        configureTable();
        configureInputValidation();

        HBox main = new HBox(18);
        main.setPadding(new Insets(22, 26, 0, 26));
        main.getChildren().addAll(buildFormPanel(), buildTablePanel());
        return main;
    }

    // ── Form panel ───────────────────────────────────────────
    private VBox buildFormPanel() {
        VBox panel = new VBox(14);
        panel.getStyleClass().add("form-card");
        panel.setPrefWidth(280);

        Label formTitle = new Label("📋  Add New Book");
        formTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: 800; -fx-text-fill: #8b7fe8;");

        Label formSub = new Label("All fields required · Admin only");
        formSub.getStyleClass().add("muted");
        formSub.setStyle("-fx-font-size: 11px;");

        idField    .setPromptText("e.g. 101");
        titleField .setPromptText("e.g. The Hobbit");
        authorField.setPromptText("e.g. J.R.R. Tolkien");
        yearField  .setPromptText("e.g. 1937");

        Button btnAdd = new Button("＋  Add Book");
        btnAdd.getStyleClass().addAll("btn", "btn-purple");
        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setOnAction(e -> add());

        Button btnDelete = new Button("🗑  Delete Selected");
        btnDelete.getStyleClass().addAll("btn", "btn-danger");
        btnDelete.setMaxWidth(Double.MAX_VALUE);
        btnDelete.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        btnDelete.setOnAction(e -> deleteSelected());

        Button btnRefresh = new Button("↻  Refresh List");
        btnRefresh.getStyleClass().addAll("btn", "btn-ghost");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);
        btnRefresh.setOnAction(e -> refresh());

        panel.getChildren().addAll(
            formTitle, formSub, new Separator(),
            fieldRow("Book ID",  idField),
            fieldRow("Title",    titleField),
            fieldRow("Author",   authorField),
            fieldRow("Year",     yearField),
            btnAdd, new Separator(),
            btnDelete, btnRefresh
        );
        return panel;
    }

    private VBox fieldRow(String labelText, TextField field) {
        VBox box = new VBox(5);
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 10px; -fx-font-weight: 700; -fx-text-fill: #6b7898;");
        box.getChildren().addAll(lbl, field);
        return box;
    }

    // ── Table panel ──────────────────────────────────────────
    private VBox buildTablePanel() {
        VBox panel = new VBox(0);
        panel.getStyleClass().add("card");
        panel.setStyle("-fx-padding: 0;");
        HBox.setHgrow(panel, Priority.ALWAYS);

        table.setItems(app.sharedBooks());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setPlaceholder(new Label("No books found"));

        panel.getChildren().add(table);
        return panel;
    }

    private HBox buildForbiddenPanel() {
        HBox box = new HBox();
        box.setAlignment(Pos.CENTER);
        VBox inner = new VBox(12);
        inner.setAlignment(Pos.CENTER);
        inner.getChildren().addAll(new Label("⛔"), new Label("Admin permission required"));
        box.getChildren().add(inner);
        return box;
    }

    // ── Status bar ───────────────────────────────────────────
    private HBox buildStatusBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10, 26, 12, 26));
        bar.setAlignment(Pos.CENTER_LEFT);

        loading.setPrefSize(16, 16);
        loading.setVisible(false);
        statusLabel.getStyleClass().add("muted");
        statusLabel.setStyle("-fx-font-size: 11px;");

        bar.getChildren().addAll(loading, statusLabel);
        return bar;
    }

    // ── Table configuration ──────────────────────────────────
    private void configureTable() {
        TableColumn<BookDTO, Long> cId = new TableColumn<>("#  ↕");
        cId.setCellValueFactory(new PropertyValueFactory<>("id"));
        cId.setMaxWidth(70);
        cId.setSortable(true);

        TableColumn<BookDTO, String> cTitle = new TableColumn<>("Title  ↕");
        cTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        cTitle.setSortable(true);

        TableColumn<BookDTO, String> cAuthor = new TableColumn<>("Author  ↕");
        cAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        cAuthor.setSortable(true);

        TableColumn<BookDTO, Integer> cYear = new TableColumn<>("Year  ↕");
        cYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        cYear.setMaxWidth(90);
        cYear.setSortable(true);

        TableColumn<BookDTO, Boolean> cStatus = new TableColumn<>("Status  ↕");
        cStatus.setCellValueFactory(new PropertyValueFactory<>("borrowed"));
        cStatus.setMaxWidth(130);
        cStatus.setSortable(true);
        cStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean borrowed, boolean empty) {
                super.updateItem(borrowed, empty);
                if (empty || borrowed == null) { setGraphic(null); return; }
                Label badge = new Label(borrowed ? "Borrowed" : "Available");
                badge.getStyleClass().add(borrowed ? "badge-borrowed" : "badge-available");
                setGraphic(badge);
            }
        });

        table.getColumns().setAll(cId, cTitle, cAuthor, cYear, cStatus);

        // ★ Enable built-in JavaFX column sorting ★
        table.setSortPolicy(tv -> {
            javafx.collections.FXCollections.sort(tv.getItems(), tv.getComparator());
            return true;
        });

        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(BookDTO item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("borrowed-row");
                if (!empty && item != null && item.borrowed) {
                    getStyleClass().add("borrowed-row");
                }
            }
        });
    }

    // ── Input validation ─────────────────────────────────────
    private void configureInputValidation() {
        idField.textProperty().addListener((obs, o, n) -> {
            if (n != null && !n.matches("\\d*")) idField.setText(n.replaceAll("[^\\d]", ""));
        });
        yearField.textProperty().addListener((obs, o, n) -> {
            if (n != null && !n.matches("\\d*")) yearField.setText(n.replaceAll("[^\\d]", ""));
        });
    }

    // ── Data operations ──────────────────────────────────────
    private void setLoading(boolean v) { loading.setVisible(v); table.setDisable(v); }
    private void setStatus(String text) { statusLabel.setText(text); }

    private void refresh() {
        if (!app.state().isAdmin()) return;
        setLoading(true); setStatus("Loading books…");

        FxAsync.run(
            () -> { try { return app.controller().getAll(app.state().getRole(), app.state().getName().trim()); }
                    catch (Exception e) { throw new RuntimeException(e.getMessage(), e); } },
            res -> { app.sharedBooks().setAll(res); setStatus("Loaded " + res.size() + " books"); },
            err -> { setStatus("Error: " + err.getMessage()); showError("Refresh failed", err.getMessage()); },
            () -> setLoading(false)
        );
    }

    private void add() {
        if (!app.state().isAdmin()) { showError("Forbidden", "Admin permission required."); return; }
        if (isBlank(idField.getText()) || isBlank(titleField.getText()) ||
            isBlank(authorField.getText()) || isBlank(yearField.getText())) {
            showError("Validation", "All fields are required."); return;
        }

        long id = Long.parseLong(idField.getText().trim());
        int year = Integer.parseInt(yearField.getText().trim());
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();

        setLoading(true); setStatus("Adding book…");

        FxAsync.run(
            () -> { try { app.controller().addBook(app.state().getRole(), app.state().getName().trim(), id, title, author, year); return null; }
                    catch (Exception e) { throw new RuntimeException(e.getMessage(), e); } },
            ignored -> { idField.clear(); titleField.clear(); authorField.clear(); yearField.clear();
                         setStatus("Book added successfully"); refresh(); },
            err -> { setStatus("Error: " + err.getMessage()); showError("Add failed", err.getMessage()); },
            () -> setLoading(false)
        );
    }

    private void deleteSelected() {
        BookDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Validation", "No book selected."); return; }
        if (!app.state().isAdmin()) { showError("Forbidden", "Admin permission required."); return; }
        if (!confirm("Delete Book", "Delete \"" + sel.title + "\" (id=" + sel.id + ")?")) return;

        setLoading(true); setStatus("Deleting book…");

        FxAsync.run(
            () -> { try { app.controller().deleteBook(app.state().getRole(), app.state().getName().trim(), sel.id); return null; }
                    catch (Exception e) { throw new RuntimeException(e.getMessage(), e); } },
            ignored -> { setStatus("Book deleted"); refresh(); },
            err -> { setStatus("Error: " + err.getMessage()); showError("Delete failed", err.getMessage()); },
            () -> setLoading(false)
        );
    }

    private boolean confirm(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void showError(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}
