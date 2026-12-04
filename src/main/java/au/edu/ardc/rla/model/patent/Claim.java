package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;

@Data
public class Claim {
    @JsonProperty("jurisdiction")
    @Field(type = FieldType.Keyword)
    private String jurisdiction;

    @JsonProperty("doc_number")
    @Field(type = FieldType.Keyword)
    private String docNumber;

    @JsonProperty("kind")
    @Field(type = FieldType.Keyword)
    private String kind;

    @JsonProperty("date")
    // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Field(type = FieldType.Date)
    private Date date;

    @JsonProperty("sequence")
    @Field(type = FieldType.Integer)
    private int sequence;
}
