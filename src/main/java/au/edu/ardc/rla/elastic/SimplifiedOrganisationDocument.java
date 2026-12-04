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
public class SimplifiedOrganisationDocument extends NestedOrganisationDocument {
    private Summary summary;
    private List<String> researcherIds;
    private List<String> grantIds;
    private List<String> organisationIds;
    private List<RegistryObjectDocument> instruments;
}
