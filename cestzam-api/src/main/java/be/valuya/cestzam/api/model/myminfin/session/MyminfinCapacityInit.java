package be.valuya.cestzam.api.model.myminfin.session;

import be.valuya.cestzam.api.model.Capacity;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MyminfinCapacityInit {

    @NotNull
    private Capacity capacity;
    @NotNull
    private String mandate;

}
