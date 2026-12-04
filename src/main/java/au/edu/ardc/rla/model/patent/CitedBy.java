package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class CitedBy {
    @JsonProperty("patents")
    @Field(type = FieldType.Object)
    private List<Patent> patents;

    @JsonProperty("patent_count")
    @Field(type = FieldType.Keyword)
    private String patentCount;
}
