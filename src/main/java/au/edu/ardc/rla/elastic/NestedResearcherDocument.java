package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class NestedResearcherDocument extends BaseDocument{

    @Field(type = FieldType.Text)
    private String fullName;

    @Field(type = FieldType.Text)
    private String firstName;

    @Field(type = FieldType.Text)
    private String lastName;

    @Field(type = FieldType.Keyword)
    private String orcid;

    @Field(type = FieldType.Keyword)
    private String scopusAuthorId;

    /* for nested queries it is easier to extract the titles here than add all publications to NestedResearcherDocuments */
    @Field(type = FieldType.Text)
    private List<String> publicationTitles;

}
