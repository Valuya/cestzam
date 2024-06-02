package be.valuya.cestzam.core.auth.itsme;

import be.valuya.cestzam.core.auth.CestzamAuthHandler;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ItsmeSessionHandler implements CestzamAuthHandler {

    @Override
    public String getMethod() {
        return ItsmeAuthSession.ITSME;
    }

    @Override
    public CestzamSession processAuthSession(CestzamSession cestzamSession) {
        ItsmeAuthSession authSession = (ItsmeAuthSession) cestzamSession.getAuthSession();
        return switch (authSession) {
            case ItsmeAuthSession.New newSession -> handleNewSession(cestzamSession, newSession);
            case ItsmeAuthSession.Authenticated authenticated -> cestzamSession;
            case ItsmeAuthSession.Errored errored -> cestzamSession;
            case ItsmeAuthSession.Expired expired -> cestzamSession;
            case ItsmeAuthSession.PokaYokaChallengeRequest pokaYokaChallengeRequest ->
                    handleCodeRequestSesssion(cestzamSession, pokaYokaChallengeRequest);
        };
    }

    private CestzamSession handleNewSession(CestzamSession cestzamSession, ItsmeAuthSession.New authSession) {
        CestzamCookies cookies = cestzamSession.getCookies();
        String phoneNumber = authSession.getPhoneNumber();

        // TODO submit phonenumber form
        ItsmeAuthSession.Errored updatedSession = new ItsmeAuthSession.Errored("Not implemented");
        return cestzamSession.toBuilder()
                .authSession(updatedSession)
                .build();
    }

    private CestzamSession handleCodeRequestSesssion(CestzamSession cestzamSession, ItsmeAuthSession.PokaYokaChallengeRequest authSession) {
        CestzamCookies cookies = cestzamSession.getCookies();

        // TODO poll
        ItsmeAuthSession.Errored updatedSession = new ItsmeAuthSession.Errored("Not implemented");
        return cestzamSession.toBuilder()
                .authSession(updatedSession)
                .build();
    }
}
