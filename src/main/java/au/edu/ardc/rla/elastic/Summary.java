package au.edu.ardc.rla.elastic;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.*;

@Setter
@Getter
public class Summary {

    private Map<String, Vocab> vocabsMap = new HashMap<>();
    private Map<String, Vocab> primaryVocabsMap = new HashMap<>();
    @Field(type = FieldType.Integer)
    private Integer organisationCount= 0;
    @Field(type = FieldType.Integer)
    private Integer grantCount = 0;
    @Field(type = FieldType.Integer)
    private Integer publicationCount = 0;
    @Field(type = FieldType.Integer)
    private Integer patentCount = 0;
    @Field(type = FieldType.Integer)
    private Integer researcherCount = 0;

    // Funding Amount

    @Field(type = FieldType.Float)
    private List<Float> fundingAmounts;

    @Field(type = FieldType.Float)
    private Float lowestFunding = (float) 0;
    @Field(type = FieldType.Float)
    private Float highestFunding = (float) 0;
    @Field(type = FieldType.Float)
    private Float totalFunding = (float) 0;

    @Field(type = FieldType.Object)
    private List<Vocab> vocabs = new ArrayList<Vocab>();

    @Field(type = FieldType.Object)
    private List<Vocab> primaryVocabs = new ArrayList<Vocab>();

    // Subjects / Vocabularies

    @Field(type = FieldType.Text, fielddata=true)
    private List<String> subjects;

    @Field(type = FieldType.Keyword)
    private List<String> forSubjects;

    @Field(type = FieldType.Keyword)
    private List<String> forSubjectCodes;

    @Field(type = FieldType.Keyword)
    private List<String> seoSubjects;

    @Field(type = FieldType.Keyword)
    private List<String> seoSubjectCodes;

    public void addPrimaryVocab(Vocab vocab){
        primaryVocabs.add(vocab);
    }

    public void addOrUpdateVocab(Vocab vocab){
        String key = getVocabKey(vocab);
        if(vocabsMap.containsKey(key)){
            vocabsMap.get(key).incrementCount();
        }else {
            vocabsMap.put(key, vocab);
        }
    }

    public void addOrUpdatePrimaryVocab(Vocab vocab){
        if(vocab == null)
            return;
        String key = getVocabKey(vocab);
        if(primaryVocabsMap.containsKey(key)){
            primaryVocabsMap.get(key).incrementCount();
        }else {
            primaryVocabsMap.put(key, vocab);
        }
    }


    private String getVocabKey(Vocab vocab){
        return String.format("%s:%s:%s", vocab.getType(),vocab.getVersion(),vocab.getNotation());
    }

    public void flatenVocab(){
        vocabsMap.forEach((key, value) -> {
            vocabs.add(value);
        });
        vocabs.sort(Comparator.comparing(Vocab::getCount).reversed());
        vocabsMap = null;

        primaryVocabsMap.forEach((key, value) -> {
            primaryVocabs.add(value);
        });
        primaryVocabs.sort(Comparator.comparing(Vocab::getCount).reversed());
        primaryVocabsMap = null;
    }

    public void addToTotalFunding(Float increment){
        totalFunding += increment;
    }

}
