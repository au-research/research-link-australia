package au.edu.ardc.rla.util;

import au.edu.ardc.rla.service.KibanaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import au.edu.ardc.rla.model.Vocab;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


public class CSVUtil {

    private static final Logger logger = LoggerFactory.getLogger(CSVUtil.class);
	/**
	 * Parse a CSV payload into a List of {@link Vocab}
	 * @param csvFilePath the CSV payload in String
	 * @return a {@link Map} of {@link Vocab}
	 */
	public static Map<String, String> readCSV(String csvFilePath){
        Logger logger = LoggerFactory.getLogger(CSVUtil.class);

		Map<String, String> vocabs = new HashMap<String, String>();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFilePath))) {
            String line = null;
            int count = 0;

            while ((line = br.readLine()) != null) {
                String[] keyValuePair = line.split(",", 2);

                /* logger.debug(line); */
                if (keyValuePair.length > 1 && count != 0) {
                    String key = keyValuePair[0];
                    String value = keyValuePair[1];
                    vocabs.put(key, value);
                }

                count++;
            }
        } catch (IOException e) {
            logger.error(e.getMessage());
        }

		return vocabs;
	}

}
