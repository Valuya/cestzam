package be.valuya.cestzam.health;

import be.valuya.cestzam.api.model.ServiceHealthCheck;
import be.valuya.cestzam.api.model.ServiceHealthCheckResponse;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.auth.CzamCitizenInfo;
import be.valuya.cestzam.core.service.myminfin.MyminfinServiceProvider;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinCustomerRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinDocumentsRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinUboRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinVatBalanceClientService;
import be.valuya.cestzam.core.service.myminfin.rest.UserData;
import be.valuya.cestzam.core.service.myminfin.rest.documents.DocumentProviderGroup;
import be.valuya.cestzam.core.service.myminfin.rest.documents.DocumentProvidersResponse;
import be.valuya.cestzam.core.service.myminfin.rest.mandate.ApplicationMandate;
import be.valuya.cestzam.core.service.myminfin.rest.ubo.CompaniesSearchRequest;
import be.valuya.cestzam.core.service.myminfin.rest.ubo.CompaniesSearchResults;
import be.valuya.cestzam.core.service.myminfin.rest.ubo.Company;
import be.valuya.cestzam.core.service.myminfin.rest.vatbalance.CurrentVatBalance;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.SessionStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ApplicationScoped
public class CestzamHealthService {

    public static final String MYMINFIN_SERVICE_NAME = "myminfin";

    @Inject
    @ConfigProperty(name = "cestzam.health.enabled", defaultValue = "false")
    Boolean healthChecksEnabled;

    @Inject
    @ConfigProperty(name = "cestzam.health.myminfin.enabled", defaultValue = "true")
    Boolean myminfinHealthChecksEnabled;

    @Inject
    @ConfigProperty(name = "cestzam.health.czam.tokensJson")
    Optional<String> czamTokensJson;

    @Inject
    @ConfigProperty(name = "cestzam.health.czam.user")
    Optional<String> czamUser;

    @Inject
    @ConfigProperty(name = "cestzam.health.czam.password")
    Optional<String> czamPassword;

    @Inject
    @ConfigProperty(name = "cestzam.health.myminfin.vatNumber")
    Optional<String> myminfinVatNumber;

    @Inject
    MyminfinDocumentsRestClientService myminfinDocumentsRestClientService;
    @Inject
    MyminfinCustomerRestClientService myminfinCustomerRestClientService;
    @Inject
    MyminfinRestClientService myminfinRestClientService;
    @Inject
    MyminfinVatBalanceClientService myminfinVatBalanceClientService;
    @Inject
    MyminfinUboRestClientService myminfinUboRestClientService;
    @Inject
    MyminfinServiceProvider myminfinServiceProvider;
    @Inject
    SessionStore sessionStore;

    public ServiceHealthCheckResponse checkMyminfinHealth() {
        if (!this.healthChecksEnabled) {
            return createHealthDisabledResponse(MYMINFIN_SERVICE_NAME);
        }
        if (!this.myminfinHealthChecksEnabled) {
            return createHealthDisabledResponse(MYMINFIN_SERVICE_NAME);
        }

        if (czamTokensJson.isEmpty()) {
            return createHealthErrorResponse(MYMINFIN_SERVICE_NAME, "No tokens provided for health checks");
        }
        if (czamUser.isEmpty()) {
            return createHealthErrorResponse(MYMINFIN_SERVICE_NAME, "No user provided for health checks");
        }
        if (czamPassword.isEmpty()) {
            return createHealthErrorResponse(MYMINFIN_SERVICE_NAME, "No password provided for health checks");
        }

        String login = czamUser.get();
        String password = czamPassword.get();
        Map<Integer, String> tokens = getTokensMapFromJson(czamTokensJson.get());

        CestzamSession session = sessionStore.createSession(Locale.FRANCE);
        CestzamSession myminfinSession = myminfinServiceProvider.initSession(session);

        ServiceHealthCheck czamUserCheck = checkMyminfinCzamUserInfo(myminfinSession);
        ServiceHealthCheck myminfinUserCheck = checkMyminfinUserInfo(myminfinSession);
        ServiceHealthCheck myminfinProvidersCheck = checkMyminfinProviders(myminfinSession);
        ServiceHealthCheck citizenMandatesCheck = checkMyminfinCitizenMandates(myminfinSession);
        ServiceHealthCheck enterpriseMandateCheck = checkMyminfinEnterpriseMandates(myminfinSession);
        ServiceHealthCheck vatBalanceCheck = checkMyminfinVatBalance(myminfinSession);
        ServiceHealthCheck uboCheck = checkUbo(myminfinSession);
        return createHealthCheckResponse(MYMINFIN_SERVICE_NAME, List.of(
                czamUserCheck, myminfinUserCheck, myminfinProvidersCheck, citizenMandatesCheck, enterpriseMandateCheck, vatBalanceCheck, uboCheck
        ));
    }


    private ServiceHealthCheck checkMyminfinCzamUserInfo(CestzamSession authenticatedMyminfinContext) {
        String checkName = "myminfin.czam.user";
        CzamCitizenInfo czamCitizenInfo = authenticatedMyminfinContext.getCzamCitizenInfo();
        String citizen = czamCitizenInfo.getFirstNames() + " " + czamCitizenInfo.getLastNames();
        ServiceHealthCheck userInfoCheck = new ServiceHealthCheck(checkName, true, citizen);
        return userInfoCheck;
    }


    private ServiceHealthCheck checkMyminfinUserInfo(CestzamSession authenticatedMyminfinContext) {
        String checkName = "myminfin.user";
        try {
            UserData userData = myminfinRestClientService.getUserData(authenticatedMyminfinContext.getCookies());
            String name = userData.getName();
            String visitorType = userData.getVisitorType();
            ServiceHealthCheck providersCheck = new ServiceHealthCheck(checkName, true, visitorType + " : " + name);
            return providersCheck;
        } catch (CestzamClientError cestzamClientError) {
            return createHealthCheckError(checkName, cestzamClientError);
        }
    }

    private ServiceHealthCheck checkMyminfinProviders(CestzamSession authenticatedMyminfinContext) {
        String checkName = "myminfin.document.providers";
        try {
            DocumentProvidersResponse providers = myminfinDocumentsRestClientService.getProviders(authenticatedMyminfinContext);
            String providerGroups = providers.getGroups().stream()
                    .map(DocumentProviderGroup::getLabel)
                    .collect(Collectors.joining(","));
            ServiceHealthCheck providersCheck = new ServiceHealthCheck(checkName, true, providerGroups);
            return providersCheck;
        } catch (CestzamClientError cestzamClientError) {
            return createHealthCheckError(checkName, cestzamClientError);
        }
    }


    private ServiceHealthCheck checkMyminfinCitizenMandates(CestzamSession authenticatedMyminfinContext) {
        String checkName = "myminfin.citizen.mandates";
        try {
            List<ApplicationMandate> citizenMandates = myminfinCustomerRestClientService.getCitizenMandates(authenticatedMyminfinContext);
            int citizenMandateCount = citizenMandates.size();
            ServiceHealthCheck citizenMandateCheck = new ServiceHealthCheck(checkName, true, "" + citizenMandateCount);
            return citizenMandateCheck;
        } catch (CestzamClientError cestzamClientError) {
            return createHealthCheckError(checkName, cestzamClientError);
        }
    }

    private ServiceHealthCheck checkMyminfinEnterpriseMandates(CestzamSession authenticatedMyminfinContext) {
        String checkName = "myminfin.enterprise.mandates";
        try {
            List<ApplicationMandate> enterpriseMandates = myminfinCustomerRestClientService.getEnterpriseMandates(authenticatedMyminfinContext);
            int entrepriseMandateCount = enterpriseMandates.size();
            ServiceHealthCheck entrepriseMandateCheck = new ServiceHealthCheck(checkName, true, "" + entrepriseMandateCount);
            return entrepriseMandateCheck;
        } catch (CestzamClientError cestzamClientError) {
            return createHealthCheckError(checkName, cestzamClientError);
        }
    }

    private ServiceHealthCheck checkMyminfinVatBalance(CestzamSession authenticatedMyminfinContext) {
        String checkName = "myminfin.vatBalance";
        try {
            CurrentVatBalance currentVatBalance = myminfinVatBalanceClientService.getCurrentVatBalance(authenticatedMyminfinContext);
            ServiceHealthCheck entrepriseMandateCheck = new ServiceHealthCheck(checkName, true, currentVatBalance.getCurrentPeriod() + " " + currentVatBalance.getCurrentDueAmount());
            return entrepriseMandateCheck;
        } catch (CestzamClientError cestzamClientError) {
            return createHealthCheckError(checkName, cestzamClientError);
        }
    }


    private ServiceHealthCheck checkUbo(CestzamSession authenticatedMyminfinContext) {
        String checkName = "myminfin.ubo";
        try {
            String appVersion = myminfinUboRestClientService.getApplicationVersion(authenticatedMyminfinContext.getCookies());

            CompaniesSearchRequest searchRequest = new CompaniesSearchRequest();
            searchRequest.setLanguage("fr");
            CompaniesSearchResults companiesSearchResults = myminfinUboRestClientService.getCompaniesSearchResults(authenticatedMyminfinContext.getCookies(), searchRequest);

            Company firstCompany = companiesSearchResults.getContent().stream()
                    .findFirst()
                    .orElse(null);
            String checkResult = "version: " + appVersion;
            if (firstCompany == null) {
                checkResult += " - no company";
            } else {
                checkResult += " - " + firstCompany.getIdentificationNumber() + " confirmed on " + firstCompany.getConfirmationDate();
            }
            ServiceHealthCheck ubcoCheck = new ServiceHealthCheck(checkName, true, checkResult);
            return ubcoCheck;
        } catch (CestzamClientError cestzamClientError) {
            return createHealthCheckError(checkName, cestzamClientError);
        }
    }

    private ServiceHealthCheck createHealthCheckError(String checkName, Exception error) {
        ServiceHealthCheck healthCheck = new ServiceHealthCheck(
                checkName, false, error.getMessage()
        );
        return healthCheck;
    }

    private ServiceHealthCheckResponse createHealthErrorResponse(String serviceName, String message) {
        ServiceHealthCheckResponse healthCheckResponse = new ServiceHealthCheckResponse(
                false, serviceName, message, new ArrayList<>()
        );
        return healthCheckResponse;
    }

    private ServiceHealthCheckResponse createHealthDisabledResponse(String serviceName) {
        ServiceHealthCheckResponse healthCheckResponse = new ServiceHealthCheckResponse(
                true, serviceName, "Health check disabled", new ArrayList<>()
        );
        return healthCheckResponse;
    }

    private ServiceHealthCheckResponse createHealthCheckResponse(String serviceName, List<ServiceHealthCheck> checks) {
        boolean allUp = checks.stream()
                .allMatch(ServiceHealthCheck::isUp);
        boolean empty = checks.isEmpty();
        boolean checkUp = allUp && !empty;

        ServiceHealthCheckResponse healthCheckResponse = new ServiceHealthCheckResponse(
                checkUp, serviceName, "", checks
        );
        return healthCheckResponse;
    }

    private Map<Integer, String> getTokensMapFromJson(String codeJson) {
        JsonReader reader = Json.createReader(new StringReader(codeJson));
        JsonObject tokenJson = reader.readObject();
        Map<Integer, String> tokenCodes = IntStream.range(1, 51)
                .mapToObj(Integer::toString)
                .filter(tokenJson::containsKey)
                .collect(Collectors.toMap(
                        Integer::parseInt,
                        tokenJson::getString
                ));
        return tokenCodes;
    }

}
