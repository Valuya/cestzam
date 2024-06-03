package be.valuya.cestzam.core.client.error;

public class CzamSessionTimeoutError extends CestzamClientError {
    public CzamSessionTimeoutError() {
        super("CZAM session expired");
    }
}
