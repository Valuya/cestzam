package be.valuya.cestzam.core.error;

import be.valuya.cestzam.core.client.error.CestzamClientError;

public class CzamSessionTimeoutError extends CestzamClientError {
    public CzamSessionTimeoutError() {
        super("CZAM session expired");
    }
}
