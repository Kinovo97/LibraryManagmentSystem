package ui;

import client.ClientController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.BookDTO;

import java.util.List;

public class AppSession {
    public String role = "USER";
    public String name = "User";

    public final ClientController controller;
    public final ObservableList<BookDTO> books = FXCollections.observableArrayList();

    public AppSession(ClientController controller) {
        this.controller = controller;
    }

    public List<BookDTO> reloadBooks() throws Exception {
        List<BookDTO> res = controller.getAll(role, name);
        books.setAll(res);
        return res;
    }
}