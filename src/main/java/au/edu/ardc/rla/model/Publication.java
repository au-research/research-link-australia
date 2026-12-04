package au.edu.ardc.rla.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Publication {


    private String id;


    private String local_id;


    private String url;


    private String key;

    // publication specific


    private String title;


    private Integer publication_year;


    private String doi;

    // @Field(type = FieldType.Keyword)
    // private String authors_list;


    private String publisher;

    private String abstract_str;

}
