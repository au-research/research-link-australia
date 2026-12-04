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

@Document(indexName = "researcher", createIndex = false)
@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class ResearcherDocument extends NestedResearcherDocument{


    /**
     * extracted and indexed summary for stats
     * can't index the summary too complex with nested vocab objects
     */

    @Field(type = FieldType.Object)
    private Summary summary;

    @Field(type = FieldType.Nested, name = "grants")
    private List<NestedGrantDocument> grants;

    @Field(type = FieldType.Nested, name = "publications")
    private List<PublicationDocument> publications;

    /* facet help field */
    @Field(type = FieldType.Keyword)
    private List<String> currentOrganisationName;

    @Field(type = FieldType.Nested, name = "organisations")
    private List<NestedOrganisationDocument> organisations;

    @Field(type = FieldType.Nested, name = "patents")
    private List<NestedPatentDocument> patents;


}
