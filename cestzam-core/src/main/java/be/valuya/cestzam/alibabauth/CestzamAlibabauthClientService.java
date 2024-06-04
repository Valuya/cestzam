package be.valuya.cestzam.alibabauth;

import be.valuya.alibabauth.ApiClient;
import be.valuya.alibabauth.ApiException;
import be.valuya.alibabauth.client.AuthResourceApi;
import be.valuya.cestzam.core.auth.csam.CsamAuthSession;
import be.valuya.cestzam.core.auth.emailcode.EmailCodeSession;
import be.valuya.cestzam.core.auth.itsme.ItsmeAuthSession;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.error.CestzamServerError;
import be.valuya.cestzam.core.service.ServiceProviderSession;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.openapitools.client.model.AlibabauthSite;
import org.openapitools.client.model.PokaYoke;
import org.openapitools.client.model.SimpleHttpCookie;
import org.openapitools.client.model.StepResultPokaYoke;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@ApplicationScoped
public class CestzamAlibabauthClientService {

    @Inject
    CestzamAlibabauthClientConfig clientConfig;

    private ApiClient client;
    private AuthResourceApi authResourceApi;

    @PostConstruct

    public void init() {
        client = new ApiClient();
        client.setBasePath(clientConfig.uri());
        authResourceApi = new AuthResourceApi(client);
    }

    public CestzamSession startItsmeFlow(CestzamSession cestzamSession, String phoneNumber) throws CestzamClientError {
        ServiceProviderSession serviceProviderSession = cestzamSession.getServiceProviderSession();
        if (serviceProviderSession == null) {
            throw new CestzamClientError("No service session");
        }
        AlibabauthSite site = getSite(serviceProviderSession);
        try {
            StepResultPokaYoke stepResultPokaYoke = authResourceApi.authSiteSiteItsmePhoneNumberGet(phoneNumber, site);
            PokaYoke pokaYoke = stepResultPokaYoke.getResult();
            String sessionUuid = stepResultPokaYoke.getSessionId();
            Instant expireTime = Instant.now().plus(3, ChronoUnit.MINUTES);

            ItsmeAuthSession.PokaYokaChallengeRequest udpatedSessoin = new ItsmeAuthSession.PokaYokaChallengeRequest(pokaYoke.getImageUri().toASCIIString(), expireTime);

            return cestzamSession.toBuilder()
                    .alibabauthId(sessionUuid)
                    .authSession(udpatedSessoin)
                    .build();
        } catch (ApiException e) {
            ItsmeAuthSession.Errored erroredSession = new ItsmeAuthSession.Errored(e.getCode() + " " + e.getMessage());
            return cestzamSession.toBuilder()
                    .authSession(erroredSession)
                    .build();
        }
    }

    public CestzamSession waitItsmeFlowCompletion(CestzamSession cestzamSession) throws CestzamClientError {
        ServiceProviderSession serviceProviderSession = cestzamSession.getServiceProviderSession();
        if (serviceProviderSession == null) {
            throw new CestzamClientError("No service session");
        }

        String alibabauthId = cestzamSession.getAlibabauthId();
        try {
            List<SimpleHttpCookie> udpatedCookies = authResourceApi.authSesssionSessionIdItsmeResultGet(alibabauthId);
            Instant expireTime = Instant.now().plus(30, ChronoUnit.MINUTES);
            CsamAuthSession.Authenticated udpatedSessoin = new CsamAuthSession.Authenticated(expireTime);

            List<be.valuya.cestzam.core.session.cookie.SimpleHttpCookie> updatedCOokieList = udpatedCookies.stream()
                    .map(otherCookie -> new be.valuya.cestzam.core.session.cookie.SimpleHttpCookie(
                            otherCookie.getName(), otherCookie.getValue(),
                            otherCookie.getDomain(), otherCookie.getPath(),
                            otherCookie.getHttpOnly(), otherCookie.getSecure(),
                            otherCookie.getVersion()
                    ))
                    .toList();

            return cestzamSession.toBuilder()
                    .authSession(udpatedSessoin)
                    .cookies(new CestzamCookies(updatedCOokieList))
                    .build();
        } catch (ApiException e) {
            ItsmeAuthSession.Errored erroredSession = new ItsmeAuthSession.Errored(e.getCode() + " " + e.getMessage());
            return cestzamSession.toBuilder()
                    .authSession(erroredSession)
                    .build();
        }
    }

    public CestzamSession startEmailFlow(CestzamSession cestzamSession,
                                         String username, String password,
                                         String email) throws CestzamClientError {
        ServiceProviderSession serviceProviderSession = cestzamSession.getServiceProviderSession();
        if (serviceProviderSession == null) {
            throw new CestzamClientError("No service session");
        }
        AlibabauthSite site = getSite(serviceProviderSession);
        try {
            String sessionId = authResourceApi.authSiteSiteEmailUsernamePasswordGet(password, site, username);
            Instant expireTime = Instant.now().plus(5, ChronoUnit.MINUTES);

            EmailCodeSession.CodeRequest updatedAuthSession = new EmailCodeSession.CodeRequest(expireTime, email);
            return cestzamSession.toBuilder()
                    .alibabauthId(sessionId)
                    .authSession(updatedAuthSession)
                    .build();
        } catch (ApiException e) {
            EmailCodeSession.Errored erroredSession = new EmailCodeSession.Errored(e.getCode() + " " + e.getMessage());
            return cestzamSession.toBuilder()
                    .authSession(erroredSession)
                    .build();
        }
    }

    public CestzamSession submitEmailFlowCode(CestzamSession cestzamSession, String code) throws CestzamClientError {
        ServiceProviderSession serviceProviderSession = cestzamSession.getServiceProviderSession();
        if (serviceProviderSession == null) {
            throw new CestzamClientError("No service session");
        }

        String alibabauthId = cestzamSession.getAlibabauthId();
        try {
            List<SimpleHttpCookie> udpatedCookies = authResourceApi.authSesssionSessionIdEmailResultPut(alibabauthId, code);
            Instant expireTime = Instant.now().plus(30, ChronoUnit.MINUTES);
            CsamAuthSession.Authenticated udpatedSessoin = new CsamAuthSession.Authenticated(expireTime);

            List<be.valuya.cestzam.core.session.cookie.SimpleHttpCookie> updatedCOokieList = udpatedCookies.stream()
                    .map(otherCookie -> new be.valuya.cestzam.core.session.cookie.SimpleHttpCookie(
                            otherCookie.getName(), otherCookie.getValue(),
                            otherCookie.getDomain(), otherCookie.getPath(),
                            otherCookie.getHttpOnly(), otherCookie.getSecure(),
                            otherCookie.getVersion()
                    ))
                    .toList();

            return cestzamSession.toBuilder()
                    .authSession(udpatedSessoin)
                    .cookies(new CestzamCookies(updatedCOokieList))
                    .build();
        } catch (ApiException e) {
            EmailCodeSession.Errored erroredSession = new EmailCodeSession.Errored(e.getCode() + " " + e.getMessage());
            return cestzamSession.toBuilder()
                    .authSession(erroredSession)
                    .build();
        }
    }

    public CestzamSession waitEmailFlowCompletion(CestzamSession cestzamSession) throws CestzamClientError {
        ServiceProviderSession serviceProviderSession = cestzamSession.getServiceProviderSession();
        if (serviceProviderSession == null) {
            throw new CestzamClientError("No service session");
        }
        throw new CestzamServerError("No implemented");
    }

    private AlibabauthSite getSite(ServiceProviderSession serviceProviderSession) {
//        return AlibabauthSite.MYPENSION;
        return AlibabauthSite.valueOf(serviceProviderSession.getAlibabauthSiteName());
    }
}
