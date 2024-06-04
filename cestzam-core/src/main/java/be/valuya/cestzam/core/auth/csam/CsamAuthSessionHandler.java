package be.valuya.cestzam.core.auth.csam;

import be.valuya.cestzam.core.auth.AuthSession;
import be.valuya.cestzam.core.auth.CestzamAuthHandler;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;

@ApplicationScoped
public class CsamAuthSessionHandler implements CestzamAuthHandler {
    @Override
    public Class<? extends AuthSession> getSessionType() {
        return CsamAuthSession.class;
    }

    @Override
    public CestzamSession processAuthSession(CestzamSession cestzamSession, Map<String, String> parameters) throws CestzamClientError {
        CsamAuthSession authSession = cestzamSession.getTypedAuthSession(CsamAuthSession.class);
        return switch (authSession) {
            case CsamAuthSession.CapacitySelect capacitySelect ->
                    processCapacitySelectSession(cestzamSession, capacitySelect, parameters);
            case CsamAuthSession.MethodSelect methodSelect -> cestzamSession;
            case CsamAuthSession.Authenticated authenticated -> cestzamSession;
            case CsamAuthSession.Errored errored -> cestzamSession;
            case CsamAuthSession.New newSession -> cestzamSession;
        };
    }

    private CestzamSession processCapacitySelectSession(CestzamSession cestzamSession, CsamAuthSession.CapacitySelect capacitySelect, Map<String, String> parameters) {
        String capacityParam = parameters.get(CsamAuthSession.CapacitySelect.PARAMETERS_CAPACITY);
        String mandateParam = parameters.get(CsamAuthSession.CapacitySelect.PARAMETER_MANDATE);


        return cestzamSession.toBuilder()
                .authSession(new CsamAuthSession.Errored("not implemented"))
                .build();
    }
}
