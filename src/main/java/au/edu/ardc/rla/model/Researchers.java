package au.edu.ardc.rla.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Iterator;
import java.util.List;

@Getter
@Setter
public class Researchers {

    private List<Researcher> researchers;


    public void addRecord(Researcher researcher) {
        this.researchers.add(researcher);
    }
    public void removeResaercher(Researcher researcher) {
        Iterator<Researcher> iterator = researchers.iterator();
        while (iterator.hasNext()) {
            Researcher r = iterator.next();
            if (r.equals(researcher)) {
                iterator.remove();
                return;
            }
        }
    }
}
