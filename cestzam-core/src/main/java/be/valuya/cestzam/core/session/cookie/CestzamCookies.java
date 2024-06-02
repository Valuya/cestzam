package be.valuya.cestzam.core.session.cookie;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CestzamCookies {
    private List<SimpleHttpCookie> cookiesList = new ArrayList<>();
}
