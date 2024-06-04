package be.valuya.cestzam.core.service.myminfin;

import be.valuya.cestzam.core.service.ServiceProviderSession;
import lombok.Getter;
import org.openapitools.client.model.AlibabauthSite;

import java.util.List;
import java.util.Locale;

@Getter
public abstract sealed class MyminfinServiceProviderSession implements ServiceProviderSession
        permits
        MyminfinServiceProviderSession.New,
        MyminfinServiceProviderSession.Authenticated,
        MyminfinServiceProviderSession.CapacitySelect,
        MyminfinServiceProviderSession.Errored {

    @Getter
    private final boolean completed;
    @Getter
    private final Locale locale;

    public MyminfinServiceProviderSession(boolean completed, Locale locale) {
        this.completed = completed;
        this.locale = locale;
    }

    @Override
    public String getAlibabauthSiteName() {
        return AlibabauthSite.MYMINFIN.name();
    }

    public static final class New extends MyminfinServiceProviderSession {

        public New(Locale locale) {
            super(false, locale);
        }
    }

    public static final class CapacitySelect extends MyminfinServiceProviderSession {
        public static final String PARAMETERS_CAPACITY = "capacity";
        public static final String PARAMETER_MANDATE = "mandate";

        @Getter
        private final List<String> availableCapacities;
        @Getter
        private final List<String> availableMandates;


        public CapacitySelect(Locale locale, List<String> availableCapacities, List<String> availableMandates) {
            super(false, locale);
            this.availableCapacities = availableCapacities;
            this.availableMandates = availableMandates;
        }
    }


    public static final class Authenticated extends MyminfinServiceProviderSession {

        public Authenticated(Locale locale) {
            super(true, locale);
        }
    }


    public static final class Errored extends MyminfinServiceProviderSession {
        @Getter
        private String reason;

        public Errored(Locale locale, String reason) {
            super(false, locale);
            this.reason = reason;
        }
    }

}
