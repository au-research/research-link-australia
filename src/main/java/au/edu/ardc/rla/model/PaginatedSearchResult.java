package au.edu.ardc.rla.model;


import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class PaginatedSearchResult {

    public List<SearchResult> searchResults;
    public Pageable pageable;
    public boolean last;
    public boolean first;
    public boolean empty;
    public long totalElements;
    public long totalPages;
    public long numberOfElements;
    public long size;
    public long number;
    public String searchText;
}
