package au.edu.ardc.rla.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.Iterator;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
public class Records {

    List<Record> records;

    public void addRecord(Record record) {
        this.records.add(record);
    }
    public void removeRecord(Record record) {
        Iterator<Record> iterator = records.iterator();
        while (iterator.hasNext()) {
            Record r = iterator.next();
            if (r.equals(record)) {
                iterator.remove();
                return;
            }
        }
    }
}






