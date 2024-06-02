package be.valuya.cestzam.api.model.myminfin.ubo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UboDocument {

    private Long id;
    // 000
    private String name;
    private String type;
    private Boolean removed;
    private Long size;
    private String dueDate;
    private String controlDocumentType;

    private UboDocumentType documentType;

}
