package be.valuya.cestzam.core;

import be.valuya.cestzam.client.error.CestzamClientError;
import be.valuya.cestzam.core.auth.CestzamAuthService;
import be.valuya.cestzam.core.auth.emailcode.EmailCodeSession;
import be.valuya.cestzam.core.auth.emailcode.EmailCodeSessionStatus;
import be.valuya.cestzam.core.auth.itsme.ItsmeAuthSession;
import be.valuya.cestzam.core.auth.itsme.ItsmeAuthSessionStatus;
import be.valuya.cestzam.core.error.CestzamServerError;
import be.valuya.cestzam.core.service.myminfin.MyminfinServiceProvider;
import be.valuya.cestzam.core.service.myminfin.MyminfinSession;
import be.valuya.cestzam.core.service.myminfin.MyminfinSessionStatus;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.mock.CdiExtension;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import javax.inject.Inject;
import java.util.Locale;

@ExtendWith(CdiExtension.class) // Runs the test with CDI-Unit
public class LoginMyMinfinTest {

    @Inject
    private MyminfinServiceProvider myminfinServiceProvider;
    @Inject
    private CestzamAuthService authService;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.itsme.phoneNumber")
    private String testItsmePhoneNumber;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.emailcode.username")
    private String testEmaiLCodeUsername;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.emailcode.password")
    private String testEmaiLCodePassword;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.emailcode.email")
    private String testEmaiLCodeEmail;


    @Test
    public void testItsmeAuth() throws CestzamServerError, CestzamClientError, InterruptedException {
        CestzamSession cestzamSession = myminfinServiceProvider.initSession(Locale.FRANCE);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        MyminfinSession myminfinSession = (MyminfinSession) cestzamSession.getServiceProviderSession();
        MyminfinSessionStatus myminfinSessionStatus = myminfinSession.getStatus();
        Assertions.assertEquals(MyminfinSessionStatus.UNAUTHENTICATED, myminfinSessionStatus);

        ItsmeAuthSession authSession = new ItsmeAuthSession.New(testItsmePhoneNumber);
        cestzamSession = new CestzamSession(
                cestzamSession.getCookies(),
                cestzamSession.getLocale(),
                authSession,
                myminfinSession
        );

        cestzamSession = authService.processAuthSession(cestzamSession);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        authSession = (ItsmeAuthSession) cestzamSession.getAuthSession();
        Assertions.assertEquals(ItsmeAuthSessionStatus.POKA_YOKA_CHALLENGE_REQUEST, authSession.getStatus());
        ItsmeAuthSession.PokaYokaChallengeRequest pokaYokaChallengeRequest = (ItsmeAuthSession.PokaYokaChallengeRequest) authSession;
        String pokaYokaImageUrl = pokaYokaChallengeRequest.getPokaYokaImageUrl();
        System.out.println("""
                #######################################################################
                ################### POKYA YOKA ########################################
                ########        %s         
                #######################################################################
                """.formatted(pokaYokaImageUrl));

        do {
            Thread.sleep(2000);

            cestzamSession = authService.processAuthSession(cestzamSession);

            Assertions.assertNotNull(cestzamSession.getCookies());
            Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
            Assertions.assertNotNull(cestzamSession.getAuthSession());
            Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

            authSession = (ItsmeAuthSession) cestzamSession.getAuthSession();
            switch (authSession.getStatus()) {
                case POKA_YOKA_CHALLENGE_REQUEST -> {
                    continue;
                }
                case AUTHENTICATED -> {
                    break;
                }
                case EXPIRED -> {
                    throw new AssertionError("Auth expired");
                }
                case ERRORED -> {
                    throw new AssertionError("Auth errored: %s".formatted(((ItsmeAuthSession.Errored) authSession).getReason()));
                }
            }
        } while (authSession.getStatus() != ItsmeAuthSessionStatus.AUTHENTICATED);

        ItsmeAuthSession.Authenticated authenticatedSessions = (ItsmeAuthSession.Authenticated) authSession;
        Assertions.assertNotNull(authenticatedSessions);
    }

    @Test
    public void testEmailCodeAuth() throws CestzamServerError, CestzamClientError, InterruptedException {
        CestzamSession cestzamSession = myminfinServiceProvider.initSession(Locale.FRANCE);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        MyminfinSession myminfinSession = (MyminfinSession) cestzamSession.getServiceProviderSession();
        MyminfinSessionStatus myminfinSessionStatus = myminfinSession.getStatus();
        Assertions.assertEquals(MyminfinSessionStatus.UNAUTHENTICATED, myminfinSessionStatus);

        EmailCodeSession authSession = new EmailCodeSession.New(testEmaiLCodeUsername, testEmaiLCodePassword, testEmaiLCodeEmail);
        cestzamSession = new CestzamSession(
                cestzamSession.getCookies(),
                cestzamSession.getLocale(),
                authSession,
                myminfinSession
        );

        cestzamSession = authService.processAuthSession(cestzamSession);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        authSession = (EmailCodeSession) cestzamSession.getAuthSession();
        Assertions.assertEquals(EmailCodeSessionStatus.CODE_REQUEST, authSession.getStatus());
        EmailCodeSession.CodeRequest codeRequestSession = (EmailCodeSession.CodeRequest) authSession;
        String email = codeRequestSession.getEmail();
        System.out.println("""
                #######################################################################
                ################### WAITING FOR MAIL AT %s  ########################################
                #######################################################################
                """.formatted(email));

        do {
            Thread.sleep(2000);

            cestzamSession = authService.processAuthSession(cestzamSession);

            Assertions.assertNotNull(cestzamSession.getCookies());
            Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
            Assertions.assertNotNull(cestzamSession.getAuthSession());
            Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

            authSession = (EmailCodeSession) cestzamSession.getAuthSession();
            switch (authSession.getStatus()) {
                case CODE_REQUEST -> {
                    continue;
                }
                case AUTHENTICATED -> {
                    break;
                }
                case EXPIRED -> {
                    throw new AssertionError("Auth expired");
                }
                case ERRORED -> {
                    throw new AssertionError("Auth errored: %s".formatted(((EmailCodeSession.Errored) authSession).getReason()));
                }
            }
        } while (authSession.getStatus() != EmailCodeSessionStatus.AUTHENTICATED);

        EmailCodeSession.Authenticated authenticatedSessions = (EmailCodeSession.Authenticated) authSession;
        Assertions.assertNotNull(authenticatedSessions);
    }
}
