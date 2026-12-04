package au.edu.ardc.rla.service;

import au.edu.ardc.rla.config.ApplicationProperties;
import java.io.*;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletRequest;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Base64;

@Service
@Slf4j
public class UserService {



	ApplicationProperties applicationProperties;

	public UserService(ApplicationProperties applicationProperties) {
		this.applicationProperties = applicationProperties;
	}



	public Principal getPrincipal(HttpServletRequest request) {
		return request.getUserPrincipal();
	}


	public String getCurrentPath(HttpServletRequest request) {
		return request.getRequestURI().substring(request.getContextPath().length());
	}

	public String getCurrentURL(HttpServletRequest request) {
		return request.getRequestURL().toString();
	}

	public String decode(String value) throws UnsupportedEncodingException {
		//log.debug(value);
		return URLDecoder.decode(value, StandardCharsets.UTF_8.toString());
	}


	public OkHttpClient getClient() {
		return new OkHttpClient.Builder().build();
	}

	public static final String getBasicAuthenticationHeader(String username, String password) {
		String valueToEncode = username + ":" + password;
		return "Basic " + Base64.getEncoder().encodeToString(valueToEncode.getBytes());
	}
}
