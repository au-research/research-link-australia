package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
public class PrimaryExaminer {
    @JsonProperty("extracted_name")
    @Field(type = FieldType.Object)
    private ExtractedName extractedName;

    @JsonProperty("department")
    @Field(type = FieldType.Text)
    private String department;
}
