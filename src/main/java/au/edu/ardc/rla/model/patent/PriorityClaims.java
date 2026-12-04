package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
public class PriorityClaims {
    @JsonProperty("claims")
    @Field(type = FieldType.Object)
    private List<Claim> claims;

    @JsonProperty("earliest_claim")
    @Field(type = FieldType.Object)
    private EarliestClaim earliestClaim;
}
