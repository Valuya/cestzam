package be.valuya.cestzam.core.session;

import be.valuya.cestzam.core.auth.AuthSession;
import be.valuya.cestzam.core.auth.CzamCitizenInfo;
import be.valuya.cestzam.core.service.ServiceProviderSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import lombok.Builder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.Locale;

@Getter
@Builder(toBuilder = true)
public class CestzamSession {

    @NotNull
    private final String id;

    @NotNull
    private final CestzamCookies cookies;
    @NotNull
    private final Locale locale;
    @NotNull
    private final Instant expireTIme;

    private final String alibabauthId;
    private final CzamCitizenInfo czamCitizenInfo;
    private final AuthSession authSession;
    private final ServiceProviderSession serviceProviderSession;

    public <AS extends AuthSession> AS getTypedAuthSession(Class<AS> sessionType) {
        if (authSession == null) {
            return null;
        }
        if (sessionType.isInstance(authSession)) {
            return sessionType.cast(authSession);
        } else {
            throw new IllegalArgumentException("Auth session is of type %s".formatted(authSession.getClass()));
        }
    }

    public <STS extends ServiceProviderSession> STS getTypedServiceProviderSession(Class<STS> sessionType) {
        if (serviceProviderSession == null) {
            return null;
        }
        if (sessionType.isInstance(serviceProviderSession)) {
            return sessionType.cast(serviceProviderSession);
        } else {
            throw new IllegalArgumentException("Service provider session is of type %s".formatted(serviceProviderSession.getClass()));
        }
    }
}
