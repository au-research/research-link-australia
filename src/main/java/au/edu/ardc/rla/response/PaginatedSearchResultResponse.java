package au.edu.ardc.rla.response;

import au.edu.ardc.rla.model.SearchResult;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaginatedSearchResultResponse extends PaginatedResponse {

    @JsonProperty("docs")
    public List<SearchResult> searchResults;

    @JsonProperty("numFound")
    public int numFound;

}
