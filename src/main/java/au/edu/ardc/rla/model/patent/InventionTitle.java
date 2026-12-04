package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
public class InventionTitle {
    @JsonProperty("text")
    @Field(type = FieldType.Text)
    private String text;

    @JsonProperty("lang")
    @Field(type = FieldType.Keyword)
    private String lang;
}
