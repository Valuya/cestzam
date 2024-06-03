package be.valuya.cestzam.core.error;

public class CestzamServerError extends RuntimeException {
    public CestzamServerError(String message) {
        super(message);
    }

    public CestzamServerError(Throwable cause) {
        super(cause);
    }
}
