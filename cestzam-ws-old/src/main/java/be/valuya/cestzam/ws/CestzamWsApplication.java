package be.valuya.cestzam.ws;

import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

@ApplicationPath("/")
@PermitAll
public class CestzamWsApplication extends Application {
}
