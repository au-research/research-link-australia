package au.edu.ardc.rla.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class AggregationResult {

    private String field;
    private String label;
    private List<Bucket> buckets;
}
