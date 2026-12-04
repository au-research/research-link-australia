package au.edu.ardc.rla.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Identifier {

	public String id;

	public String status;

	public String type;

	public String value;

	public String href;

	public String display_text;

	public String hover_text;

	public String display_icon;

}
