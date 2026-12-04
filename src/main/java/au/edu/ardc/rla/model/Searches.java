package au.edu.ardc.rla.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
public class Searches {
    List<Search> searches;

    public void addSearch(Search search) {
        this.searches.add(search);
    }
}
