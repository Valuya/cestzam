package be.valuya.cestzam.myminfin;

import be.valuya.cestzam.ConfigParam;
import be.valuya.cestzam.api.model.myminfin.mandate.MandateActivationRequest;
import be.valuya.cestzam.api.model.myminfin.mandate.MyMinfinMandate;
import be.valuya.cestzam.api.model.myminfin.mandate.MyminfinMandateSearch;
import be.valuya.cestzam.api.model.myminfin.mandate.MyminfinMandateType;
import be.valuya.cestzam.api.model.myminfin.session.CestzmMyminfinSession;
import be.valuya.cestzam.api.myminfin.MyminfinMandateResource;
import be.valuya.cestzam.api.util.ResultPage;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.client.request.CestzamRequestService;
import be.valuya.cestzam.converter.CestzamSessionConverter;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinCustomerRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.mandate.ApplicationMandate;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.myminfin.converter.MyminfinMandateConverter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.ServiceUnavailableException;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
@Path("/myminfin/mandate")
public class MyminfinMandateController implements MyminfinMandateResource {

    @Inject
    CestzamSession cestzamSession;
    @Inject
    CestzamSessionConverter cestzamSessionConverter;
    @Inject
    MyminfinCustomerRestClientService customerRestClientService;

    @Inject
    MyminfinMandateConverter myminfinMandateConverter;
    @Inject
    CestzamRequestService cestzamRequestService;
    @BeanParam
    ConfigParam configParam;

    @Override
    public ResultPage<MyMinfinMandate> listMandates(MyminfinMandateSearch mandateSearch) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        MyminfinMandateType mandateType = mandateSearch.getMandateType();

        try {
            List<ApplicationMandate> applicationMandates = this.listMandates(mandateType, cestzamSession);
            List<MyMinfinMandate> minfinMandateList = applicationMandates.stream()
                    .map(myminfinMandateConverter::toMyMinfinMandate)
                    .collect(Collectors.toList());
            ResultPage<MyMinfinMandate> resultPage = new ResultPage<>(minfinMandateList.size(), minfinMandateList);
            return resultPage;
        } catch (CestzamClientError cestzamClientError) {
            throw new ServiceUnavailableException(60L, cestzamClientError);
        }
    }


    @Override
    public CestzmMyminfinSession activateMandate(MandateActivationRequest mandateActivationRequest) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        MyMinfinMandate mandate = mandateActivationRequest.getMandate();
        ApplicationMandate applicationMandate = myminfinMandateConverter.toApplicationMandate(mandate);

        try {
            CestzamSession updatedContext = customerRestClientService.activateMandate(cestzamSession, applicationMandate);
            return cestzamSessionConverter.storeMyminfinSession(updatedContext);
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    @Override
    public CestzmMyminfinSession deactivateMandate() {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        try {
            CestzamSession updatedContext = customerRestClientService.deactivateMandate(cestzamSession);
            return cestzamSessionConverter.storeMyminfinSession(updatedContext);
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    private List<ApplicationMandate> listMandates(MyminfinMandateType mandateType, CestzamSession cestzamSession) throws CestzamClientError {
        return switch (mandateType) {
            case CITIZEN -> customerRestClientService.getCitizenMandates(cestzamSession);
            case ENTERPRISE -> customerRestClientService.getEnterpriseMandates(cestzamSession);
        };
    }

    @Override
    public void close() throws IOException {

    }
}
