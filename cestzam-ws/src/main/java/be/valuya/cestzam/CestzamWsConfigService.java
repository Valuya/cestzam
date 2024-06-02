package be.valuya.cestzam;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

@RequestScoped
public class CestzamWsConfigService {

    @Context
    UriInfo uriInfo;

    @Produces
    public ConfigParam getConfigParams() {
        MultivaluedMap<String, String> queryParameters = uriInfo.getQueryParameters();

        List<String> languageParams = queryParameters.get("language");
        List<String> timeoutParams = queryParameters.get("timeout");
        ConfigParam configParam = new ConfigParam();

        languageParams.stream()
                .findFirst()
                .ifPresent(configParam::setLanguage);
        timeoutParams.stream()
                .findFirst()
                .map(Long::parseUnsignedLong)
                .ifPresent(configParam::setTimeout);
        return configParam;
    }
}
