package au.edu.ardc.rla.model;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Grant {

    private String id;


    private String local_id;


    private String url;


    private String key;

    // grant specific


    private String title;


    private Integer start_year;


    private Integer end_year;


    private String funder;

}
