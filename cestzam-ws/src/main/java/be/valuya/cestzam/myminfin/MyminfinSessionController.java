package be.valuya.cestzam.myminfin;

import be.valuya.cestzam.api.model.myminfin.session.CestzmMyminfinSession;
import be.valuya.cestzam.api.model.myminfin.session.MyminfinCapacityInit;
import be.valuya.cestzam.api.myminfin.MyminfinSessionResource;
import be.valuya.cestzam.converter.CestzamSessionConverter;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.service.myminfin.MyminfinServiceProvider;
import be.valuya.cestzam.core.service.myminfin.MyminfinServiceProviderSession;
import be.valuya.cestzam.core.session.CestzamSession;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Path;

import java.io.IOException;
import java.util.Map;

@RequestScoped
@Path("/myminfin/session")
public class MyminfinSessionController implements MyminfinSessionResource {

    @Inject
    CestzamSession cestzamSession;
    @Inject
    CestzamSessionConverter cestzamSessionConverter;
    @Inject
    MyminfinServiceProvider myminfinServiceProvider;


    @Override
    public CestzmMyminfinSession startSession() {
        CestzamSession updatedSession = myminfinServiceProvider.initSession(cestzamSession);

        return cestzamSessionConverter.storeMyminfinSession(updatedSession);
    }


    @Override
    public CestzmMyminfinSession setSessionCapacity(String sessionId, MyminfinCapacityInit capacityInit) {
        try {
            MyminfinServiceProviderSession.CapacitySelect capacitySelect = cestzamSession.getTypedServiceProviderSession(MyminfinServiceProviderSession.CapacitySelect.class);
            CestzamSession updatedSession = myminfinServiceProvider.handleCapacitySelect(cestzamSession, capacitySelect,
                    Map.of(
                            MyminfinServiceProviderSession.CapacitySelect.PARAMETERS_CAPACITY, capacityInit.getCapacity().name(),
                            MyminfinServiceProviderSession.CapacitySelect.PARAMETER_MANDATE, capacityInit.getMandate()
                    ));
            return cestzamSessionConverter.storeMyminfinSession(updatedSession);
        } catch (CestzamClientError e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public void close() throws IOException {

    }
}
