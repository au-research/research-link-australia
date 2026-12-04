package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class NplCit {
    @JsonProperty("lens_id")
    @Field(type = FieldType.Keyword)
    private String lensId;

    @JsonProperty("text")
    @Field(type = FieldType.Text)
    private String text;

    @JsonProperty("external_ids")
    @Field(type = FieldType.Text)
    private List<String> externalIds;
}
