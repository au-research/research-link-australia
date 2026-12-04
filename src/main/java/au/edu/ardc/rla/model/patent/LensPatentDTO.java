package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;
import java.util.List;

@Data
@JsonIgnoreProperties({
        "total",
        "max_score",
        "results"
})
public class LensPatentDTO {
    @JsonProperty("lens_id")
    @Field(type = FieldType.Keyword)
    private String lensId;

    @JsonProperty("jurisdiction")
    @Field(type = FieldType.Keyword)
    private String jurisdiction;

    @JsonProperty("doc_number")
    @Field(type = FieldType.Keyword)
    private String docNumber;

    @JsonProperty("kind")
    @Field(type = FieldType.Keyword)
    private String kind;

    @JsonProperty("date_published")
    // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Field(type = FieldType.Date)
    private Date datePublished;

    @JsonProperty("doc_key")
    @Field(type = FieldType.Keyword)
    private String docKey;

    @JsonProperty("docdb_id")
    @Field(type = FieldType.Long)
    private Long docdbId;

    @JsonProperty("lang")
    @Field(type = FieldType.Keyword)
    private String lang;

    @JsonProperty("publication_type")
    @Field(type = FieldType.Keyword)
    private String publicationType;

    @JsonProperty("biblio")
    @Field(type = FieldType.Object)
    private Biblio biblio;

    @JsonProperty("abstract")
    @Field(type = FieldType.Object)
    private List<Abstract> abstracts;

    @JsonProperty("description")
    @Field(type = FieldType.Object)
    private Description description;

    @JsonProperty("families")
    @Field(type = FieldType.Object)
    private Families families;

    @JsonProperty("legal_status")
    @Field(type = FieldType.Object)
    private LegalStatus legalStatus;

    @JsonProperty("claims")
    @Field(type = FieldType.Object)
    private List<Claims> claims;

    @JsonProperty("sequence_listing")
    @Field(type = FieldType.Object)
    private SequenceListing sequenceListing;
}