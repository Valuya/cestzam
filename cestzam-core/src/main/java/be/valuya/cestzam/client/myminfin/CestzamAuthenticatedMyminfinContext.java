package be.valuya.cestzam.client.myminfin;

import be.valuya.cestzam.core.auth.CzamCitizenInfo;
import be.valuya.cestzam.core.session.cookie.CestzamCookies;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CestzamAuthenticatedMyminfinContext {
    private CestzamCookies cookies;
    private CzamCitizenInfo czamCitizenInfo;
}
