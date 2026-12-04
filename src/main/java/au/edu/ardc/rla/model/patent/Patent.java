package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
public class Patent {
    @JsonProperty("document_id")
    @Field(type = FieldType.Object)
    private DocumentId documentId;

    @JsonProperty("lens_id")
    @Field(type = FieldType.Keyword)
    private String lensId;
}
