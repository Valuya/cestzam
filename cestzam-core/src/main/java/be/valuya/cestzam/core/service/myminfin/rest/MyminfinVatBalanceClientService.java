package be.valuya.cestzam.core.service.myminfin.rest;

import be.valuya.cestzam.client.CestzamClientService;
import be.valuya.cestzam.client.debug.CestzamDebugService;
import be.valuya.cestzam.client.error.CestzamClientError;
import be.valuya.cestzam.client.request.CestzamRequestService;
import be.valuya.cestzam.client.response.CestzamResponseService;
import be.valuya.cestzam.core.service.myminfin.MyminfinSession;
import be.valuya.cestzam.core.service.myminfin.rest.vatbalance.CurrentVatBalance;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;

@ApplicationScoped
public class MyminfinVatBalanceClientService {

    private static final String REST_URL = "https://eservices.minfin.fgov.be/myminfin-rest/vatbalance";

    @Inject
    CestzamClientService cestzamClientService;
    @Inject
    CestzamDebugService cestzamDebugService;
    @Inject
    CestzamRequestService cestzamRequestService;
    @Inject
    CestzamResponseService cestzamResponseService;

    public CurrentVatBalance getCurrentVatBalance(CestzamSession myminfinContext) throws CestzamClientError {
        CestzamCookies cookies = myminfinContext.getCookies();
        HttpClient client = cestzamClientService.createNoRedirectClient(cookies);
        String debugTag = cestzamDebugService.createFlowDebugTag("minminfin-rest", "vatbalance", "current");

        HttpResponse<String> userDataResponse = cestzamRequestService.getJson(debugTag, client, REST_URL, "current");
        cestzamResponseService.assertSuccessStatusCode(userDataResponse);
        CurrentVatBalance parsedResponse = cestzamResponseService.parseJson(userDataResponse, CurrentVatBalance.class);
        return parsedResponse;
    }

}
