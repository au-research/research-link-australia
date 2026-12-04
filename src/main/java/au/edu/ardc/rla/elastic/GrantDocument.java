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

@Document(indexName = "grant", createIndex = false)
@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class GrantDocument extends NestedGrantDocument{

    //summary with generated metadata
    @Field(type = FieldType.Object)
    private Summary summary;

    @Field(type = FieldType.Nested, name = "organisations")
    private List<NestedOrganisationDocument> organisations;

    @Field(type = FieldType.Nested, name = "researchers")
    private List<NestedResearcherDocument> researchers;

}
