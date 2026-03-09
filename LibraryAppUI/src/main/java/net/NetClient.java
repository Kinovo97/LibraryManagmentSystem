package net;

import com.google.gson.Gson;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class NetClient {

    private final String host;
    private final int    port;
    private final Gson   gson = new Gson();

    public NetClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String send(Map<String, String> headers, Map<String, String> body) throws IOException {
        RequestDTO req = new RequestDTO(headers, body);
        String json = gson.toJson(req);
        return sendRaw(json);
    }

    public String sendRaw(String jsonLine) throws IOException {
        try (Socket socket = new Socket(host, port);
             BufferedWriter out = new BufferedWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

            out.write(jsonLine);
            out.newLine();
            out.flush();

            String resp = in.readLine();
            return resp == null ? "" : resp;
        }
    }
}
