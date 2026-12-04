package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;

@Document(indexName = "publication", createIndex = false)
@SuperBuilder
@NoArgsConstructor
@ToString
@Setter
@Getter
public class PublicationDocument extends BaseDocument{

    @Field(type = FieldType.Text)
    private String title;

    @Field(type = FieldType.Date)
    private Date publicationDate;

    @Field(type = FieldType.Keyword)
    private String doi;

    @Field(type = FieldType.Text)
    private String publisher;

    @Field(type = FieldType.Text)
    private String authorsList;

    @Field(type = FieldType.Text, name = "abstract")
    private String abstractStr;

    //summary with generated metadata
    @Field(type = FieldType.Object)
    private Summary summary;

}
