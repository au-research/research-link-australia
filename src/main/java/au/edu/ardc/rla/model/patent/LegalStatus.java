package au.edu.ardc.rla.model.patent;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.Date;
import java.util.List;

@Data
public class LegalStatus {
    @JsonProperty("granted")
    @Field(type = FieldType.Boolean)
    private boolean granted;

    @JsonProperty("grant_date")
    // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Field(type = FieldType.Date)
    private Date grantDate;

    @JsonProperty("application_expiry_date")
    // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Field(type = FieldType.Date)
    private Date applicationExpiryDate;

    @JsonProperty("anticipated_term_date")
    // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Field(type = FieldType.Date)
    private Date anticipatedTermDate;

    @JsonProperty("has_disclaimer")
    @Field(type = FieldType.Boolean)
    private boolean hasDisclaimer;

    @JsonProperty("patent_status")
    @Field(type = FieldType.Keyword)
    private String patentStatus;

    @JsonProperty("has_spc")
    @Field(type = FieldType.Boolean)
    private boolean hasSpc;

    @JsonProperty("discontinuation_date")
    // @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Field(type = FieldType.Date)
    private Date discontinuationDate;

    @JsonProperty("calculation_log")
    @Field(type = FieldType.Text)
    private List<String> calculationLog;
}
