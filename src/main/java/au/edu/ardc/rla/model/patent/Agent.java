package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Data
public class Agent {
    @JsonProperty("extracted_name")
    @Field(type = FieldType.Object)
    private ExtractedName extractedName;

    @JsonProperty("extracted_address")
    @Field(type = FieldType.Text)
    private String extractedAddress;

    @JsonProperty("extracted_country")
    @Field(type = FieldType.Keyword)
    private String extractedCountry;

    @JsonProperty("sequence")
    @Field(type = FieldType.Integer)
    private int sequence;
}
