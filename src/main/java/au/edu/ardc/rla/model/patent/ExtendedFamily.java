package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class ExtendedFamily {
    @JsonProperty("members")
    @Field(type = FieldType.Object)
    private List<Member> members;

    @JsonProperty("size")
    @Field(type = FieldType.Integer)
    private int size;
}
