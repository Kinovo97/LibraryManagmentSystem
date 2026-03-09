package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class AppState {

    private final StringProperty role = new SimpleStringProperty("ADMIN");
    private final StringProperty name = new SimpleStringProperty("Admin");

    public StringProperty roleProperty() { return role; }
    public String getRole() { return role.get(); }
    public void setRole(String r) { role.set(r); }

    public StringProperty nameProperty() { return name; }
    public String getName() { return name.get(); }
    public void setName(String n) { name.set(n); }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(getRole());
    }
}