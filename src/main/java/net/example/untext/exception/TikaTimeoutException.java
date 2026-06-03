package net.example.untext.exception;

public class TikaTimeoutException extends RuntimeException {

    public TikaTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
