package au.edu.ardc.rla.util;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class Helpers {

	private static final String[] HEADERS_TO_TRY = { "X-Forwarded-For", "Proxy-Client-IP", "WL-Proxy-Client-IP",
			"HTTP_X_FORWARDED_FOR", "HTTP_X_FORWARDED", "HTTP_X_CLUSTER_CLIENT_IP", "HTTP_CLIENT_IP",
			"HTTP_FORWARDED_FOR", "HTTP_FORWARDED", "HTTP_VIA", "REMOTE_ADDR" };

	/**
	 * Get the Client true IP Address by trying different headers by priority
	 * @param request HttpServletRequest
	 * @return ip defaults to request.getRemoteAddr
	 */


	public static String getClientIpAddress(HttpServletRequest request) {
		String[] headerNames = {
				"X-Forwarded-For",
				"X-Real-IP",
				"X-Client-IP",
				"CF-Connecting-IP",  // Cloudflare
				"True-Client-IP",    // Akamai
				"Proxy-Client-IP",
				"WL-Proxy-Client-IP"
		};

		for (String headerName : headerNames) {
			String ip = request.getHeader(headerName);
			if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
				// X-Forwarded-For can contain multiple IPs, take the first one
				if (ip.contains(",")) {
					ip = ip.split(",")[0].trim();
				}
				return ip;
			}
		}

		// Fallback to getRemoteAddr()
		return request.getRemoteAddr();
	}

	public static String readFile(String path) throws IOException {
		File file = new File(path);
		return FileUtils.readFileToString(file, StandardCharsets.UTF_8);
	}

	public static String readFileOnClassPath(String path) throws IOException {
		InputStream resource = new ClassPathResource(path).getInputStream();
		return IOUtils.toString(resource, StandardCharsets.UTF_8.name());
	}

}
