package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
public class Classification {
    @JsonProperty("symbol")
    @Field(type = FieldType.Keyword)
    private String symbol;

    @JsonProperty("classification_symbol_position")
    @Field(type = FieldType.Keyword)
    private String classificationSymbolPosition;

    @JsonProperty("classification_value")
    @Field(type = FieldType.Keyword)
    private String classificationValue;
}
