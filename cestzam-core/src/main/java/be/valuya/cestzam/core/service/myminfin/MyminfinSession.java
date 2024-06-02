package be.valuya.cestzam.core.service.myminfin;

import be.valuya.cestzam.core.auth.CzamCitizenInfo;
import be.valuya.cestzam.core.service.ServiceProviderSession;
import lombok.Getter;

@Getter
public class MyminfinSession implements ServiceProviderSession {

    private CzamCitizenInfo czamCitizenInfo;
    private MyminfinSessionStatus status;

    public MyminfinSession(MyminfinSessionStatus status) {
        this.status = status;
    }

    @Override
    public String getIdentifier() {
        return MyminfinServiceProvider.MYMINFIN;
    }
}
