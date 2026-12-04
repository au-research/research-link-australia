package au.edu.ardc.rla.elastic;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class ResearcherSearchResponse {
    private long totalResults;
    private int currentPage;
    private int from;
    private int size;
    private List<SimplifiedResearcherDocument> results;
}
