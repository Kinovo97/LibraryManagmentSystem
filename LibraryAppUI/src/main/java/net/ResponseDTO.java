package net;

public class ResponseDTO {
    public boolean success;
    public String code;
    public String message;
    public Object data;

    public ResponseDTO() {}

    @Override
    public String toString() {
        return "ResponseDTO{success=" + success +
                ", code='" + code + '\'' +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}