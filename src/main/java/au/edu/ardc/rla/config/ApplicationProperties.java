package au.edu.ardc.rla.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "app")
@Setter
@Getter
public class ApplicationProperties {

	private String portalUrl;

	private String registryUrl;

	private String searchUrl;

	private String kibanaUrl;

	private String internalKibanaUrl;

	private String dataPath;

	private String portalName;

	private String environment;

	private String portalSets;

	private String portalDTO;

	private String registryApiKey;

	//For use to apply search facets and filters if required
	private String[] portalFacetResearcher;
	private String[] portalFacetOrganisation;
	private String[] portalFacetGrant;
	private String[] portalFilters;
	private String[] targetFilters;

	//For use to set up advanced search fields for each index
	private String[] advancedSearchResearcher;
	private String[] advancedSearchOrganisation;
	private String[] advancedSearchGrant;


	private int  maxFacetSize;

	@Configuration
	public class MyConfiguration {
		@Bean(name = "urlService")
		public au.edu.ardc.rla.config.MyEnvironmentName myEnvironmentName() {
			return () -> getEnvironment();
		}
	}


}
