package be.valuya.cestzam.core.auth.itsme;

import be.valuya.cestzam.alibabauth.CestzamAlibabauthClientService;
import be.valuya.cestzam.core.auth.AuthSession;
import be.valuya.cestzam.core.auth.CestzamAuthHandler;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class ItsmeSessionHandler implements CestzamAuthHandler {

    @Inject
    CestzamAlibabauthClientService alibabauthClientService;

    @Override
    public Class<? extends AuthSession> getSessionType() {
        return ItsmeAuthSession.class;
    }

    @Override
    public CestzamSession processAuthSession(CestzamSession cestzamSession, Map<String, String> parameters) throws CestzamClientError {
        ItsmeAuthSession authSession = cestzamSession.getTypedAuthSession(ItsmeAuthSession.class);
        return switch (authSession) {
            case ItsmeAuthSession.New newSession -> handleNewSession(cestzamSession, newSession, parameters);
            case ItsmeAuthSession.PokaYokaChallengeRequest pokaYokaChallengeRequest ->
                    handleCodeRequestSesssion(cestzamSession, pokaYokaChallengeRequest, parameters);
            case ItsmeAuthSession.Errored errored -> cestzamSession;
        };
    }

    private CestzamSession handleNewSession(CestzamSession cestzamSession, ItsmeAuthSession.New authSession, Map<String, String> parameters) throws CestzamClientError {
        String phoneNumber = parameters.get(ItsmeAuthSession.New.PARAM_PHONE_NUMBER);

        CestzamSession updatedSession = alibabauthClientService.startItsmeFlow(cestzamSession, phoneNumber);
        return updatedSession;
    }

    private CestzamSession handleCodeRequestSesssion(CestzamSession cestzamSession, ItsmeAuthSession.PokaYokaChallengeRequest authSession,
                                                     Map<String, String> parameters) throws CestzamClientError {
        CestzamCookies cookies = cestzamSession.getCookies();
        String waitCompletionValue = parameters.get(ItsmeAuthSession.PokaYokaChallengeRequest.PARAM_WAIT_COMPLETION);
        boolean waitCompletion = Optional.ofNullable(waitCompletionValue).map(Boolean::parseBoolean).orElse(false);

        if (waitCompletion) {
            return alibabauthClientService.waitItsmeFlowCompletion(cestzamSession);
        } else {
            // TODO polling
            ItsmeAuthSession.Errored updatedSession = new ItsmeAuthSession.Errored("Not implemented");
            return cestzamSession.toBuilder()
                    .authSession(updatedSession)
                    .build();
        }
    }
}
