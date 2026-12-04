package au.edu.ardc.rla.elastic;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.GeoPointField;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import javax.persistence.Id;
import java.util.Date;
import java.util.List;

@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class BaseDocument {

// Neo4j unique identifiers

    @Id
    @Field(type = FieldType.Keyword)
    private String id;

    @Field(type = FieldType.Keyword)
    private Long nodeId;

    @Field(type = FieldType.Keyword, index = false, store = true)
    private String url;

    @Field(type = FieldType.Text, fielddata=true)
    private List<String> urls;

    @Field(type = FieldType.Keyword)
    private String key;

    @Field(type = FieldType.Date)
    private Date indexedDate;

    @Field(type = FieldType.Date)
    private Date lastUpdated;

    @Field(type = FieldType.Keyword)
    private String source;

//  Neo4j label to elastic type
    @Field(type = FieldType.Text)
    private List<String> type;

// optional qualifier to the parent document if it's a Nested document

    @Field(type = FieldType.Keyword)
    private String status;

    @Field(type = FieldType.Text)
    private String parentRelationshipType;

// temporal Information
    @Field(type = FieldType.Boolean)
    private boolean current;

    @Field(type = FieldType.Date)
    private Date startDate;

    @Field(type = FieldType.Date)
    private Date endDate;

// Spatial Information

    @Field(type = FieldType.Text)
    private String address;

    @Field(type = FieldType.Text, fielddata=true)
    private List<String> countries;

    @Field(type = FieldType.Text, fielddata=true)
    private List<String> countryCodes;

    @Field(type = FieldType.Text, fielddata=true)
    private List<String> cities;

    @Field(type = FieldType.Text, fielddata=true)
    private List<String> stateCodes;

    @Field(type = FieldType.Text, fielddata=true)
    private List<String> suburbs;

    @Field(type = FieldType.Text, fielddata=true)
    private List<String> states;


    // geo information

    @GeoPointField
    private GeoPoint location;

    @GeoPointField
    private List<GeoPoint> locations;

}
