package be.valuya.cestzam.core.service.myminfin;

import be.valuya.cestzam.core.auth.AuthSession;
import be.valuya.cestzam.core.client.CestzamClientService;
import be.valuya.cestzam.core.client.debug.CestzamDebugService;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.client.request.CestzamRequestService;
import be.valuya.cestzam.core.client.response.CestzamResponseService;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class MyminfinCCFFService {

    private static final String MYMINFIN_HOST = "eservices.minfin.fgov.be";
    private static final String MYMINFIN_ORIGIN = "https://" + MYMINFIN_HOST;
    private static final String FEDIAM_MYMINFIN_ORIGIN = "https://fediam.minfin.fgov.be";

    @Inject
    CestzamClientService cestzamClientService;
    @Inject
    CestzamDebugService cestzamDebugService;
    @Inject
    CestzamRequestService cestzamRequestService;
    @Inject
    CestzamResponseService cestzamResponseService;

    public CestzamSession handleCCFF(CestzamSession cestzamSession,
                                     Optional<String> requestedVatNumberOptional) throws CestzamClientError {
        String debugTag = cestzamDebugService.createFlowDebugTag("myminfin", "completeLogin", "CCFF");
        CestzamCookies cookies = cestzamSession.getCookies();
        Locale locale = cestzamSession.getLocale();
        HttpClient client = cestzamClientService.createNoRedirectClient(cookies);

        HttpResponse<String> loginResponse = cestzamRequestService.getHtml(debugTag, client, MYMINFIN_ORIGIN);

        String dom = loginResponse.body();
        List<String> vatNumbers = cestzamResponseService.listAttributesInDom(dom, "select[name=delegation] > option", "value")
                .stream()
                .map(optionValue -> optionValue.replaceAll("^KBO-", ""))
                .toList();
        String formAction = cestzamResponseService.searchAttributeInDom(dom, "form[name=enterpriseSelectionForm]", "action")
                .orElseThrow(() -> new CestzamClientError("No form action in the CCFF page"));
        if (vatNumbers.isEmpty()) {
            throw new CestzamClientError("Unexpected CCFF form content: no vat number select options");
        }
        String vatNumber = requestedVatNumberOptional
                .orElseGet(() -> vatNumbers.get(0));
        if (!vatNumbers.contains(vatNumber)) {
            throw new CestzamClientError("Requested vat number " + vatNumber + " not present in the select options");
        }

        debugTag = cestzamDebugService.createFlowDebugTag("myminfin", "completeLogin", "CCFF", vatNumber);

        Map<String, String> formParam = Map.of("delegation", "KBO-" + vatNumber);
        HttpResponse<String> ccffResponse = cestzamRequestService.postFormUrlEncodedAcceptHtml(debugTag, client, formParam, MYMINFIN_ORIGIN, formAction);
        cestzamResponseService.assertSuccessStatusCode(ccffResponse);

        CestzamCookies updatedCookies = cestzamClientService.extractCookies(client);
        return cestzamSession.<AuthSession, MyminfinServiceProviderSession>builder()
                .cookies(updatedCookies)
                .serviceProviderSession(new MyminfinServiceProviderSession.Authenticated(locale))
                .build();
    }

    private boolean isCCCFLocation(URI responseUri) {
        String host = responseUri.getHost();
        String path = responseUri.getPath();
        boolean ccffPath = path.startsWith("/CCFF_Authentication");
        return host.equalsIgnoreCase(MYMINFIN_HOST) && ccffPath;
    }


}
