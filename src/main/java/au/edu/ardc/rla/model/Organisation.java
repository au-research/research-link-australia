package au.edu.ardc.rla.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Organisation {

    private String id;

    private String local_id;

    private String url;

    private String key;

    // organisation specific

    private String name;

    private String country;

    private String address;

    private String doi;
}
