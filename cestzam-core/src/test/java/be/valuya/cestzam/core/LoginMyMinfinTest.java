package be.valuya.cestzam.core;

import be.valuya.cestzam.core.auth.CestzamAuthService;
import be.valuya.cestzam.core.auth.emailcode.EmailCodeSession;
import be.valuya.cestzam.core.auth.itsme.ItsmeAuthSession;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.error.CestzamServerError;
import be.valuya.cestzam.core.service.myminfin.MyminfinServiceProvider;
import be.valuya.cestzam.core.service.myminfin.MyminfinSession;
import be.valuya.cestzam.core.service.myminfin.MyminfinSessionStatus;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.SessionStore;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Locale;

@QuarkusTest
public class LoginMyMinfinTest {

    @Inject
    SessionStore sessionStore;
    @Inject
    MyminfinServiceProvider myminfinServiceProvider;


    @Inject
    CestzamAuthService authService;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.itsme.phoneNumber", defaultValue = "a")
    String testItsmePhoneNumber;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.emailcode.username", defaultValue = "a")
    String testEmaiLCodeUsername;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.emailcode.password", defaultValue = "a")
    String testEmaiLCodePassword;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.emailcode.email", defaultValue = "a")
    String testEmaiLCodeEmail;


    @Test
    @Disabled
    public void testItsmeAuth() throws CestzamServerError, CestzamClientError, InterruptedException {
        CestzamSession cestzamSession = sessionStore.createSession(Locale.FRANCE);
        cestzamSession = myminfinServiceProvider.initSession(cestzamSession);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        MyminfinSession myminfinSession = cestzamSession.getTypedServiceProviderSession(MyminfinSession.class);
        MyminfinSessionStatus myminfinSessionStatus = myminfinSession.getStatus();
        Assertions.assertEquals(MyminfinSessionStatus.UNAUTHENTICATED, myminfinSessionStatus);

        ItsmeAuthSession authSession = new ItsmeAuthSession.New(testItsmePhoneNumber);
        cestzamSession = cestzamSession.toBuilder()
                .authSession(authSession)
                .serviceProviderSession(myminfinSession)
                .build();
        cestzamSession = authService.processAuthSession(cestzamSession);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        authSession = cestzamSession.getTypedAuthSession(ItsmeAuthSession.class);
        Assertions.assertInstanceOf(ItsmeAuthSession.PokaYokaChallengeRequest.class, authSession);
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

            authSession = cestzamSession.getTypedAuthSession(ItsmeAuthSession.class);
            boolean shouldContinue = switch (authSession) {
                case ItsmeAuthSession.PokaYokaChallengeRequest _1 -> true;
                case ItsmeAuthSession.Authenticated _2 -> false;

                case ItsmeAuthSession.Expired _3 -> {
                    throw new AssertionError("Auth expired");
                }
                case ItsmeAuthSession.Errored _4 -> {
                    throw new AssertionError("Auth errored: %s".formatted(((ItsmeAuthSession.Errored) authSession).getReason()));
                }
                case ItsmeAuthSession.New aNew -> {
                    throw new AssertionError("Invalid session state");
                }
            };

            if (!shouldContinue) {
                break;
            }
        } while (!(authSession instanceof ItsmeAuthSession.Authenticated));

        ItsmeAuthSession.Authenticated authenticatedSessions = (ItsmeAuthSession.Authenticated) authSession;
        Assertions.assertNotNull(authenticatedSessions);
    }

    @Test
    @Disabled
    public void testEmailCodeAuth() throws CestzamServerError, CestzamClientError, InterruptedException {
        CestzamSession cestzamSession = sessionStore.createSession(Locale.FRANCE);
        cestzamSession = myminfinServiceProvider.initSession(cestzamSession);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        MyminfinSession myminfinSession = cestzamSession.getTypedServiceProviderSession(MyminfinSession.class);
        MyminfinSessionStatus myminfinSessionStatus = myminfinSession.getStatus();
        Assertions.assertEquals(MyminfinSessionStatus.UNAUTHENTICATED, myminfinSessionStatus);

        EmailCodeSession authSession = new EmailCodeSession.New(testEmaiLCodeUsername, testEmaiLCodePassword, testEmaiLCodeEmail);
        cestzamSession = cestzamSession.toBuilder()
                .authSession(authSession)
                .serviceProviderSession(myminfinSession)
                .build();
        cestzamSession = authService.processAuthSession(cestzamSession);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        authSession = (EmailCodeSession) cestzamSession.getAuthSession();
        Assertions.assertInstanceOf(EmailCodeSession.CodeRequest.class, authSession);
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

            authSession = cestzamSession.getTypedAuthSession(EmailCodeSession.class);
            boolean shouldContinue = switch (authSession) {
                case EmailCodeSession.CodeRequest _1 -> true;
                case EmailCodeSession.Authenticated _2 -> false;
                case EmailCodeSession.Expired _3 -> {
                    throw new AssertionError("Auth expired");
                }
                case EmailCodeSession.Errored _4 -> {
                    throw new AssertionError("Auth errored: %s".formatted(((EmailCodeSession.Errored) authSession).getReason()));
                }
                case EmailCodeSession.New aNew -> {
                    throw new AssertionError("Invalid session state");
                }
                case EmailCodeSession.CodeResponse codeResponse -> {
                    throw new AssertionError("Invalid session state");
                }
            };
            if (!shouldContinue) {
                break;
            }
        } while (!(authSession instanceof EmailCodeSession.Authenticated));


        EmailCodeSession.Authenticated authenticatedSessions = (EmailCodeSession.Authenticated) authSession;
        Assertions.assertNotNull(authenticatedSessions);
    }
}
