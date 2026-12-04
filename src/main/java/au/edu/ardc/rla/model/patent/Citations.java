package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class Citations {
    @JsonProperty("patcit")
    @Field(type = FieldType.Object)
    private PatCit patCit;

    @JsonProperty("sequence")
    @Field(type = FieldType.Integer)
    private int sequence;

    @JsonProperty("cited_phase")
    @Field(type = FieldType.Text)
    private String citedPhase;

    @JsonProperty("category")
    @Field(type = FieldType.Text)
    private List<String> category;

    @JsonProperty("nplcit")
    @Field(type = FieldType.Object)
    private NplCit nplCit;
}
