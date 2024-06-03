package be.valuya.cestzam.core.session.cookie;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CestzamCookies {
    private List<SimpleHttpCookie> cookiesList = new ArrayList<>();
}
