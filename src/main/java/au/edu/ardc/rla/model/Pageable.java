package au.edu.ardc.rla.model;

import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
public class Pageable {

	public int pageNumber;

	public int pageSize;

	public int offset;

	@Getter
	@Setter
	public static class Sort{
		public boolean sorted;
		public boolean unsorted;
		public boolean empty;
	}
}
