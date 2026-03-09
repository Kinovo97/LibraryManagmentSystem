package client;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import model.BookDTO;
import net.NetClient;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ClientController {

    private final NetClient net;
    private final Gson      gson = new Gson();

    public ClientController(NetClient net) {
        this.net = net;
    }

    // ── Public API ────────────────────────────────────────────

    public List<BookDTO> getAll(String role, String name) throws Exception {
        String raw = net.send(buildHeaders(role, name, "getAll"), Collections.emptyMap());
        return parseBookList(raw);
    }

    public List<BookDTO> search(String role, String name, String title) throws Exception {
        return search(role, name, title, 2);
    }

    public List<BookDTO> search(String role, String name, String title, int threshold) throws Exception {
        String raw = net.send(
                buildHeaders(role, name, "search"),
                Map.of("title", title, "threshold", String.valueOf(threshold))
        );
        return parseBookList(raw);
    }

    public void addBook(String role, String name,
                        long id, String title, String author, int year) throws Exception {
        String raw = net.send(
                buildHeaders(role, name, "add"),
                Map.of(
                        "id",     String.valueOf(id),
                        "title",  title,
                        "author", author,
                        "year",   String.valueOf(year)
                )
        );
        ensureSuccess(raw);
    }

    public void deleteBook(String role, String name, long id) throws Exception {
        String raw = net.send(
                buildHeaders(role, name, "delete"),
                Map.of("id", String.valueOf(id))
        );
        ensureSuccess(raw);
    }

    public void borrowBook(String role, String name, long id) throws Exception {
        String raw = net.send(
                buildHeaders(role, name, "borrow"),
                Map.of("id", String.valueOf(id))
        );
        ensureSuccess(raw);
    }

    public void returnBook(String role, String name, long id) throws Exception {
        String raw = net.send(
                buildHeaders(role, name, "return"),
                Map.of("id", String.valueOf(id))
        );
        ensureSuccess(raw);
    }


    private Map<String, String> buildHeaders(String role, String name, String action) {
        return Map.of(
                "action",    action,
                "actorRole", role == null ? "" : role,
                "actorName", name == null ? "" : name,
                "actorId",   "1"
        );
    }

    private List<BookDTO> parseBookList(String raw) throws Exception {
        if (raw == null || raw.isBlank()) throw new Exception("Empty response from server");

        JsonObject outer = JsonParser.parseString(raw).getAsJsonObject();

        boolean outerOk = outer.has("success") && outer.get("success").getAsBoolean();
        if (!outerOk) {
            String msg = outer.has("message") ? outer.get("message").getAsString() : "Request failed";
            throw new Exception(msg);
        }

        if (!outer.has("data") || outer.get("data").isJsonNull()) {
            throw new Exception("No data in response");
        }

        JsonObject inner = outer.getAsJsonObject("data");

        boolean innerOk = inner.has("success") && inner.get("success").getAsBoolean();
        if (!innerOk) {
            String msg = "Request failed";
            if (inner.has("message") && !inner.get("message").isJsonNull()) {
                msg = inner.get("message").getAsString();
            } else if (inner.has("code") && !inner.get("code").isJsonNull()) {
                msg = inner.get("code").getAsString();
            }
            throw new Exception(msg);
        }

        if (!inner.has("data") || inner.get("data").isJsonNull()) {
            return Collections.emptyList();
        }

        JsonElement dataEl = inner.get("data");
        Type listType = TypeToken.getParameterized(List.class, BookDTO.class).getType();
        List<BookDTO> books = gson.fromJson(dataEl, listType);
        return books != null ? books : Collections.emptyList();
    }

    private void ensureSuccess(String raw) throws Exception {
        if (raw == null || raw.isBlank()) throw new Exception("Empty response from server");

        JsonObject outer = JsonParser.parseString(raw).getAsJsonObject();

        boolean outerOk = outer.has("success") && outer.get("success").getAsBoolean();
        if (!outerOk) {
            String msg = outer.has("message") ? outer.get("message").getAsString() : "Request failed";
            throw new Exception(msg);
        }

        if (!outer.has("data") || outer.get("data").isJsonNull()) return;

        JsonElement dataEl = outer.get("data");
        if (!dataEl.isJsonObject()) return;

        JsonObject inner = dataEl.getAsJsonObject();
        boolean innerOk = inner.has("success") && inner.get("success").getAsBoolean();
        if (!innerOk) {
            String msg = "Request failed";
            if (inner.has("message") && !inner.get("message").isJsonNull()) {
                msg = inner.get("message").getAsString();
            } else if (inner.has("code") && !inner.get("code").isJsonNull()) {
                msg = inner.get("code").getAsString();
            }
            throw new Exception(msg);
        }
    }
}
