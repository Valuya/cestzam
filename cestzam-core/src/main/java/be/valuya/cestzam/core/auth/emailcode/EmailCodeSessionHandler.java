package be.valuya.cestzam.core.auth.emailcode;

import be.valuya.cestzam.alibabauth.CestzamAlibabauthClientService;
import be.valuya.cestzam.core.auth.AuthSession;
import be.valuya.cestzam.core.auth.CestzamAuthHandler;
import be.valuya.cestzam.core.auth.itsme.ItsmeAuthSession;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class EmailCodeSessionHandler implements CestzamAuthHandler {

    @Inject
    CestzamAlibabauthClientService alibabauthClientService;

    @Override
    public Class<? extends AuthSession> getSessionType() {
        return EmailCodeSession.class;
    }

    @Override
    public CestzamSession processAuthSession(CestzamSession cestzamSession, Map<String, String> parameters) throws CestzamClientError {
        EmailCodeSession authSession = (EmailCodeSession) cestzamSession.getAuthSession();
        return switch (authSession) {
            case EmailCodeSession.New newCodeSession -> handleNewSession(cestzamSession, newCodeSession, parameters);
            case EmailCodeSession.CodeRequest codeRequest ->
                    handleCodeRequestSesssion(cestzamSession, codeRequest, parameters);
            case EmailCodeSession.Errored errored -> cestzamSession;
        };
    }

    private CestzamSession handleNewSession(CestzamSession cestzamSession, EmailCodeSession.New authSession, Map<String, String> parameters) throws CestzamClientError {
        String username = parameters.get(EmailCodeSession.New.PARAM_USERNAME);
        String password = parameters.get(EmailCodeSession.New.PARAM_PASSWORD);
        String configuredRecipientEmail = authSession.getConfiguredRecipientEmail();
        CestzamCookies cookies = cestzamSession.getCookies();

        CestzamSession updatedSession = alibabauthClientService.startEmailFlow(cestzamSession, username, password, configuredRecipientEmail);
        return updatedSession;
    }

    private CestzamSession handleCodeRequestSesssion(CestzamSession cestzamSession, EmailCodeSession.CodeRequest codeRequest,
                                                     Map<String, String> parameters) throws CestzamClientError {
        CestzamCookies cookies = cestzamSession.getCookies();
        String waitCompletionValue = parameters.get(EmailCodeSession.CodeRequest.PARAM_WAIT_COMPLETION);
        boolean waitCompletion = Optional.ofNullable(waitCompletionValue).map(Boolean::parseBoolean).orElse(false);

        String code = parameters.get(EmailCodeSession.CodeRequest.PARAM_CODE);

        if (code != null) {
            CestzamSession updatedSession = alibabauthClientService.submitEmailFlowCode(cestzamSession, code);
            return updatedSession;
        }

        if (waitCompletion) {
            return alibabauthClientService.waitEmailFlowCompletion(cestzamSession);
        } else {
            ItsmeAuthSession.Errored updatedSession = new ItsmeAuthSession.Errored("Polling not implemented");
            return cestzamSession.toBuilder()
                    .authSession(updatedSession)
                    .build();
        }
    }
}
