package be.valuya.cestzam.core.auth;

import be.valuya.cestzam.client.error.CestzamClientError;
import be.valuya.cestzam.core.error.CestzamServerError;
import be.valuya.cestzam.core.session.CestzamSession;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import jakarta.annotation.PostConstruct;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class CestzamAuthService {

    @Inject
    Instance<CestzamAuthHandler> authHandlers;
    private Map<String, CestzamAuthHandler> handlersMap;

    @PostConstruct
    public void init() {
        handlersMap = authHandlers.stream()
                .collect(Collectors.toMap(
                        CestzamAuthHandler::getMethod,
                        session -> session
                ));
    }

    public CestzamSession processAuthSession(CestzamSession cestzamSession) throws CestzamServerError, CestzamClientError {
        AuthSession authSession = cestzamSession.getAuthSession();
        if (authSession == null) {
            throw new CestzamClientError("No session");
        }
        String authMethod = authSession.getMethod();
        CestzamAuthHandler authHandler = handlersMap.get(authMethod);
        if (authHandler == null) {
            throw new CestzamClientError("No provider for auth method %s".formatted(authMethod));
        }

        CestzamSession updatedSession = authHandler.processAuthSession(cestzamSession);
        return updatedSession;
    }

}
