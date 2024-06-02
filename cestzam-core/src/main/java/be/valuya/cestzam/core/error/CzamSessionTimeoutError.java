package be.valuya.cestzam.core.error;

public class CzamSessionTimeoutError extends CestzamClientError {
    public CzamSessionTimeoutError() {
        super("CZAM session expired");
    }
}
