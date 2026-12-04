package au.edu.ardc.rla.model;


import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Vocab {
    String label; // Mathematics
    String type; // FOR | SEP
    String version; // 2008 . 2020
    String notation; // 0401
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
