package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;


@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class NestedOrganisationDocument extends BaseDocument{

    @Field(type = FieldType.Text, fielddata=true)
    private String name;

    @Field(type = FieldType.Keyword)
    private String uniqueName;

    @Field(type = FieldType.Text, fielddata=true)
    private String organisationName;

    @Field(type = FieldType.Keyword)
    private String doi;

    @Field(type = FieldType.Keyword)
    private String abn;

    @Field(type = FieldType.Text, fielddata=true)
    private String abrType;

    @Field(type = FieldType.Keyword)
    private String abrTypeRaw;

    @Field(type = FieldType.Text, fielddata=true)
    private String anzsicLabel;

    @Field(type = FieldType.Keyword)
    private String anzsicLabelRaw;

    @Field(type = FieldType.Keyword)
    private String anzsic;

    @Field(type = FieldType.Keyword)
    private String ror;

    @Field(type = FieldType.Date)
    private Date abnCanellationDate;

}
