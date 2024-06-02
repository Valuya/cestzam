package be.valuya.cestzam.myminfin;

import be.valuya.cestzam.CestzamWsSessionService;
import be.valuya.cestzam.ConfigParam;
import be.valuya.cestzam.api.model.ServiceHealthCheckResponse;
import be.valuya.cestzam.api.myminfin.MyminfinHealthResource;
import be.valuya.cestzam.client.request.CestzamRequestService;
import be.valuya.cestzam.health.CestzamHealthService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Path;

import java.io.IOException;
import java.util.Optional;

@ApplicationScoped
@Path("/myminfin/health")
public class MyminfinHealthController implements MyminfinHealthResource {

    @Inject
    CestzamHealthService healthService;
    @Inject
    CestzamRequestService cestzamRequestService;
    @BeanParam
    ConfigParam configParam;

    @Override
    public ServiceHealthCheckResponse checkHealth() {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        ServiceHealthCheckResponse healthCheckResponse = healthService.checkMyminfinHealth();
        return healthCheckResponse;
    }

    @Override
    public void close() throws IOException {

    }
}
