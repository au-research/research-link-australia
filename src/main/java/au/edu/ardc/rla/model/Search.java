package au.edu.ardc.rla.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Search {

    String queryTitle;
    String searchText;
    List<String> fq;
    long numFound;
    String firstSaved;
    String lastUpdated;
    long numLastUpdated;

}
