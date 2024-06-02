package be.valuya.cestzam.api.model.myminfin.document;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MyminfinDocument {
    private LocalDate documentDate;
    private Integer documentYear;
    private List<String> documentGroups;
    private MyminfinDocumentKey documentKey;
    private String documentTitle;
    private String status;
    private String typeTechnicalId;
}
