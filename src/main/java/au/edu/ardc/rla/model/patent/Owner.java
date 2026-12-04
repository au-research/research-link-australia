package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;

@Data
public class Owner {
    @JsonProperty("extracted_name")
    @Field(type = FieldType.Object)
    private ExtractedName extractedName;

    @JsonProperty("extracted_address")
    @Field(type = FieldType.Text)
    private String extractedAddress;

    @JsonProperty("extracted_country")
    @Field(type = FieldType.Keyword)
    private String extractedCountry;

    @JsonProperty("execution_date")
    // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Field(type = FieldType.Date)
    private Date executionDate;

    @JsonProperty("recorded_date")
    // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Field(type = FieldType.Date)
    private Date recordedDate;
}
