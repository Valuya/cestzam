package be.valuya.cestzam.api.model.myminfin.mandate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MyminfinMandateSearch {
    @NotNull
    private MyminfinMandateType mandateType;
}
