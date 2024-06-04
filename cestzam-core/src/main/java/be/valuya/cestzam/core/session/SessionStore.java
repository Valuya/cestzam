package be.valuya.cestzam.core.session;

import be.valuya.cestzam.core.auth.csam.CsamAuthSession;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.BaseUnits;
import io.quarkus.scheduler.Scheduled;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAmount;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class SessionStore {

    @Inject
    MeterRegistry registry;

    private static final TemporalAmount DEFAULT_SESSION_TIMEOUT = Duration.of(10, ChronoUnit.MINUTES);
    private final Map<String, CestzamSession> sessionsMap = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        Gauge.builder("be.valuya.cestzam.sessions", sessionsMap, Map::size)
                .baseUnit(BaseUnits.OBJECTS) // optional
                .description("In memory session cache...") // optional
//                .tags("", "value") // optional
                .register(registry);
    }

    public CestzamSession createSession(Locale locale) {
        CestzamCookies cookies = new CestzamCookies();
        CestzamSession session = CestzamSession.builder()
                .id(UUID.randomUUID().toString())
                .cookies(cookies)
                .locale(locale)
                .expireTIme(Instant.now().plus(DEFAULT_SESSION_TIMEOUT))
                .authSession(new CsamAuthSession.New())
                .build();
        return session;
    }

    public Optional<CestzamSession> getSession(String id) {
        return Optional.ofNullable(sessionsMap.get(id));
    }


    public void storeSession(String id, CestzamSession session) {
        sessionsMap.put(id, session);
    }

    @Scheduled(every = "5m")
    public void prune() {
        sessionsMap.entrySet()
                .removeIf(SessionStore::checkShouldBePruned);
    }


    private static boolean checkShouldBePruned(Map.Entry<String, CestzamSession> entry) {
        CestzamSession value = entry.getValue();
        if (value == null || value.getExpireTIme() == null) {
            return true;
        }

        return Instant.now().isAfter(value.getExpireTIme());
    }
}
