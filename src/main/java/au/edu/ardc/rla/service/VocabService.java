package au.edu.ardc.rla.service;

import au.edu.ardc.rla.model.Vocab;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import au.edu.ardc.rla.util.CSVUtil;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class VocabService {
    Logger logger = LoggerFactory.getLogger(VocabService.class);
    //private Map<String, String> vocabs;

    private Map<String, String> for_1998_vocabs;
    private Map<String, String> for_2008_vocabs;
    private Map<String, String> for_2020_vocabs;
    private Map<String, String> seo_1998_vocabs;
    private Map<String, String> seo_2008_vocabs;
    private Map<String, String> seo_2020_vocabs;
    private Map<String, String> countries;

    //paths for anzsrc for and seo codes
    @Value("${anzsrc_1998_file_path:src/main/resources/codeFiles/ANZSRC_1998_ForCodes.csv}")
    private String ANZSRC_1998_FOR_VOCAB_PATH;
    @Value("${anzsrc_2008_file_path:src/main/resources/codeFiles/ANZSRC_2008_ForCodes.csv}")
    private String ANZSRC_2008_FOR_VOCAB_PATH;
    @Value("${anzsrc_2020_file_path:src/main/resources/codeFiles/ANZSRC_2020_ForCodes.csv}")
    private String ANZSRC_2020_FOR_VOCAB_PATH;
    @Value("${seo_1998_file_path:src/main/resources/codeFiles/SEO_1998_Codes.csv}")
    private String SEO_1998_PATH;
    @Value("${seo_2008_file_path:src/main/resources/codeFiles/SEO_2008_Codes.csv}")
    private String SEO_2008_PATH;
    @Value("${seo_2020_file_path:src/main/resources/codeFiles/SEO_2020_Codes.csv}")
    private String SEO_2020_PATH;

    @Value("${country_codes_file_path:src/main/resources/codeFiles/country_codes.csv}")
    private String COUNTRY_CODES_PATH;

    /**
     * Loads all ANZSRC-FOR 2008 and 2020 notations listed in a text file
     * @throws Exception read file ardc.cerium.core.exception
     */
    public void loadVocabs() throws Exception {

        //this.vocabs = new HashMap<String, String>();

//        this.vocabs.putAll(CSVUtil.readCSV(ANZSRC_2008_FOR_VOCAB_PATH));
//        logger.info("Loaded {} ANZSRC FOR 2008 Vocabs from {}", vocabs.size(), ANZSRC_2008_FOR_VOCAB_PATH);
//
//        this.vocabs.putAll(CSVUtil.readCSV(ANZSRC_2020_FOR_VOCAB_PATH));
//        logger.info("Loaded {} ANZSRC FOR 2020 Vocabs from {}", vocabs.size(), ANZSRC_2020_FOR_VOCAB_PATH);

        this.for_1998_vocabs = new HashMap<String, String>();
        this.for_1998_vocabs.putAll(CSVUtil.readCSV(ANZSRC_1998_FOR_VOCAB_PATH));
        logger.debug("Loaded {} ANZSRC FOR 1998 Vocabs from {}", for_1998_vocabs.size(), ANZSRC_1998_FOR_VOCAB_PATH);

        this.for_2008_vocabs = new HashMap<String, String>();
        this.for_2008_vocabs.putAll(CSVUtil.readCSV(ANZSRC_2008_FOR_VOCAB_PATH));
        logger.debug("Loaded {} ANZSRC FOR 2008 Vocabs from {}", for_2008_vocabs.size(), ANZSRC_2008_FOR_VOCAB_PATH);

        this.for_2020_vocabs = new HashMap<String, String>();
        this.for_2020_vocabs.putAll(CSVUtil.readCSV(ANZSRC_2020_FOR_VOCAB_PATH));
        logger.debug("Loaded {} ANZSRC FOR 2020 Vocabs from {}", for_2020_vocabs.size(), ANZSRC_2020_FOR_VOCAB_PATH);

        this.seo_1998_vocabs = new HashMap<String, String>();
        this.seo_1998_vocabs.putAll(CSVUtil.readCSV(SEO_1998_PATH));
        logger.debug("Loaded {} SEO 1998 codes from {}", seo_1998_vocabs.size(), SEO_1998_PATH);

        this.seo_2008_vocabs = new HashMap<String, String>();
        this.seo_2008_vocabs.putAll(CSVUtil.readCSV(SEO_2008_PATH));
        logger.debug("Loaded {} SEO 2008 codes from {}", seo_2008_vocabs.size(), SEO_2008_PATH);

        this.seo_2020_vocabs = new HashMap<String, String>();
        this.seo_2020_vocabs.putAll(CSVUtil.readCSV(SEO_2020_PATH));
        logger.debug("Loaded {} SEO 2020 codes from {}", seo_2020_vocabs.size(), SEO_2020_PATH);

    }

    /**
     * Loads country codes listed in country_code.csv file
     * @throws Exception read file ardc.cerium.core.exception
     */
    public void loadCountryCSV() throws Exception {

        this.countries = new HashMap<String, String>();

        this.countries.putAll(CSVUtil.readCSV(COUNTRY_CODES_PATH));
        logger.debug("Loaded {} Country Codes from {}", countries.size(), COUNTRY_CODES_PATH);
    }

    @PostConstruct
    public void init() throws Exception {
        loadVocabs();
        loadCountryCSV();
    }


    /**
     * checks if Notation contained in the valid notations list
     * @param notation the string value of a 2,4 or 6 digit code
     * @return true (if exists) | false (if doesn't exist)
     *
     */
    public Vocab getVocabForNotation(String notation, String type) {

        if (type.equals("FOR")) {
            // try 2020 first, then 2008, then 1998
            if (for_2020_vocabs.containsKey(notation)) {
                logger.debug("looking for  '{}' size '{}'", notation, for_2020_vocabs.size());
                logger.debug(for_2020_vocabs.get(notation));
                Vocab vocab = new Vocab("FOR", "2020", notation, for_2020_vocabs.get(notation));
                return vocab;
            } else if (for_2008_vocabs.containsKey(notation)) {
                logger.debug("looking for  '{}' size '{}'", notation, for_2008_vocabs.size());
                logger.debug(for_2008_vocabs.get(notation));
                Vocab vocab = new Vocab("FOR", "2008", notation, for_2008_vocabs.get(notation));
                return vocab;
            }
            else if (for_1998_vocabs.containsKey(notation)) {
                logger.debug("looking for  '{}' size '{}'", notation, for_1998_vocabs.size());
                logger.debug(for_1998_vocabs.get(notation));
                Vocab vocab = new Vocab("FOR", "1998", notation, for_1998_vocabs.get(notation));
                return vocab;
            }
        }
        if (type.equals("SEO")) {
            // try 2020 first, then 2008 then 1998
            if (seo_2020_vocabs.containsKey(notation)) {
                logger.debug("looking for  '{}' size '{}'", notation, seo_2020_vocabs.size());
                logger.debug(seo_2020_vocabs.get(notation));
                Vocab vocab = new Vocab("SEO", "2020", notation, seo_2020_vocabs.get(notation));
                return vocab;
            } else if (seo_2008_vocabs.containsKey(notation)) {
                logger.debug("looking for  '{}' size '{}'", notation, seo_2008_vocabs.size());
                logger.debug(seo_2008_vocabs.get(notation));
                Vocab vocab = new Vocab("SEO", "2008", notation, seo_2008_vocabs.get(notation));
                return vocab;
            } else if (seo_1998_vocabs.containsKey(notation)) {
                logger.debug("looking for  '{}' size '{}'", notation, seo_1998_vocabs.size());
                logger.debug(seo_1998_vocabs.get(notation));
                Vocab vocab = new Vocab("SEO", "1998", notation, seo_1998_vocabs.get(notation));
                return vocab;
            }
        }
        return null;
    }
//    public String getSubjectForNotation(String notation){
//        logger.debug("looking for  '{}' size '{}'",  notation, vocabs.size());
//        if (vocabs.containsKey(notation)){
//            logger.debug(vocabs.get(notation));
//            return vocabs.get(notation);
//        }
//        return null;
//    }

//    public List <String> getSubjectsForNotations(String notationsStr){
//        logger.debug("looking for  '{}' size '{}'",  notationsStr, vocabs.size());
//        //take list of strings, tokenize the notations
//        List <String> subjects = new ArrayList<String>();
//
//        String[] notations = notationsStr.split(",");
//
//        for (String notation : notations) {
//            String subject = getSubjectForNotation(notation);
//
//            if (subject != null) {
//                subjects.add(subject);
//            }
//        }
//
//        return subjects;
//    }

     /**
     * checks if country name (value) is contained in the list
     * @param key the 2 digit key like AU,AT
     * @return true (if exists) | false (if doesn't exist)
     *
     */
    public String getCountryName(String key){
        logger.debug("looking for  '{}' size '{}'",  key, countries.size());
        if (countries.containsKey(key)){
            logger.debug(countries.get(key));
            return countries.get(key);
        }
        return null;
    }
}
