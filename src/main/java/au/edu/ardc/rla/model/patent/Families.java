package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
@JsonIgnoreProperties({"extended_family"})
public class Families {
    @JsonProperty("simple_family")
    @Field(type = FieldType.Object)
    private SimpleFamily simpleFamily;

    @JsonProperty("extended_family")
    @Field(type = FieldType.Object)
    private ExtendedFamily extendedFamily;
}
