package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class Claims {
    @JsonProperty("claims")
    @Field(type = FieldType.Object)
    private List<ClaimText> claims;

    @JsonProperty("lang")
    @Field(type = FieldType.Keyword)
    private String lang;
}
