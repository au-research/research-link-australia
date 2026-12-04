package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class ReferencesCited {
    @JsonProperty("citations")
    @Field(type = FieldType.Object)
    private List<Citations> citations;

    @JsonProperty("npl_resolved_count")
    @Field(type = FieldType.Integer)
    private int nplResolvedCount;

    @JsonProperty("npl_count")
    @Field(type = FieldType.Integer)
    private int nplCount;

    @JsonProperty("patent_count")
    @Field(type = FieldType.Integer)
    private int patentCount;
}
