package be.valuya.cestzam.core.service;

import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class CestzamServiceProviderService {

    @Inject
    Instance<CestzamServiceProvider> serviceProviders;
    private Map<Class<? extends ServiceProviderSession>, CestzamServiceProvider> serviceProviderMap;

    @PostConstruct
    public void init() {
        serviceProviderMap = serviceProviders.stream()
                .collect(Collectors.toMap(
                        CestzamServiceProvider::getSessionType,
                        session -> session
                ));
    }


    public CestzamSession processAuthSessionCompletion(CestzamSession cestzamSession) throws CestzamClientError {

        ServiceProviderSession serviceProviderSession = cestzamSession.getServiceProviderSession();
        Class<? extends ServiceProviderSession> sessionType = serviceProviderMap.keySet()
                .stream().filter(type -> type.isAssignableFrom(serviceProviderSession.getClass()))
                .findAny()
                .orElseThrow(() -> new CestzamClientError("No service provider handling %s".formatted(serviceProviderSession.getClass())));
        CestzamServiceProvider cestzamServiceProvider = serviceProviderMap.get(sessionType);

        return cestzamServiceProvider.handleAuthCompletion(cestzamSession);
    }

    public CestzamSession processSession(CestzamSession cestzamSession, Map<String, String> parameters) throws CestzamClientError {
        ServiceProviderSession serviceProviderSession = cestzamSession.getServiceProviderSession();
        Class<? extends ServiceProviderSession> sessionType = serviceProviderMap.keySet()
                .stream().filter(type -> type.isAssignableFrom(serviceProviderSession.getClass()))
                .findAny()
                .orElseThrow(() -> new CestzamClientError("No service provider handling %s".formatted(serviceProviderSession.getClass())));
        CestzamServiceProvider cestzamServiceProvider = serviceProviderMap.get(sessionType);

        return cestzamServiceProvider.processSession(cestzamSession, parameters);
    }

}
