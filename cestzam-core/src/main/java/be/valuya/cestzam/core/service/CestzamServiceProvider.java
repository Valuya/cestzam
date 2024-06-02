package be.valuya.cestzam.core.service;

import be.valuya.cestzam.core.session.CestzamSession;

public interface CestzamServiceProvider {

    String getIdentifier();

    CestzamSession initSession(CestzamSession cestzamSession);

}
