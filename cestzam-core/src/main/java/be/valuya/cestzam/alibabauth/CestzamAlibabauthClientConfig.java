package be.valuya.cestzam.alibabauth;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithName;

@ConfigMapping(prefix = "be.valuya.cestzam.client.alibabauth")
public interface CestzamAlibabauthClientConfig {

    @WithName("uri")
    String uri();


}
