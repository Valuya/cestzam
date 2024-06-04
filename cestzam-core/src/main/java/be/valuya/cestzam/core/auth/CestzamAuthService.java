package be.valuya.cestzam.core.auth;

import be.valuya.cestzam.core.auth.csam.CsamAuthSession;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.service.CestzamServiceProviderService;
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

    @Inject
    CestzamServiceProviderService serviceProviderService;

    @PostConstruct
    public void init() {
        handlersMap = authHandlers.stream()
                .collect(Collectors.toMap(
                        CestzamAuthHandler::getSessionType,
                        session -> session
                ));
    }

    public CestzamSession processAuthSession(CestzamSession cestzamSession,
                                             Map<String, String> parameters) throws CestzamClientError {
        AuthSession authSession = cestzamSession.getAuthSession();
        if (authSession == null) {
            throw new CestzamClientError("No session");
        }
        Class<? extends AuthSession> authSessionType = handlersMap.keySet().stream()
                .filter(sessionType -> sessionType.isAssignableFrom(authSession.getClass()))
                .findAny()
                .orElseThrow(() -> new CestzamClientError("No provider for auth session type %s".formatted(authSession.getClass())));

        CestzamAuthHandler authHandler = handlersMap.get(authSessionType);
        CestzamSession updatedSession = authHandler.processAuthSession(cestzamSession, parameters);
        AuthSession updatedAuthSession = updatedSession.getAuthSession();

        if (updatedAuthSession instanceof CsamAuthSession.Authenticated authenticated) {
            return serviceProviderService.processAuthSessionCompletion(updatedSession);
        } else {
            return updatedSession;
        }

    }

}
