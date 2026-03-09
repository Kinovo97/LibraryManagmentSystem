package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.BookDTO;


public class SearchView {

    private final MainApp app;

    private final TableView<BookDTO> table      = new TableView<>();
    private final TextField          searchField = new TextField();
    private final Label              statusLabel = new Label("Ready");
    private final ProgressIndicator  loading     = new ProgressIndicator();

    public SearchView(MainApp app) {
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

        Label title = new Label("Search Books");
        title.getStyleClass().add("topbar-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label sortHint = new Label("💡 Click any column header to sort");
        sortHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #454d6a;");

        Label who = new Label();
        who.textProperty().bind(
            app.state().nameProperty().concat("  ·  ").concat(app.state().roleProperty())
        );
        who.getStyleClass().add("muted");
        who.setStyle("-fx-font-size: 12px;");

        bar.getChildren().addAll(back, title, spacer, sortHint, who);
        return bar;
    }

    // ── Center ───────────────────────────────────────────────
    private VBox buildCenter() {
        configureTable();

        VBox wrapper = new VBox(0);
        wrapper.setPadding(new Insets(22, 26, 0, 26));

        HBox toolbar = buildToolbar();
        VBox.setMargin(toolbar, new Insets(0, 0, 10, 0));

        HBox actionBar = buildActionBar();
        VBox.setMargin(actionBar, new Insets(0, 0, 10, 0));

        VBox tableCard = new VBox();
        tableCard.getStyleClass().add("card");
        tableCard.setStyle("-fx-padding: 0;");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        table.setItems(app.sharedBooks());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        tableCard.getChildren().add(table);

        wrapper.getChildren().addAll(toolbar, actionBar, tableCard);
        VBox.setVgrow(wrapper, Priority.ALWAYS);
        return wrapper;
    }

    // ── Search toolbar ───────────────────────────────────────
    private HBox buildToolbar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Search by title…");
        searchField.setPrefWidth(340);
        searchField.setOnAction(e -> search());

        Button btnSearch  = new Button("🔍  Search");
        Button btnClear   = new Button("✕  Clear");
        Button btnRefresh = new Button("↻  Refresh");

        btnSearch .getStyleClass().addAll("btn", "btn-primary");
        btnClear  .getStyleClass().addAll("btn", "btn-ghost");
        btnRefresh.getStyleClass().addAll("btn", "btn-ghost");

        btnSearch .setOnAction(e -> search());
        btnClear  .setOnAction(e -> { searchField.clear(); refresh(); });
        btnRefresh.setOnAction(e -> refresh());

        bar.getChildren().addAll(searchField, btnSearch, btnClear, btnRefresh);
        return bar;
    }

    // ── Borrow / Return bar ──────────────────────────────────
    private HBox buildActionBar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);

        Button btnBorrow = new Button("📖  Borrow Selected");
        Button btnReturn = new Button("↩  Return Selected");

        btnBorrow.getStyleClass().addAll("btn", "btn-gold");
        btnReturn.getStyleClass().addAll("btn", "btn-ghost");

        btnBorrow.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        btnReturn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        btnBorrow.setOnAction(e -> borrowSelected());
        btnReturn.setOnAction(e -> returnSelected());

        Label hint = new Label("Select a row to borrow or return");
        hint.getStyleClass().add("muted");
        hint.setStyle("-fx-font-size: 11px;");

        bar.getChildren().addAll(btnBorrow, btnReturn, hint);
        return bar;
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

        // ★ This single line enables JavaFX built-in column sorting ★
        table.setSortPolicy(tv -> {
            javafx.collections.FXCollections.sort(tv.getItems(), tv.getComparator());
            return true;
        });

        // Borrowed rows warm tint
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

        table.setPlaceholder(new Label("No books found"));
    }

    // ── Data operations ──────────────────────────────────────
    private void setLoading(boolean v) { loading.setVisible(v); table.setDisable(v); }
    private void setStatus(String text) { statusLabel.setText(text); }

    private void refresh() {
        setLoading(true);
        setStatus("Loading books…");

        FxAsync.run(
            () -> {
                try {
                    return app.controller().getAll(
                        app.state().getRole(), app.state().getName().trim());
                } catch (Exception e) { throw new RuntimeException(e.getMessage(), e); }
            },
            res -> { app.sharedBooks().setAll(res); setStatus("Loaded " + res.size() + " books"); },
            err -> { setStatus("Error: " + err.getMessage()); showError("Refresh failed", err.getMessage()); },
            () -> setLoading(false)
        );
    }

    private void search() {
        String q = searchField.getText();
        if (q == null || q.isBlank()) { showError("Validation", "Please enter a search term."); return; }

        setLoading(true);
        setStatus("Searching…");

        FxAsync.run(
            () -> {
                try {
                    return app.controller().search(
                        app.state().getRole(), app.state().getName().trim(), q.trim());
                } catch (Exception e) { throw new RuntimeException(e.getMessage(), e); }
            },
            res -> { app.sharedBooks().setAll(res); setStatus("Found " + res.size() + " result(s) for \"" + q + "\""); },
            err -> { setStatus("Error: " + err.getMessage()); showError("Search failed", err.getMessage()); },
            () -> setLoading(false)
        );
    }

    private void borrowSelected() {
        BookDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (sel.borrowed) { showError("Cannot Borrow", "\"" + sel.title + "\" is already borrowed."); return; }

        setLoading(true);
        FxAsync.run(
            () -> { try { app.controller().borrowBook(app.state().getRole(), app.state().getName().trim(), sel.id); return null; }
                    catch (Exception e) { throw new RuntimeException(e.getMessage(), e); } },
            ignored -> { setStatus("\"" + sel.title + "\" borrowed"); refresh(); },
            err -> { setStatus("Error: " + err.getMessage()); showError("Borrow failed", err.getMessage()); },
            () -> setLoading(false)
        );
    }

    private void returnSelected() {
        BookDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        if (!sel.borrowed) { showError("Cannot Return", "\"" + sel.title + "\" is not currently borrowed."); return; }

        setLoading(true);
        FxAsync.run(
            () -> { try { app.controller().returnBook(app.state().getRole(), app.state().getName().trim(), sel.id); return null; }
                    catch (Exception e) { throw new RuntimeException(e.getMessage(), e); } },
            ignored -> { setStatus("\"" + sel.title + "\" returned"); refresh(); },
            err -> { setStatus("Error: " + err.getMessage()); showError("Return failed", err.getMessage()); },
            () -> setLoading(false)
        );
    }

    private void showError(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(message); a.showAndWait();
    }
}
