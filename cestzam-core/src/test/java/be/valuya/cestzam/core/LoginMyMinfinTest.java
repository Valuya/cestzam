package be.valuya.cestzam.core;

import be.valuya.cestzam.core.auth.CestzamAuthService;
import be.valuya.cestzam.core.auth.csam.CsamAuthSession;
import be.valuya.cestzam.core.auth.emailcode.EmailCodeSession;
import be.valuya.cestzam.core.auth.itsme.ItsmeAuthSession;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.error.CestzamServerError;
import be.valuya.cestzam.core.service.myminfin.MyminfinServiceProvider;
import be.valuya.cestzam.core.service.myminfin.MyminfinServiceProviderSession;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinVatBalanceClientService;
import be.valuya.cestzam.core.service.myminfin.rest.vatbalance.CurrentVatBalance;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.SessionStore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Map;

@QuarkusTest
public class LoginMyMinfinTest {

    @Inject
    SessionStore sessionStore;
    @Inject
    MyminfinServiceProvider myminfinServiceProvider;
    @Inject
    MyminfinVatBalanceClientService vatBalanceClientService;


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
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.myminfin.capacity", defaultValue = "a")
    String testMyminfinCapcity;
    @Inject
    @ConfigProperty(name = "be.valuya.cestzam.test.myminfin.mandate", defaultValue = "a")
    String testMyminfinMandate;


    @Test
    @Disabled
    public void testItsmeAuth() throws CestzamServerError, CestzamClientError, InterruptedException, JsonProcessingException {
        // Init blank session
        CestzamSession cestzamSession = sessionStore.createSession(Locale.FRANCE);
        // Init browser session from myminfin
        cestzamSession = myminfinServiceProvider.initSession(cestzamSession);

        // Assert session state = CSAM auth waiting for method select
        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        MyminfinServiceProviderSession myminfinServiceProviderSession = cestzamSession.getTypedServiceProviderSession(MyminfinServiceProviderSession.class);
        Assertions.assertInstanceOf(MyminfinServiceProviderSession.New.class, myminfinServiceProviderSession);

        CsamAuthSession csamAuthSession = cestzamSession.getTypedAuthSession(CsamAuthSession.class);
        // FIXME
//        Assertions.assertInstanceOf(CsamAuthSession.MethodSelect.class, csamAuthSession);
        Assertions.assertInstanceOf(CsamAuthSession.New.class, csamAuthSession);

        // Init new ITSME auth session, and process to next step by submitting phone number
        ItsmeAuthSession itsmeAuthSession = new ItsmeAuthSession.New();
        cestzamSession = cestzamSession.toBuilder()
                .authSession(itsmeAuthSession)
                .serviceProviderSession(myminfinServiceProviderSession)
                .build();
        cestzamSession = authService.processAuthSession(cestzamSession, Map.of(
                ItsmeAuthSession.New.PARAM_PHONE_NUMBER, testItsmePhoneNumber
        ));

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());
        itsmeAuthSession = cestzamSession.getTypedAuthSession(ItsmeAuthSession.class);
        Assertions.assertInstanceOf(ItsmeAuthSession.PokaYokaChallengeRequest.class, itsmeAuthSession);

        ItsmeAuthSession.PokaYokaChallengeRequest pokaYokaChallengeRequest = (ItsmeAuthSession.PokaYokaChallengeRequest) itsmeAuthSession;
        String pokaYokaImageUrl = pokaYokaChallengeRequest.getPokaYokaImageUrl();
        System.out.println("""
                #######################################################################
                ################### POKYA YOKA ########################################
                ########        %s         
                #######################################################################
                """.formatted(pokaYokaImageUrl));

        // Wait itsme completion
        cestzamSession = authService.processAuthSession(cestzamSession, Map.of(
                ItsmeAuthSession.PokaYokaChallengeRequest.PARAM_WAIT_COMPLETION, "true"
        ));

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        // Auth session is CSAM session at step AUTHENTICATED
        csamAuthSession = cestzamSession.getTypedAuthSession(CsamAuthSession.class);
        Assertions.assertInstanceOf(CsamAuthSession.Authenticated.class, csamAuthSession);

        myminfinServiceProviderSession = cestzamSession.getTypedServiceProviderSession(MyminfinServiceProviderSession.class);
        Assertions.assertInstanceOf(MyminfinServiceProviderSession.CapacitySelect.class, myminfinServiceProviderSession);

        cestzamSession = myminfinServiceProvider.processSession(cestzamSession, Map.of(
                MyminfinServiceProviderSession.CapacitySelect.PARAMETERS_CAPACITY, testMyminfinCapcity,
                MyminfinServiceProviderSession.CapacitySelect.PARAMETER_MANDATE, testMyminfinMandate
        ));
        myminfinServiceProviderSession = cestzamSession.getTypedServiceProviderSession(MyminfinServiceProviderSession.class);
        Assertions.assertInstanceOf(MyminfinServiceProviderSession.Authenticated.class, myminfinServiceProviderSession);

        CurrentVatBalance currentVatBalance = vatBalanceClientService.getCurrentVatBalance(cestzamSession);
        String vatString = new ObjectMapper().writer().writeValueAsString(currentVatBalance);
        System.out.println(vatString);
        Assertions.assertNotNull(currentVatBalance.getCurrentDueAmount());
    }

    @Test
    @Disabled
    public void testEmailCodeAuth() throws CestzamServerError, CestzamClientError, InterruptedException, JsonProcessingException {
        CestzamSession cestzamSession = sessionStore.createSession(Locale.FRANCE);
        cestzamSession = myminfinServiceProvider.initSession(cestzamSession);

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        MyminfinServiceProviderSession myminfinServiceProviderSession = cestzamSession.getTypedServiceProviderSession(MyminfinServiceProviderSession.class);
        Assertions.assertInstanceOf(MyminfinServiceProviderSession.New.class, myminfinServiceProviderSession);
        CsamAuthSession csamAuthSession = cestzamSession.getTypedAuthSession(CsamAuthSession.class);
        Assertions.assertInstanceOf(CsamAuthSession.MethodSelect.class, csamAuthSession);

        EmailCodeSession authSession = new EmailCodeSession.New(testEmaiLCodeEmail);
        cestzamSession = cestzamSession.toBuilder()
                .authSession(authSession)
                .serviceProviderSession(myminfinServiceProviderSession)
                .build();
        cestzamSession = authService.processAuthSession(cestzamSession, Map.of(
                EmailCodeSession.New.PARAM_USERNAME, testEmaiLCodeUsername,
                EmailCodeSession.New.PARAM_PASSWORD, testEmaiLCodePassword
        ));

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

        cestzamSession = authService.processAuthSession(cestzamSession, Map.of(
                EmailCodeSession.CodeRequest.PARAM_WAIT_COMPLETION, "true"
        ));

        Assertions.assertNotNull(cestzamSession.getCookies());
        Assertions.assertEquals(Locale.FRANCE, cestzamSession.getLocale());
        Assertions.assertNotNull(cestzamSession.getAuthSession());
        Assertions.assertNotNull(cestzamSession.getServiceProviderSession());

        // Auth session is CSAM session at step AUTHENTICATED
        csamAuthSession = cestzamSession.getTypedAuthSession(CsamAuthSession.class);
        Assertions.assertInstanceOf(CsamAuthSession.Authenticated.class, csamAuthSession);


        CurrentVatBalance currentVatBalance = vatBalanceClientService.getCurrentVatBalance(cestzamSession);
        String vatString = new ObjectMapper().writer().writeValueAsString(currentVatBalance);
        System.out.println(vatString);
        Assertions.assertNotNull(currentVatBalance.getCurrentDueAmount());

    }
}
