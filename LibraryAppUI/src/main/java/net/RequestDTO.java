package net;

import java.util.Map;

public class RequestDTO {
    public Map<String, String> headers;
    public Map<String, String> body;

    public RequestDTO() {}

    public RequestDTO(Map<String, String> headers, Map<String, String> body) {
        this.headers = headers;
        this.body = body;
    }
}