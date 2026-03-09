package ui;

import client.ClientController;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import model.BookDTO;
import net.NetClient;

public class MainApp extends Application {

    private Stage   stage;
    private AppSession session;

    private final AppState               appState    = new AppState();
    private final ObservableList<BookDTO> sharedBooks = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        ClientController controller = new ClientController(new NetClient("localhost", 8080));
        this.session = new AppSession(controller);

        stage.setTitle("Library Management System");
        stage.setMinWidth(900);
        stage.setMinHeight(600);

        // Start at Login screen
        goLogin();
        stage.show();
    }

    // ── Navigation ────────────────────────────────────────────

    public void goLogin() {
        LoginView view = new LoginView(this);
        stage.setScene(view.createScene());
    }

    public void goLanding() {
        LandingView view = new LandingView(this);
        stage.setScene(view.createScene());
    }

    public void goSearch() {
        SearchView view = new SearchView(this);
        stage.setScene(view.createScene());
    }

    public void goAdmin() {
        AdminView view = new AdminView(this);
        stage.setScene(view.createScene());
    }

    // ── Accessors ─────────────────────────────────────────────

    public AppState               state()       { return appState;    }
    public ObservableList<BookDTO> sharedBooks() { return sharedBooks; }
    public ClientController       controller()  { return session.controller; }

    // ── Main ──────────────────────────────────────────────────
    public static void main(String[] args) {
        launch(args);
    }
}
