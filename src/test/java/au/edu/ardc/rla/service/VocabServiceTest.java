package au.edu.ardc.rla.service;

import au.edu.ardc.rla.model.Vocab;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import au.edu.ardc.rla.util.CSVUtil;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = { VocabService.class })
class VocabServiceTest {
    Logger logger = LoggerFactory.getLogger(CSVUtil.class);

    @Autowired
    VocabService vocabService;

    @Test
    public void testSubject2020ForCode() throws Exception {

        vocabService.loadVocabs();
        Vocab vocab = vocabService.getVocabForNotation("300303","FOR");

        logger.info(vocab.getLabel());
        assertTrue(vocab.getLabel().contains("Animal nutrition"));;
    }

    @Test
    public void testSubject2008ForCode() throws Exception {

        vocabService.loadVocabs();
        Vocab vocab = vocabService.getVocabForNotation("0805","FOR");

        logger.info(vocab.getLabel());
        assertTrue(vocab.getLabel().contains("Distributed Computing"));
    }

    @Test
    public void testSubject1998ForCode() throws Exception {

        vocabService.loadVocabs();
        Vocab vocab = vocabService.getVocabForNotation("710702","SEO");

        logger.info(vocab.getLabel());
        assertTrue(vocab.getLabel().contains("Waste management and recycling"));
    }
}