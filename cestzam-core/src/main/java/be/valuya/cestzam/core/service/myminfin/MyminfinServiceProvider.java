package be.valuya.cestzam.core.service.myminfin;

import be.valuya.cestzam.client.error.CestzamClientError;
import be.valuya.cestzam.client.myminfin.rest.MyminfinRestClientService;
import be.valuya.cestzam.client.myminfin.rest.UserData;
import be.valuya.cestzam.core.service.CestzamServiceProvider;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Locale;

@ApplicationScoped
public class MyminfinServiceProvider implements CestzamServiceProvider {

    public static final String MYMINFIN = "MYMINFIN";

    @Inject
    MyminfinRestClientService restClientService;

    @Override
    public String getIdentifier() {
        return MYMINFIN;
    }

    @Override
    public CestzamSession initSession(Locale locale) {
        CestzamCookies cookies = new CestzamCookies();
        MyminfinSession myminfinSession = new MyminfinSession(MyminfinSessionStatus.UNAUTHENTICATED);
        CestzamSession cestzamSession = new CestzamSession(cookies, locale, null, myminfinSession);

        // TODO: Navigate to myminfin, click login

        return cestzamSession;
    }

    public UserData getUserData(CestzamSession cestzamSession) throws CestzamClientError {
        CestzamCookies cookies = new CestzamCookies();
        // TODO: check session

        UserData userData = restClientService.getUserData(cookies);
        return userData;
    }
}
