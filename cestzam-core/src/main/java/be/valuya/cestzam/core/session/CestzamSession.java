package be.valuya.cestzam.core.session;

import be.valuya.cestzam.core.auth.AuthSession;
import be.valuya.cestzam.core.service.ServiceProviderSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import lombok.Builder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

@Getter
@Builder(toBuilder = true)
public class CestzamSession {

    @NotNull
    private final CestzamCookies cookies;

    private final Locale locale;
    private final AuthSession authSession;
    private final ServiceProviderSession serviceProviderSession;

    public CestzamSession(@NotNull CestzamCookies cookies, Locale locale) {
        this.cookies = cookies;
        this.locale = locale;
        this.authSession = null;
        this.serviceProviderSession = null;
    }

    public CestzamSession(@NotNull CestzamCookies cookies, Locale locale, AuthSession authSession) {
        this.cookies = cookies;
        this.locale = locale;
        this.authSession = authSession;
        this.serviceProviderSession = null;
    }

    public CestzamSession(@NotNull CestzamCookies cookies, Locale locale, AuthSession authSession, ServiceProviderSession serviceProviderSession) {
        this.cookies = cookies;
        this.locale = locale;
        this.authSession = authSession;
        this.serviceProviderSession = serviceProviderSession;
    }
}
