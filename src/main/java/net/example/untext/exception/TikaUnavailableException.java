package net.example.untext.exception;

public class TikaUnavailableException extends RuntimeException {

    public TikaUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public TikaUnavailableException(String message) {
        super(message);
    }
}
