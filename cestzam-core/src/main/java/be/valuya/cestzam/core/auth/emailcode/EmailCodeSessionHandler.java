package be.valuya.cestzam.core.auth.emailcode;

import be.valuya.cestzam.core.auth.CestzamAuthHandler;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EmailCodeSessionHandler implements CestzamAuthHandler {

    @Override
    public String getMethod() {
        return EmailCodeSession.EMAIL_CODE;
    }

    @Override
    public CestzamSession processAuthSession(CestzamSession cestzamSession) {
        EmailCodeSession authSession = (EmailCodeSession) cestzamSession.getAuthSession();
        EmailCodeSessionStatus status = authSession.getStatus();
        return switch (authSession) {
            case EmailCodeSession.New newCodeSession -> handleNewSession(cestzamSession, newCodeSession);
            case EmailCodeSession.CodeRequest codeRequest -> handleCodeRequestSesssion(cestzamSession, codeRequest);
            case EmailCodeSession.CodeResponse codeResponse -> handleCodeResponseSesssion(cestzamSession, codeResponse);
            case EmailCodeSession.Authenticated authenticated -> cestzamSession;
            case EmailCodeSession.Errored errored -> cestzamSession;
            case EmailCodeSession.Expired expired -> cestzamSession;
        };
    }

    private CestzamSession handleNewSession(CestzamSession cestzamSession, EmailCodeSession.New authSession) {
        String username = authSession.getUsername();
        String password = authSession.getPassword();
        String configuredRecipientEmail = authSession.getConfiguredRecipientEmail();
        CestzamCookies cookies = cestzamSession.getCookies();

        // TODO submit username/password form
        EmailCodeSession.Errored updatedSession = new EmailCodeSession.Errored("Not implemented");
        return cestzamSession.toBuilder()
                .authSession(updatedSession)
                .build();
    }

    private CestzamSession handleCodeRequestSesssion(CestzamSession cestzamSession, EmailCodeSession.CodeRequest authSession) {
        CestzamCookies cookies = cestzamSession.getCookies();

        // TODO poll
        EmailCodeSession.Errored updatedSession = new EmailCodeSession.Errored("Not implemented");
        return cestzamSession.toBuilder()
                .authSession(updatedSession)
                .build();
    }

    private CestzamSession handleCodeResponseSesssion(CestzamSession cestzamSession, EmailCodeSession.CodeResponse authSession) {
        CestzamCookies cookies = cestzamSession.getCookies();

        // TODO post code response
        EmailCodeSession.Errored updatedSession = new EmailCodeSession.Errored("Not implemented");
        return cestzamSession.toBuilder()
                .authSession(updatedSession)
                .build();
    }
}
