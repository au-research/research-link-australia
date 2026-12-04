package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Document(indexName = "organisation", createIndex = false)
@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class OrganisationDocument extends NestedOrganisationDocument{


    /**
     * extracted and indexed summary for stats
     * can't index the summary too complex with nested vocab objects
     */

    /**
     * extracted and indexed summary for stats
     */

    @Field(type = FieldType.Object)
    private Summary summary;

    @Field(type = FieldType.Nested, name = "researchers")
    private List<NestedResearcherDocument> researchers;

    @Field(type = FieldType.Nested, name = "grants")
    private List<NestedGrantDocument> grants;

    @Field(type = FieldType.Nested, name = "organisations")
    private List<NestedOrganisationDocument> organisations;

    @Field(type = FieldType.Nested, name = "instruments")
    private List<RegistryObjectDocument> instruments;

    @Field(type = FieldType.Nested, name = "patents")
    private List<NestedPatentDocument> patents;

}
