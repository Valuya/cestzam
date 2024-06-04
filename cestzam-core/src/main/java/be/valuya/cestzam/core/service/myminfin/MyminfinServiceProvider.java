package be.valuya.cestzam.core.service.myminfin;

import be.valuya.cestzam.core.auth.AuthSession;
import be.valuya.cestzam.core.auth.csam.CsamAuthSession;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.service.CestzamServiceProvider;
import be.valuya.cestzam.core.service.ServiceProviderSession;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.UserData;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class MyminfinServiceProvider implements CestzamServiceProvider {


    @Inject
    MyminfinRestClientService restClientService;
    @Inject
    MyminfinCCFFService myminfinCCFFService;

    @Override
    public Class<? extends ServiceProviderSession> getSessionType() {
        return MyminfinServiceProviderSession.class;
    }

    @Override
    public CestzamSession initSession(CestzamSession cestzamSession) {
        CestzamCookies cookies = cestzamSession.getCookies();
        Locale locale = cestzamSession.getLocale();

        return cestzamSession.toBuilder()
                .serviceProviderSession(new MyminfinServiceProviderSession.New(locale))
                .build();
    }

    @Override
    public CestzamSession handleAuthCompletion(CestzamSession cestzamSession) {
        CestzamCookies cookies = cestzamSession.getCookies();
        Locale locale = cestzamSession.getLocale();
        AuthSession authSession = cestzamSession.getAuthSession();
        boolean authenticated = authSession instanceof CsamAuthSession.Authenticated;

        if (authenticated) {
            return cestzamSession.toBuilder()
                    // FIXME
                    .serviceProviderSession(new MyminfinServiceProviderSession.CapacitySelect(locale, List.of(), List.of()))
                    .build();
        } else {
            return cestzamSession.toBuilder()
                    .serviceProviderSession(new MyminfinServiceProviderSession.Errored(locale, "Not authenticated"))
                    .build();
        }
    }

    @Override
    public CestzamSession processSession(CestzamSession cestzamSession, Map<String, String> parameters) throws CestzamClientError {
        MyminfinServiceProviderSession typedServiceProviderSession = cestzamSession.getTypedServiceProviderSession(MyminfinServiceProviderSession.class);
        return switch (typedServiceProviderSession) {
            case MyminfinServiceProviderSession.Authenticated authenticated -> cestzamSession;
            case MyminfinServiceProviderSession.CapacitySelect capacitySelect ->
                    handleCapacitySelect(cestzamSession, capacitySelect, parameters);
            case MyminfinServiceProviderSession.Errored errored -> cestzamSession;
            case MyminfinServiceProviderSession.New aNew -> cestzamSession;
        };
    }

    public CestzamSession handleCapacitySelect(CestzamSession cestzamSession, MyminfinServiceProviderSession.CapacitySelect capacitySelect,
                                               Map<String, String> parameters) throws CestzamClientError {
        String capacity = parameters.get(MyminfinServiceProviderSession.CapacitySelect.PARAMETERS_CAPACITY);
        String mandate = parameters.get(MyminfinServiceProviderSession.CapacitySelect.PARAMETER_MANDATE);
        CestzamSession updatedSession = myminfinCCFFService.handleCCFF(cestzamSession, Optional.ofNullable(mandate));
        return updatedSession;
    }

    public UserData getUserData(CestzamSession session) throws CestzamClientError {
        CestzamCookies cookies = session.getCookies();
        Locale locale = session.getLocale();
        MyminfinServiceProviderSession myminfinServiceProviderSession = session.getTypedServiceProviderSession(MyminfinServiceProviderSession.class);

        UserData userData = restClientService.getUserData(cookies);
        return userData;
    }


}
