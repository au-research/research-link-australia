package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class NestedGrantDocument extends BaseDocument{

    @Field(type = FieldType.Text)
    private String title;

    @Field(type = FieldType.Keyword)
    private String grantTitle;

    @Field(type = FieldType.Keyword)
    private String funder;

    @Field(type = FieldType.Keyword)
    private String grantId;

    @Field(type = FieldType.Keyword)
    private String fundingScheme;

    @Field(type = FieldType.Float)
    private Float fundingAmount;

    @Field(type = FieldType.Text)
    private String participantList;

    @Field(type = FieldType.Text)
    private String grantSummary;

    @Field(type = FieldType.Text)
    private String grantStatement;

    @Field(type = FieldType.Text, fielddata=true)
    private String adminOrganisationName;

    @Field(type = FieldType.Keyword)
    private String adminOrganisation;

    @Field(type = FieldType.Keyword)
    private String primarySubject;

}
