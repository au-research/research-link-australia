package au.edu.ardc.rla.util;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class CSVUtilTest {
    String csvFilePath = "src/test/resources/codeFiles/ANZSRC_2020_ForCodes.csv";
    Map<String, String> vocabs;
    Logger logger = LoggerFactory.getLogger(CSVUtil.class);

    @Test
    public void testReadCSVNotNull(){
        vocabs = CSVUtil.readCSV(csvFilePath);
        assertNotNull(vocabs);
    }

    @Test
    public void testReadCSVSize(){
        vocabs = CSVUtil.readCSV(csvFilePath);
        assertThat(vocabs).hasSize(1967);
        logger.debug(String.format("%d",vocabs.size()));
    }
}