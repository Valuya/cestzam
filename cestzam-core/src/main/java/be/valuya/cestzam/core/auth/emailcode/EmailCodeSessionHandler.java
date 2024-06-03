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

@ApplicationScoped
public class EmailCodeSessionHandler implements CestzamAuthHandler {

    @Inject
    CestzamAlibabauthClientService alibabauthClientService;

    @Override
    public Class<? extends AuthSession> getSessionType() {
        return EmailCodeSession.class;
    }

    @Override
    public CestzamSession processAuthSession(CestzamSession cestzamSession, boolean block) throws CestzamClientError {
        EmailCodeSession authSession = (EmailCodeSession) cestzamSession.getAuthSession();
        return switch (authSession) {
            case EmailCodeSession.New newCodeSession -> handleNewSession(cestzamSession, newCodeSession);
            case EmailCodeSession.CodeRequest codeRequest ->
                    handleCodeRequestSesssion(cestzamSession, codeRequest, block);
            case EmailCodeSession.CodeResponse codeResponse -> handleCodeResponseSesssion(cestzamSession, codeResponse);
            case EmailCodeSession.Authenticated authenticated -> cestzamSession;
            case EmailCodeSession.Errored errored -> cestzamSession;
            case EmailCodeSession.Expired expired -> cestzamSession;
        };
    }

    private CestzamSession handleNewSession(CestzamSession cestzamSession, EmailCodeSession.New authSession) throws CestzamClientError {
        String username = authSession.getUsername();
        String password = authSession.getPassword();
        String configuredRecipientEmail = authSession.getConfiguredRecipientEmail();
        CestzamCookies cookies = cestzamSession.getCookies();

        CestzamSession updatedSession = alibabauthClientService.startEmailFlow(cestzamSession, username, password, configuredRecipientEmail);
        return updatedSession;
    }

    private CestzamSession handleCodeRequestSesssion(CestzamSession cestzamSession, EmailCodeSession.CodeRequest codeRequest, boolean block) {
        CestzamCookies cookies = cestzamSession.getCookies();

        if (!block) {
            // TODO polling
            ItsmeAuthSession.Errored updatedSession = new ItsmeAuthSession.Errored("Polling not implemented");
            return cestzamSession.toBuilder()
                    .authSession(updatedSession)
                    .build();
        }

        // TODO blocking call
        EmailCodeSession.Errored updatedSession = new EmailCodeSession.Errored("Not implemented");
        return cestzamSession.toBuilder()
                .authSession(updatedSession)
                .build();
    }

    private CestzamSession handleCodeResponseSesssion(CestzamSession cestzamSession, EmailCodeSession.CodeResponse authSession) throws CestzamClientError {
        CestzamCookies cookies = cestzamSession.getCookies();
        String code = authSession.getCode();

        CestzamSession udpatedSession = alibabauthClientService.submitEmailFlowCode(cestzamSession, code);
        return udpatedSession;
    }
}
