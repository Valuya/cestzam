package be.valuya.cestzam.api.model.myminfin.ubo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UboCompanySearch {

    private String identificationNumber;
    private String name;

    private Integer page;
    private Integer limit;
}
