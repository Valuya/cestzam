package be.valuya.cestzam.api.model.myminfin.session;

import be.valuya.cestzam.api.model.Capacity;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public final class CestzmMyminfinSession {

    private String sessionId;



    private Boolean capacityRequired;
    private List<Capacity> availableCapacities;
    private Capacity capacity;

    private Boolean mandateRequired;
    private List<String> availableMandates;
    private String mandate;

}
