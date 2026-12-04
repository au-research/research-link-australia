package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class OrganisationSearchResponse {
    private long totalResults;
    private int currentPage;
    private int from;
    private int size;
    private List<SimplifiedOrganisationDocument> results;
}
