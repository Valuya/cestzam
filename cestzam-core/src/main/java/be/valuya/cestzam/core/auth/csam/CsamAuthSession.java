package be.valuya.cestzam.core.auth.csam;

import be.valuya.cestzam.core.auth.AuthSession;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

public abstract sealed class CsamAuthSession implements AuthSession
        permits
        CsamAuthSession.New,
        CsamAuthSession.MethodSelect,
        CsamAuthSession.CapacitySelect,
        CsamAuthSession.Authenticated,
        CsamAuthSession.Errored {


    public static final class New extends CsamAuthSession {

    }

    public static final class MethodSelect extends CsamAuthSession {

        @Getter
        private final List<String> availableMethods;

        public MethodSelect(List<String> availableMethods) {
            this.availableMethods = availableMethods;
        }
    }


    public static final class CapacitySelect extends CsamAuthSession {

        public static final String PARAMETERS_CAPACITY = "capacity";
        public static final String PARAMETER_MANDATE = "mandate";

        @Getter
        private final List<String> availableCapacities;
        @Getter
        private final List<String> availableMandates;

        public CapacitySelect(List<String> availableCapacities, List<String> availableMandates) {
            this.availableCapacities = availableCapacities;
            this.availableMandates = availableMandates;
        }
    }


    public static final class Authenticated extends CsamAuthSession {

        @Getter
        private final Instant expireTime;

        public Authenticated(Instant expireTime) {
            this.expireTime = expireTime;
        }
    }


    public static final class Errored extends CsamAuthSession {
        @Getter
        private String reason;

        public Errored(String reason) {
            this.reason = reason;
        }
    }


}
