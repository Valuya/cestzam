package be.valuya.cestzam;

import be.valuya.cestzam.api.util.CestzamHeaders;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.SessionStore;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;

import java.util.Locale;
import java.util.Optional;

@RequestScoped
public class CestzamWsSessionService {

    @Context
    HttpHeaders httpHeaders;
    @Inject
    SessionStore sessionStore;

    @Produces
    public CestzamSession getCestzamSession() {
        String sessionIdString = httpHeaders.getHeaderString(CestzamHeaders.HEADER_SESSION_ID);
        Optional<CestzamSession> existingSession = Optional.ofNullable(sessionIdString)
                .filter(id -> !id.isBlank())
                .flatMap(sessionStore::getSession);

        Locale language = httpHeaders.getLanguage();
        return existingSession.orElseGet(() -> sessionStore.createSession(language));
    }


}
