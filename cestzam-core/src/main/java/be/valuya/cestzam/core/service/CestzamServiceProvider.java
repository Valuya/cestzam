package be.valuya.cestzam.core.service;

import be.valuya.cestzam.core.session.CestzamSession;

import java.util.Locale;

public interface CestzamServiceProvider {

    String getIdentifier();

    CestzamSession initSession(Locale locale);


}
