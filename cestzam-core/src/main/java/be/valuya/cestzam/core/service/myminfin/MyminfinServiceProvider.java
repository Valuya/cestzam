package be.valuya.cestzam.core.service.myminfin;

import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.service.CestzamServiceProvider;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.UserData;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.openapitools.client.model.AlibabauthSite;

import java.util.Locale;
import java.util.Optional;

@ApplicationScoped
public class MyminfinServiceProvider implements CestzamServiceProvider {

    public static final String MYMINFIN = AlibabauthSite.MYMINFIN.name();

    @Inject
    MyminfinRestClientService restClientService;
    @Inject
    MyminfinCCFFService myminfinCCFFService;

    @Override
    public String getIdentifier() {
        return MYMINFIN;
    }

    @Override
    public CestzamSession initSession(CestzamSession session) {
        CestzamCookies cookies = session.getCookies();
        Locale locale = session.getLocale();
        MyminfinSession myminfinSession = new MyminfinSession(MyminfinSessionStatus.UNAUTHENTICATED);

        // TODO: Navigate to myminfin, click login

        return session.toBuilder()
                .serviceProviderSession(myminfinSession)
                .build();
    }

    public CestzamSession initSessionCapacity(CestzamSession session,
                                              String vatNumber) throws CestzamClientError {
        CestzamCookies cookies = session.getCookies();
        Locale locale = session.getLocale();
        MyminfinSession myminfinSession = session.getTypedServiceProviderSession(MyminfinSession.class);
        MyminfinSessionStatus status = myminfinSession.getStatus();
        if (status == MyminfinSessionStatus.UNAUTHENTICATED) {
            throw new CestzamClientError("Invalid session state");
        }

        CestzamSession updatedSession = myminfinCCFFService.handleCCFF(session, Optional.ofNullable(vatNumber));
        return updatedSession;
    }

    public UserData getUserData(CestzamSession session) throws CestzamClientError {
        CestzamCookies cookies = session.getCookies();
        Locale locale = session.getLocale();
        MyminfinSession myminfinSession = session.getTypedServiceProviderSession(MyminfinSession.class);

        UserData userData = restClientService.getUserData(cookies);
        return userData;
    }


}
