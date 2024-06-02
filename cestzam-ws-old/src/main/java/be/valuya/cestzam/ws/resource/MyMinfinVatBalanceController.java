package be.valuya.cestzam.ws.resource;

import be.valuya.cestzam.api.service.myminfin.AuthenticatedMyminfinContext;
import be.valuya.cestzam.api.myminfin.MyMininVatBalanceResource;
import be.valuya.cestzam.api.model.myminfin.vatbalance.MyminfinCurrentVatBalance;
import be.valuya.cestzam.api.myminfin.myminfin.vatbalance.MyminfinVatBalanceSearch;
import be.valuya.cestzam.client.error.CestzamClientError;
import be.valuya.cestzam.client.myminfin.CestzamAuthenticatedMyminfinContext;
import be.valuya.cestzam.client.myminfin.rest.MyminfinVatBalanceClientService;
import be.valuya.cestzam.client.myminfin.rest.documents.DocumentProvidersResponse;
import be.valuya.cestzam.client.myminfin.rest.vatbalance.CurrentVatBalance;
import be.valuya.cestzam.client.request.CestzamRequestService;
import be.valuya.cestzam.ws.converter.CestzamConverterService;
import be.valuya.cestzam.ws.converter.MyminfinVatBalanceConverter;
import be.valuya.cestzam.ws.util.ConfigParam;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.ServiceUnavailableException;
import jakarta.ws.rs.core.Context;
import java.io.IOException;
import java.util.Optional;

@ApplicationScoped
public class MyMinfinVatBalanceController implements MyMininVatBalanceResource {

    @Inject
    private MyminfinVatBalanceClientService myminfinVatBalanceClientService;
    @Inject
    private CestzamConverterService cestzamConverterService;
    @Inject
    private MyminfinVatBalanceConverter myminfinVatBalanceConverter;
    @Context
    private HttpServletResponse servletResponse;
    @Inject
    private CestzamRequestService cestzamRequestService;
    @BeanParam
    private ConfigParam configParam;


    @Override
    public MyminfinCurrentVatBalance getCurrentVatBalance(MyminfinVatBalanceSearch vatBalanceSearch) {
        AuthenticatedMyminfinContext myminfinContext = vatBalanceSearch.getMyminfinContext();
        CestzamAuthenticatedMyminfinContext authenticatedMyminfinContext = cestzamConverterService.getAuthenticatedMyminfinContext(myminfinContext);
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        try {
            CurrentVatBalance currentVatBalance = myminfinVatBalanceClientService.getCurrentVatBalance(authenticatedMyminfinContext);
            return myminfinVatBalanceConverter.toMyminfinCurrentVatBalance(currentVatBalance);
        } catch (CestzamClientError cestzamClientError) {
            throw new ServiceUnavailableException(60L, cestzamClientError);
        }
    }

    @Override
    public void close() throws IOException {

    }

}
