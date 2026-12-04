package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@NoArgsConstructor
@ToString(callSuper = true)
@Setter
@Getter
public class SimplifiedGrantDocument extends NestedGrantDocument {
    private Summary summary;
    private List<String> researcherIds;
    private List<String> organisationIds;
}
