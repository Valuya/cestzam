package be.valuya.cestzam.core.service.myminfin;

import be.valuya.cestzam.client.CestzamClientService;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import be.valuya.cestzam.client.debug.CestzamDebugService;
import be.valuya.cestzam.client.error.CestzamClientError;
import be.valuya.cestzam.client.myminfin.CestzamAuthenticatedMyminfinContext;
import be.valuya.cestzam.client.myminfin.rest.MyminfinRestClientService;
import be.valuya.cestzam.client.request.CestzamRequestService;
import be.valuya.cestzam.client.response.CestzamResponseService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class MyminfinClientService {

    private static final String MYMINFIN_HOST = "eservices.minfin.fgov.be";
    private static final String MYMINFIN_ORIGIN = "https://" + MYMINFIN_HOST;
    private static final String FEDIAM_MYMINFIN_ORIGIN = "https://fediam.minfin.fgov.be";

    @Inject
    private CestzamClientService cestzamClientService;
    @Inject
    private CestzamDebugService cestzamDebugService;
    @Inject
    private CestzamRequestService cestzamRequestService;
    @Inject
    private CestzamResponseService cestzamResponseService;
    @Inject
    private MyminfinRestClientService restClientService;

    private CestzamAuthenticatedMyminfinContext handleCCFF(HttpClient client, HttpResponse<String> loginResponse, Optional<String> requestedVatNumberOptional) throws CestzamClientError {
        String dom = loginResponse.body();
        List<String> vatNumbers = cestzamResponseService.listAttributesInDom(dom, "select[name=delegation] > option", "value")
                .stream()
                .map(optionValue -> optionValue.replaceAll("^KBO-", ""))
                .collect(Collectors.toList());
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

        String debugTag = cestzamDebugService.createFlowDebugTag("myminfin", "completeLogin", "CCFF", vatNumber);
        Map<String, String> formParam = Map.of("delegation", "KBO-" + vatNumber);
        HttpResponse<String> ccffResponse = cestzamRequestService.postFormUrlEncodedAcceptHtml(debugTag, client, formParam, MYMINFIN_ORIGIN, formAction);
        cestzamResponseService.assertSuccessStatusCode(ccffResponse);

        CestzamCookies cestzamCookies = cestzamClientService.extractCookies(client);
        return new CestzamAuthenticatedMyminfinContext(cestzamCookies, null);//FIXME
    }

    private boolean isCCCFLocation(URI responseUri) {
        String host = responseUri.getHost();
        String path = responseUri.getPath();
        boolean ccffPath = path.startsWith("/CCFF_Authentication");
        return host.equalsIgnoreCase(MYMINFIN_HOST) && ccffPath;
    }


}
