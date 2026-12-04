package au.edu.ardc.rla.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
public class Record {

	public String id;

	public String title;

	public String type;

	public String description;

	public List<Identifier> identifiers;

}

