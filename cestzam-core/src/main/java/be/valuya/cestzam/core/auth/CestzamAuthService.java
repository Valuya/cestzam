package be.valuya.cestzam.core.auth;

import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class CestzamAuthService {

    @Inject
    Instance<CestzamAuthHandler> authHandlers;
    private Map<Class<? extends AuthSession>, CestzamAuthHandler> handlersMap;

    @PostConstruct
    public void init() {
        handlersMap = authHandlers.stream()
                .collect(Collectors.toMap(
                        CestzamAuthHandler::getSessionType,
                        session -> session
                ));
    }

    public CestzamSession processAuthSession(CestzamSession cestzamSession) throws CestzamClientError {
        return processAuthSession(cestzamSession, true);
    }

    public CestzamSession processAuthSession(CestzamSession cestzamSession,
                                             boolean block) throws CestzamClientError {
        AuthSession authSession = cestzamSession.getAuthSession();
        if (authSession == null) {
            throw new CestzamClientError("No session");
        }
        CestzamAuthHandler authHandler = handlersMap.get(authSession.getClass());
        if (authHandler == null) {
            throw new CestzamClientError("No provider for auth session type %s".formatted(authSession.getClass()));
        }

        CestzamSession updatedSession = authHandler.processAuthSession(cestzamSession, block);
        return updatedSession;
    }

}
