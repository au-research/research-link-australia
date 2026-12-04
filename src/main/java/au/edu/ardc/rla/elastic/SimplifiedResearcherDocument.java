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
public class SimplifiedResearcherDocument extends NestedResearcherDocument {
    private Summary summary;
    private List<PublicationDocument> publications;
    private List<String> currentOrganisationName;
    private List<String> grantIds;
    private List<String> organisationIds;
}
