package be.valuya.cestzam.api.model.myminfin.session;

import be.valuya.cestzam.api.model.Capacity;
import be.valuya.cestzam.api.model.CestzamSession;

import java.util.List;

public final class MyminfinSession extends CestzamSession {

    private Boolean capacityRequired;
    private List<Capacity> availableCapacities;
    private Capacity capacity;

    private Boolean mandateRequired;
    private List<String> availableMandates;
    private String mandate;

}
