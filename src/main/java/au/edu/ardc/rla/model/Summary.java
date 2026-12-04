package au.edu.ardc.rla.model;

import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Setter
@Getter
public class Summary {


    private Map<String, Vocab> vocabs_map = new HashMap<>();
    private Integer organisationCount= 0;
    private Integer grantCount = 0;
    private Integer publicationCount = 0;
    private Integer researcherCount = 0;
    private Integer patentCount = 0;
    private Float lowestFunding = (float) 0;
    private Float highestFunding = (float) 0;
    private Float totalFunding = (float) 0;
    private List<Vocab> vocabs = new ArrayList<Vocab>();
    public void addOrUpdateVocab(String type, String version,String notation, String label){
        if(vocabs_map.containsKey(notation)){
            vocabs_map.get(notation).incrementCount();
        }else {
            Vocab vocab = new Vocab(type, version, notation, label);
            vocabs_map.put(notation, vocab);
        }
    }

    public void flatenVocab(){
        vocabs_map.forEach((key, value) -> {
            vocabs.add(value);
        });
        vocabs_map = null;
    }

    public void addToTotalFunding(Float increment){
        totalFunding += increment;
    }

}
