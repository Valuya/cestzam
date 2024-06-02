package be.valuya.cestzam.api.model.myminfin.document;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MyminfinDocumentProvider {
    private List<MyminfinDocumentGroup> groupList;
    private String value;
}
