package be.valuya.cestzam.myminfin;

import be.valuya.cestzam.ConfigParam;
import be.valuya.cestzam.api.model.myminfin.vatbalance.MyminfinCurrentVatBalance;
import be.valuya.cestzam.api.myminfin.MyMininVatBalanceResource;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.client.request.CestzamRequestService;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinVatBalanceClientService;
import be.valuya.cestzam.core.service.myminfin.rest.vatbalance.CurrentVatBalance;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.myminfin.converter.MyminfinVatBalanceConverter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.ServiceUnavailableException;

import java.io.IOException;
import java.util.Optional;

@ApplicationScoped
@Path("/myminfin/vatbalance")
public class MyMinfinVatBalanceController implements MyMininVatBalanceResource {

    @Inject
    CestzamSession cestzamSession;
    @Inject
    MyminfinVatBalanceClientService myminfinVatBalanceClientService;
    @Inject
    MyminfinVatBalanceConverter myminfinVatBalanceConverter;
    @Inject
    CestzamRequestService cestzamRequestService;
    @BeanParam
    ConfigParam configParam;


    @Override
    public MyminfinCurrentVatBalance getCurrentVatBalance() {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        try {
            CurrentVatBalance currentVatBalance = myminfinVatBalanceClientService.getCurrentVatBalance(cestzamSession);
            return myminfinVatBalanceConverter.toMyminfinCurrentVatBalance(currentVatBalance);
        } catch (CestzamClientError cestzamClientError) {
            throw new ServiceUnavailableException(60L, cestzamClientError);
        }
    }

    @Override
    public void close() throws IOException {

    }

}
