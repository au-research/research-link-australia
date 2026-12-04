package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Data
@JsonIgnoreProperties({"classifications_ipcr", "classifications_cpc", "classifications_national", "priority_claims"})
public class Biblio {

    @JsonProperty("publication_reference")
    @Field(type = FieldType.Object)
    private PublicationReference publicationReference;

    @JsonProperty("application_reference")
    @Field(type = FieldType.Object)
    private ApplicationReference applicationReference;

    @JsonProperty("priority_claims")
    @Field(type = FieldType.Object)
    private PriorityClaims priorityClaims;

    @JsonProperty("invention_title")
    @Field(type = FieldType.Object)
    private List<InventionTitle> inventionTitles;

    @JsonProperty("parties")
    @Field(type = FieldType.Object)
    private Parties parties;

    @JsonProperty("classifications_ipcr")
    @Field(type = FieldType.Object)
    private Classifications classificationsIpcr;

    @JsonProperty("classifications_cpc")
    @Field(type = FieldType.Object)
    private Classifications classificationsCpc;

    @JsonProperty("classifications_national")
    @Field(type = FieldType.Object)
    private Classifications classificationsNational;

    @JsonProperty("references_cited")
    @Field(type = FieldType.Object)
    private ReferencesCited referencesCited;

    @JsonProperty("cited_by")
    @Field(type = FieldType.Object)
    private CitedBy citedBy;
}
