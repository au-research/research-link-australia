package au.edu.ardc.rla.elastic;


import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Setter
@Getter
public class Vocab {
    @Field(type = FieldType.Keyword)
    String label; // Mathematics
    @Field(type = FieldType.Keyword)
    String type; // FOR | SEP
    @Field(type = FieldType.Keyword)
    String version; // 2008 . 2020
    @Field(type = FieldType.Keyword)
    String notation; // 0401
    @Field(type = FieldType.Integer)
    Integer count;

    public void incrementCount(){
        count++;
    }

    public Vocab(String type, String version, String notation, String label){
        this.type = type;
        this.version = version;
        this.notation = notation;
        this.label = label;
        this.count = 1;
    }
}