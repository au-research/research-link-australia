package au.edu.ardc.rla.config;

import au.edu.ardc.rla.security.JwtInterceptor;
import au.edu.ardc.rla.service.EventLoggingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	final EventLoggingService loggingService;
	final ApplicationProperties applicationProperties;

	@Autowired
	private JwtInterceptor jwtInterceptor;

	public WebConfig(EventLoggingService loggingService, ApplicationProperties applicationProperties) {
		this.loggingService = loggingService;
		this.applicationProperties = applicationProperties;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new LoggerInterceptor(loggingService));
		registry.addInterceptor(jwtInterceptor)
				.addPathPatterns("/search/researchers", "/search/grants", "/search/organisations", "/search/researcher/**", "/search/grant/**", "/search/organisation/**");
				// To exclude few patterns
				// .excludePathPatterns("/abc/**");
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/sitemap**").addResourceLocations("file://" + applicationProperties.getDataPath());
		registry.addResourceHandler("/robots.txt")
				.addResourceLocations("file://" + applicationProperties.getDataPath());
	}
}
