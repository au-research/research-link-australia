package au.edu.ardc.rla.elastic;

import au.edu.ardc.rla.model.patent.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class NestedPatentDocument {
    @Id
    private UUID id;

    @Field(type = FieldType.Keyword)
    private String lensId;

    @Field(type = FieldType.Keyword)
    private String jurisdiction;

    @Field(type = FieldType.Keyword)
    private String docNumber;

    @Field(type = FieldType.Keyword)
    private String kind;

    @Field(type = FieldType.Keyword)
    private String docKey;

    @Field(type = FieldType.Long)
    private Long docdbId;

    @Field(type = FieldType.Keyword)
    private String lang;

    @Field(type = FieldType.Keyword)
    private String publicationType;

    @Field(type = FieldType.Text)
    private String patentTitle;

    @Field(type = FieldType.Keyword)
    private String patentStatus;

    @Field(type = FieldType.Date)
    private Date grantDate;

    @Field(type = FieldType.Date)
    private Date datePublished;

    @Field(type = FieldType.Date)
    private Date patentFiledDate;

    @Field(type = FieldType.Date)
    private Date publicationPublishedDate;

    @Field(type = FieldType.Object)
    private List<InventionTitle> inventionTitles;

    @Field(type = FieldType.Object)
    private List<Abstract> abstracts;

    @Field(type = FieldType.Object)
    private List<Owner> owners;

    @Field(type = FieldType.Object)
    private List<Applicant> applicants;

    @Field(type = FieldType.Object)
    private List<Inventor> inventors;
}
