package au.edu.ardc.rla.response;

import au.edu.ardc.rla.model.Pageable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class PaginatedResponse {

	public int totalPages;

	public int totalElements;

	public int size;

	public int number;

	public Pageable pageable;

	public boolean first;

	public boolean last;

}
