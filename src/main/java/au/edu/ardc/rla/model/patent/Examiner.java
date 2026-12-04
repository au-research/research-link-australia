package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
public class Examiner {
    @JsonProperty("primary_examiner")
    @Field(type = FieldType.Object)
    private PrimaryExaminer primaryExaminer;

    @JsonProperty("assistant_examiner")
    @Field(type = FieldType.Object)
    private AssistantExaminer assistantExaminer;
}
