package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
public class Organisms {
    @JsonProperty("tax_id")
    @Field(type = FieldType.Integer)
    private int taxID;

    @JsonProperty("name")
    @Field(type = FieldType.Text)
    private String name;
}
