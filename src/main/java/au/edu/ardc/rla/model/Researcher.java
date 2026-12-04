package au.edu.ardc.rla.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
public class Researcher {

    private String id;

    private String local_id;

    private String url;

    private String key;

    // researcher specific

    private String full_name;

    private String first_name;

    private String last_name;

    private String orcid;

    private List<Publication> publications;

    private List<Grant> grants;

    private List<Organisation> organisations;
}

