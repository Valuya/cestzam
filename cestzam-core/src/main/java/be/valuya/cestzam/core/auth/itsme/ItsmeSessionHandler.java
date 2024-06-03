package be.valuya.cestzam.core.auth.itsme;

import be.valuya.cestzam.alibabauth.CestzamAlibabauthClientService;
import be.valuya.cestzam.core.auth.AuthSession;
import be.valuya.cestzam.core.auth.CestzamAuthHandler;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class ItsmeSessionHandler implements CestzamAuthHandler {

    @Inject
    CestzamAlibabauthClientService alibabauthClientService;

    @Override
    public Class<? extends AuthSession> getSessionType() {
        return ItsmeAuthSession.class;
    }

    @Override
    public CestzamSession processAuthSession(CestzamSession cestzamSession, boolean block) throws CestzamClientError {
        ItsmeAuthSession authSession = (ItsmeAuthSession) cestzamSession.getAuthSession();
        return switch (authSession) {
            case ItsmeAuthSession.New newSession -> handleNewSession(cestzamSession, newSession);
            case ItsmeAuthSession.Authenticated authenticated -> cestzamSession;
            case ItsmeAuthSession.Errored errored -> cestzamSession;
            case ItsmeAuthSession.Expired expired -> cestzamSession;
            case ItsmeAuthSession.PokaYokaChallengeRequest pokaYokaChallengeRequest ->
                    handleCodeRequestSesssion(cestzamSession, pokaYokaChallengeRequest, block);
        };
    }

    private CestzamSession handleNewSession(CestzamSession cestzamSession, ItsmeAuthSession.New authSession) throws CestzamClientError {
        String phoneNumber = authSession.getPhoneNumber();

        CestzamSession updatedSession = alibabauthClientService.startItsmeFlow(cestzamSession, phoneNumber);
        return updatedSession;
    }

    private CestzamSession handleCodeRequestSesssion(CestzamSession cestzamSession, ItsmeAuthSession.PokaYokaChallengeRequest authSession, boolean block) throws CestzamClientError {
        CestzamCookies cookies = cestzamSession.getCookies();

        if (!block) {
            // TODO polling
            ItsmeAuthSession.Errored updatedSession = new ItsmeAuthSession.Errored("Not implemented");
            return cestzamSession.toBuilder()
                    .authSession(updatedSession)
                    .build();
        }

        return alibabauthClientService.waitItsmeFlowCompletion(cestzamSession);
    }
}
