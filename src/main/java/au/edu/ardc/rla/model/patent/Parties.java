package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class Parties {
    @JsonProperty("applicants")
    @Field(type = FieldType.Object)
    private List<Applicant> applicants;

    @JsonProperty("inventors")
    @Field(type = FieldType.Object)
    private List<Inventor> inventors;

    @JsonProperty("agents")
    @Field(type = FieldType.Object)
    private List<Agent> agents;

    @JsonProperty("owners_all")
    @Field(type = FieldType.Object)
    private List<Owner> ownersAll;

    @JsonProperty("examiners")
    @Field(type = FieldType.Object)
    private Examiner examiners;
}
