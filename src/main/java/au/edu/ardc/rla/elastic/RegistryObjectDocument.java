package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@ToString
@Setter
@Getter
public class RegistryObjectDocument extends BaseDocument {

    @Field(type = FieldType.Text)
    private List<String> titles;

    @Field(type = FieldType.Text)
    private List<String> descriptions;

    @Field(type = FieldType.Text)
    private List<String> urls;

    @Field(type = FieldType.Text)
    private List<String> names;
}
