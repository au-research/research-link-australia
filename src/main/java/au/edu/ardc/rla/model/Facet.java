package au.edu.ardc.rla.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class Facet {
    private String title;
    private String fieldValue;

    public Facet(String propContent){
        String[] facetContent = propContent.split(":");
        this.fieldValue = facetContent[1];
        this.title = facetContent[0];
    }
}
