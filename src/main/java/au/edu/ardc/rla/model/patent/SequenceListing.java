package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class SequenceListing {
    @JsonProperty("sequence_types")
    @Field(type = FieldType.Text)
    private List<String> sequenceTypes;

    @JsonProperty("length_buckets")
    @Field(type = FieldType.Text)
    private List<String> lengthBuckets;

    @JsonProperty("count")
    @Field(type = FieldType.Integer)
    private int count;

    @JsonProperty("organisms")
    @Field(type = FieldType.Object)
    private List<Organisms> organisms;
}
