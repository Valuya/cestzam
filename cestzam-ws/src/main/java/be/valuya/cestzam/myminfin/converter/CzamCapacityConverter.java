package be.valuya.cestzam.myminfin.converter;

import be.valuya.cestzam.api.model.Capacity;
import be.valuya.cestzam.core.auth.CzamCapacity;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CzamCapacityConverter {

    public CzamCapacity toCzamCapcity(Capacity capacity) {
        switch (capacity) {
            case CITIZEN:
                return CzamCapacity.CITIZEN;
            case ENTERPRISE:
                return CzamCapacity.ENTERPRISE;
            default:
                throw new IllegalArgumentException(capacity.name());
        }
    }

    public Capacity toCapacity(CzamCapacity capacity) {
        switch (capacity) {
            case CITIZEN:
                return Capacity.CITIZEN;
            case ENTERPRISE:
                return Capacity.ENTERPRISE;
            default:
                throw new IllegalArgumentException(capacity.name());
        }
    }
}
