package be.valuya.cestzam.converter;

import be.valuya.cestzam.api.model.myminfin.session.CestzmMyminfinSession;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.SessionStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class CestzamSessionConverter {

    @Inject
    SessionStore sessionStore;

    public CestzmMyminfinSession storeMyminfinSession(CestzamSession cestzamSession) {
        sessionStore.storeSession(cestzamSession.getId(), cestzamSession);
        return CestzmMyminfinSession.builder()
                .sessionId(cestzamSession.getId())
                .build();
    }
}
