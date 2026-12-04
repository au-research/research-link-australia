package au.edu.ardc.rla.controller;

import au.edu.ardc.rla.config.ApplicationProperties;
import au.edu.ardc.rla.elastic.*;
import au.edu.ardc.rla.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.clients.elasticsearch7.ElasticsearchAggregations;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;


@Controller
@Validated
public class SearchController {

    Logger log = LoggerFactory.getLogger(SearchController.class);
    ElasticSearchService elasticSearchService;
    VocabService vocabService;
    ApplicationProperties applicationProperties;

    TooltipService tooltipService;

    private final List<String> browserIdentifiers;


    public SearchController(ApplicationProperties applicationProperties, ElasticSearchService elasticSearchService, VocabService vocabService, TooltipService tooltipService) {

        this.browserIdentifiers = Arrays.asList("mozilla", "chrome", "safari", "firefox", "edge");

        this.applicationProperties = applicationProperties;
        this.elasticSearchService = elasticSearchService;
        this.vocabService = vocabService;
        this.tooltipService = tooltipService;
    }


    @GetMapping("/search")
    public String searchElastic(Model model,
                                     @PageableDefault(page = 0, size = 10) Pageable pageable,
                                     @RequestParam(required = false, defaultValue = "") String q,
                                     @RequestParam(defaultValue = "researcher") String target,
                                     @RequestParam(defaultValue = "false") boolean ts,
                                     @RequestParam(defaultValue = "0") int rpn,
                                     @RequestParam(defaultValue = "0") int fpn,
                                     @RequestParam(defaultValue = "0") int cpn,
                                     @RequestParam(required = false, defaultValue = "") String fq,
                                     @RequestParam(required = false, defaultValue = "") String aq) throws IOException {
        q = q.trim();
        target = target.trim();
        fq = fq.trim();
        aq = aq.trim();
        log.debug(String.format("Searching text:%s", q));
        log.debug(String.format("Pageable: %s" , pageable.toString()));
        log.debug(String.format("Target: %s" , target));
        log.info(String.format("aq: %s" , aq));
        model.addAttribute("searchText", q);

        /**
         * RLADEV-194
         *  remove duplicate entries from parameters
         */
        List<String> distinctFqList = Arrays.stream(fq.split(",")).distinct().collect(Collectors.toList());
        List<String> distinctAqList = Arrays.stream(aq.split(",")).distinct().collect(Collectors.toList());
        // remove entry from fq if it already set by aq
        distinctFqList.removeIf(distinctAqList::contains);
        fq = String.join(",", distinctFqList);
        aq = String.join(",", distinctAqList);

        model.addAttribute("filterQuery", fq);
        model.addAttribute("advanceQuery", aq);
        model.addAttribute("target", target);
        model.addAttribute("portalFilters", elasticSearchService.portalFilters());
        model.addAttribute("targetFilters", elasticSearchService.targetFilters());
        model.addAttribute("advancedSearchResearcher", elasticSearchService.advancedSearchResearcher());
        model.addAttribute("advancedSearchOrganisation", elasticSearchService.advancedSearchOrganisation());
        model.addAttribute("advancedSearchGrant", elasticSearchService.advancedSearchGrant());
        model.addAttribute("tooltips", tooltipService.loadTooltipModel());

        int numberOfPages = 0;

        if (target.equals("researcher")) {
             if(ts) {
                 pageable = PageRequest.of(rpn,pageable.getPageSize());
             }
            SearchHits<ResearcherDocument> searchHits = elasticSearchService.findResearchers(q, fq, aq, pageable, true);
            List<ResearcherDocument> researchers = new ArrayList<ResearcherDocument>();
            log.debug(String.format("Found %d" ,searchHits.getTotalHits()));
            searchHits.forEach(searchHit -> {
                researchers.add(searchHit.getContent());
            });
            model.addAttribute("researchers", researchers);
            model.addAttribute("totalPages", searchHits.getTotalHits());
            model.addAttribute("aggregations", elasticSearchService.getAggregations((ElasticsearchAggregations) Objects.requireNonNull(searchHits.getAggregations()), target));

            model.addAttribute("totalGrantCount", elasticSearchService.getGrantCount(q, fq, aq));
            model.addAttribute("totalOrganisationCount", elasticSearchService.getOrganisationCount(q, fq, aq));
            if(q.isEmpty() && fq.isEmpty()){
                model.addAttribute("totalResearcherCount", elasticSearchService.getResearcherCount(q, fq, aq));
            }else{
                model.addAttribute("totalResearcherCount", searchHits.getTotalHits());
            }

            if (searchHits.getTotalHits() % pageable.getPageSize() == 0.0 && searchHits.getTotalHits() == pageable.getPageSize()) {
                numberOfPages = 0;
            }
            else if (searchHits.getTotalHits() % pageable.getPageSize() == 0.0 && searchHits.getTotalHits() > pageable.getPageSize() ) {
                numberOfPages = (int) searchHits.getTotalHits() / pageable.getPageSize();
                numberOfPages -= 1;
            }
            else {
                numberOfPages = (int) searchHits.getTotalHits() / pageable.getPageSize();
            }


            model.addAttribute("currentFilter", elasticSearchService.currentSelection(q, fq, target));
            model.addAttribute("currentAdvanceFilter", elasticSearchService.currentAdvanceSelection(aq, target));
        }

        else if (target.equals("funding")) {
            if(ts) {
                pageable = PageRequest.of(fpn, pageable.getPageSize());
            }
            SearchHits<GrantDocument> searchHits = elasticSearchService.findGrants(q, fq, aq, pageable, true);
            List<GrantDocument> grants = new ArrayList<GrantDocument>();
            log.debug(String.format("Found %d" ,searchHits.getTotalHits()));
            searchHits.forEach(searchHit -> {
                grants.add(searchHit.getContent());
            });
            model.addAttribute("grants", grants);
            model.addAttribute("totalPages", searchHits.getTotalHits());
            model.addAttribute("aggregations", elasticSearchService.getAggregations((ElasticsearchAggregations) Objects.requireNonNull(searchHits.getAggregations()), target));

            model.addAttribute("totalResearcherCount", elasticSearchService.getResearcherCount(q, fq, aq));
            model.addAttribute("totalOrganisationCount", elasticSearchService.getOrganisationCount(q, fq, aq));
            if(q.isEmpty() && fq.isEmpty()){
                model.addAttribute("totalGrantCount", elasticSearchService.getGrantCount(q, fq, aq));
            }else{
                model.addAttribute("totalGrantCount", searchHits.getTotalHits());
            }

            if (searchHits.getTotalHits() % pageable.getPageSize() == 0.0 && searchHits.getTotalHits() == pageable.getPageSize()) {
                numberOfPages = 0;
            }
            else if (searchHits.getTotalHits() % pageable.getPageSize() == 0.0 && searchHits.getTotalHits() > pageable.getPageSize() ) {
                numberOfPages = (int) searchHits.getTotalHits() / pageable.getPageSize();
                numberOfPages -= 1;
            }
            else {
                numberOfPages = (int) searchHits.getTotalHits() / pageable.getPageSize();
            }

            model.addAttribute("currentFilter", elasticSearchService.currentSelection(q, fq, target));
            model.addAttribute("currentAdvanceFilter", elasticSearchService.currentAdvanceSelection(aq, target));
        }

        else if (target.equals("company")) {
            if(ts) {
                pageable = PageRequest.of(cpn, pageable.getPageSize());
            }

            SearchHits<OrganisationDocument> searchHits = elasticSearchService.findOrganisations(q, fq, aq, pageable, true);
            List<OrganisationDocument> organisations = new ArrayList<OrganisationDocument>();
            log.debug(String.format("Found %d" ,searchHits.getTotalHits()));
            searchHits.forEach(searchHit -> {
                organisations.add(searchHit.getContent());
            });
            model.addAttribute("organisations", organisations);
            model.addAttribute("totalPages", searchHits.getTotalHits());
            model.addAttribute("aggregations", elasticSearchService.getAggregations((ElasticsearchAggregations) Objects.requireNonNull(searchHits.getAggregations()), target));
            model.addAttribute("totalResearcherCount", elasticSearchService.getResearcherCount(q, fq, aq));
            model.addAttribute("totalGrantCount", elasticSearchService.getGrantCount(q, fq, aq));
            if(q.isEmpty() && fq.isEmpty()){
                model.addAttribute("totalOrganisationCount", elasticSearchService.getOrganisationCount(q, fq, aq));
            } else{
                model.addAttribute("totalOrganisationCount", searchHits.getTotalHits());
            }

            if (searchHits.getTotalHits() % pageable.getPageSize() == 0.0 && searchHits.getTotalHits() == pageable.getPageSize()) {
                numberOfPages = 0;
            }
            else if (searchHits.getTotalHits() % pageable.getPageSize() == 0.0 && searchHits.getTotalHits() > pageable.getPageSize() ) {
                numberOfPages = (int) searchHits.getTotalHits() / pageable.getPageSize();
                numberOfPages -= 1;
            }
            else {
                numberOfPages = (int) searchHits.getTotalHits() / pageable.getPageSize();
            }

            model.addAttribute("currentFilter", elasticSearchService.currentSelection(q, fq, target));
            model.addAttribute("currentAdvanceFilter", elasticSearchService.currentAdvanceSelection(aq, target));
        }

        /**
         *
         * pagination aid
         * gap = 2 shows page and 2 on each side eg: <- 3, 4, 5, 6, 7 ->
         */
        int maxPageSize;
        switch (pageable.getPageSize()) {
            case 25:
                maxPageSize = 399;
                break;
            case 50:
                maxPageSize = 199;
                break;
            case 100:
                maxPageSize = 99;
                break;
            case 10:
            default:
                maxPageSize = 999;
        }

        int gap = 2;
        int currentPageIncrement = 0;
        int currentPageDecrement = 1;
        int numberAllowedPages = Math.min(maxPageSize, numberOfPages);
        int currentPage = Math.min(pageable.getPageNumber(), numberAllowedPages);

        int firstPageNumber = Math.max(currentPage - gap, 0);
        int lastPageNumber = Math.min(currentPage + gap, numberAllowedPages);

        if(currentPage - firstPageNumber < gap && numberAllowedPages > gap * gap){
            lastPageNumber =  gap * gap;
        }
        if(lastPageNumber - currentPage < gap && numberAllowedPages > gap * gap){
            firstPageNumber =  numberAllowedPages - gap * gap;
        }
        currentPageIncrement = currentPage + 1;
        if (currentPage != 0) {
            currentPageDecrement = currentPage - 1;
        }        

        model.addAttribute("pageable", pageable);
        model.addAttribute("maxPageSize", maxPageSize);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("currentPageI", currentPageIncrement);
        model.addAttribute("currentPageD", currentPageDecrement);

        switch (target) {
            case "researcher":
                rpn = currentPage;
                break;
            case "funding":
                fpn = currentPage;
                break;
            case "company":
                cpn = currentPage;
                break;
        }
        model.addAttribute("rpn", rpn);
        model.addAttribute("fpn", fpn);
        model.addAttribute("cpn", cpn);
        model.addAttribute("numberOfPages", numberOfPages);
        model.addAttribute("firstPageNumber", firstPageNumber);
        model.addAttribute("lastPageNumber", lastPageNumber);

        return "searchResult2";
    }

    private static ResponseEntity<Map<String, String>> formErrorResponseEntity(String msg, HttpStatus httpStatus) {
        System.out.println("inside error");
        System.out.println("Error Response: " + msg);
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", msg);
        errorResponse.put("status", String.valueOf(httpStatus.value()));
        return new ResponseEntity<>(errorResponse, httpStatus);
    }

    @GetMapping(value = "/search/researchers", produces = "application/json")
    @Operation(
            summary = "Get all researchers, based on various combinations of search criteria.",
            description = "This API returns the list of researchers from elastic search, based on input search criteria"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SimplifiedResearcherDocument.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> searchResearcher(
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "Value for the attribute. Defaults to empty string ''.", schema = @Schema(implementation = String.class)) String value,
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "filterQuery - must be comma separated (Example: summary.forSubjectCodes:31,summary.seoSubjectCodes:1006,currentOrganisationName:Australian National University,countryCodes:au,stateCodes:act). Defaults to '' if not provided. And 'filterQuery' only works with attribute: all-fields.", schema = @Schema(implementation = String.class)) String filterQuery,
            @RequestParam(required = false, defaultValue = "1") @Parameter(in = ParameterIn.QUERY, description = "'Page Number' of Search Results. Starts from 1. Defaults to page number 1", schema = @Schema(implementation = Integer.class)) int pageNumber,
            @RequestParam(required = false, defaultValue = "10") @Parameter(in = ParameterIn.QUERY, description = "'Page Size' is number of results in one Page. Defaults to page size of 10. Maximum limit is 50 for Swagger-UI requests and 250 for CURL / Other kind of requests.", schema = @Schema(implementation = Integer.class)) int pageSize,
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "Advanced Search Query Options - must be comma separated (Example: research-topic:Biological Sciences,firstName:David,lastName:Edwards,publications.title:geospatial). Defaults to '' if not provided.", schema = @Schema(implementation = String.class)) String advancedSearchQuery,
            @RequestHeader(value = "User-Agent", defaultValue = "") @Parameter(hidden = true) String userAgent
    ) {
        try {
            if (pageNumber < 1 || pageSize < 1) {
                return formErrorResponseEntity("Page number and page size must be greater than 0.", HttpStatus.BAD_REQUEST);
            }

            // Limit page size (50) for Swagger UI
            log.debug("userAgent == "+userAgent);
            boolean isBrowser = isBrowser(userAgent);
            if (isBrowser && pageSize > 50) {
                return formErrorResponseEntity("Page size cannot be greater than 50 for Swagger UI requests.", HttpStatus.BAD_REQUEST);
            } else if (pageSize > 250) {
                return formErrorResponseEntity("Page size cannot be greater than 250.", HttpStatus.BAD_REQUEST);
            }

            Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
            SearchHits<ResearcherDocument> searchHits = elasticSearchService.findResearchers(value, filterQuery, advancedSearchQuery, pageable, false);
            List<SimplifiedResearcherDocument> results = new ArrayList<>();
            log.debug(String.format("Found %d", searchHits.getTotalHits()));
            searchHits.forEach(searchHit -> {
                ResearcherDocument original = searchHit.getContent();
                SimplifiedResearcherDocument simplified = getSimplifiedResearcherDocument(original);
                results.add(simplified);
            });

            ResearcherSearchResponse response = new ResearcherSearchResponse();
            response.setTotalResults(searchHits.getTotalHits());
            response.setCurrentPage(pageable.getPageNumber() + 1);
            response.setFrom((int) pageable.getOffset());
            response.setSize(pageable.getPageSize());
            response.setResults(results);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("An error occurred: ", e);
            return formErrorResponseEntity("An internal error occurred while processing the request.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    @GetMapping(value = "/search/organisations", produces = "application/json")
    @Operation(
            summary = "Get all organisations, based on various combinations of search criteria.",
            description = "This API returns the list of organisations from elastic search, based on input search criteria"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SimplifiedOrganisationDocument.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> searchOrganisation(
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "Value for the attribute. Defaults to empty string ''.", schema = @Schema(implementation = String.class)) String value,
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "filterQuery - must be comma separated (Example: summary.forSubjectCodes:31,summary.seoSubjectCodes:1006,countryCodes:au,stateCodes:act). Defaults to '' if not provided. And 'filterQuery' only works with attribute: all-fields.", schema = @Schema(implementation = String.class)) String filterQuery,
            @RequestParam(required = false, defaultValue = "1") @Parameter(in = ParameterIn.QUERY, description = "'Page Number' of Search Results. Starts from 1. Defaults to page number 1.", schema = @Schema(implementation = Integer.class)) int pageNumber,
            @RequestParam(required = false, defaultValue = "10") @Parameter(in = ParameterIn.QUERY, description = "'Page Size' is number of results in one Page. Defaults to page size of 10. Maximum limit is 50 for Swagger-UI requests and 250 for CURL / Other kind of requests.", schema = @Schema(implementation = Integer.class)) int pageSize,
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "Advanced Search Query Options - must be comma separated (Example: research-topic:Biological Sciences,stateCodes:act,type:abr[Options - 'abr' or 'others']). Defaults to '' if not provided.", schema = @Schema(implementation = String.class)) String advancedSearchQuery,
            @RequestHeader(value = "User-Agent", defaultValue = "") @Parameter(hidden = true) String userAgent
    ) {
        try {

            if (pageNumber < 1 || pageSize < 1) {
                return formErrorResponseEntity("Page number and page size must be greater than 0.", HttpStatus.BAD_REQUEST);
            }

            // Limit page size (50) for Swagger UI
            log.debug("userAgent == "+userAgent);
            boolean isBrowser = isBrowser(userAgent);
            if (isBrowser && pageSize > 50) {
                return formErrorResponseEntity("Page size cannot be greater than 50 for Swagger UI requests.", HttpStatus.BAD_REQUEST);
            } else if (pageSize > 250) {
                return formErrorResponseEntity("Page size cannot be greater than 250.", HttpStatus.BAD_REQUEST);
            }

            Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
            SearchHits<OrganisationDocument> searchHits = elasticSearchService.findOrganisations(value, filterQuery, advancedSearchQuery, pageable, false);

            List<SimplifiedOrganisationDocument> results = new ArrayList<>();
            log.debug(String.format("Found %d", searchHits.getTotalHits()));
            searchHits.forEach(searchHit -> {
                OrganisationDocument original = searchHit.getContent();
                SimplifiedOrganisationDocument simplified = getSimplifiedOrganisationDocument(original);
                results.add(simplified);
            });

            OrganisationSearchResponse response = new OrganisationSearchResponse();
            response.setTotalResults(searchHits.getTotalHits());
            response.setCurrentPage(pageable.getPageNumber() + 1);
            response.setFrom((int) pageable.getOffset());
            response.setSize(pageable.getPageSize());
            response.setResults(results);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("An error occurred: ", e);
            return formErrorResponseEntity("An internal error occurred while processing the request.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping(value = "/search/grants", produces = "application/json")
    @Operation(
            summary = "Get all grants, based on various combinations of search criteria.",
            description = "This API returns the list of grants from elastic search, based on input search criteria"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(mediaType = "application/json", schema = @Schema(implementation = GrantSearchResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> searchGrants(
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "Value for the attribute. Defaults to empty string ''.", schema = @Schema(implementation = String.class)) String value,
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "filterQuery - must be comma separated (Example: summary.forSubjectCodes:31,summary.seoSubjectCodes:970106,funder:Australian Research Council,status:Active [Options - 'Active' or 'Closed' or 'Not yet accepted'],fundingScheme:Linkage Infrastructure Equipment and Facilities,fundingAmount:390000.0,countryCodes:au,stateCodes:act). Defaults to '' if not provided. And 'filterQuery' only works with attribute: all-fields.", schema = @Schema(implementation = String.class)) String filterQuery,
            @RequestParam(required = false, defaultValue = "1") @Parameter(in = ParameterIn.QUERY, description = "'Page Number' of Search Results. Starts from 1. Defaults to page number 1.", schema = @Schema(implementation = Integer.class)) int pageNumber,
            @RequestParam(required = false, defaultValue = "10") @Parameter(in = ParameterIn.QUERY, description = "'Page Size' is number of results in one Page. Defaults to page size of 10. Maximum limit is 50 for Swagger-UI requests and 250 for CURL / Other kind of requests.", schema = @Schema(implementation = Integer.class)) int pageSize,
            @RequestParam(required = false, defaultValue = "") @Parameter(in = ParameterIn.QUERY, description = "Advanced Search Query Options - must be comma separated (Example: research-topic:Biological Sciences,status:Active[Options - 'Active' or 'Closed' or 'Not yet Accepted']). Defaults to '' if not provided.", schema = @Schema(implementation = String.class)) String advancedSearchQuery,
            @RequestHeader(value = "User-Agent", defaultValue = "") @Parameter(hidden = true) String userAgent
    ) {
        try {
            if (pageNumber < 1 || pageSize < 1) {
                return formErrorResponseEntity("Page number and page size must be greater than 0.", HttpStatus.BAD_REQUEST);
            }

            // Limit page size (50) for Swagger UI
            log.debug("userAgent == "+userAgent);
            boolean isBrowser = isBrowser(userAgent);
            if (isBrowser && pageSize > 50) {
                return formErrorResponseEntity("Page size cannot be greater than 50 for Swagger UI requests.", HttpStatus.BAD_REQUEST);
            } else if (pageSize > 250) {
                return formErrorResponseEntity("Page size cannot be greater than 250.", HttpStatus.BAD_REQUEST);
            }

            Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
            SearchHits<GrantDocument> searchHits = elasticSearchService.findGrants(value, filterQuery, advancedSearchQuery, pageable, false);

            List<SimplifiedGrantDocument> results = new ArrayList<>();
            log.debug(String.format("Found %d", searchHits.getTotalHits()));
            searchHits.forEach(searchHit -> {
                GrantDocument original = searchHit.getContent();
                SimplifiedGrantDocument simplified = getSimplifiedGrantDocument(original);
                results.add(simplified);
            });

            GrantSearchResponse response = new GrantSearchResponse();
            response.setTotalResults(searchHits.getTotalHits());
            response.setCurrentPage(pageable.getPageNumber() + 1);
            response.setFrom((int) pageable.getOffset());
            response.setSize(pageable.getPageSize());
            response.setResults(results);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("An error occurred: ", e);
            return formErrorResponseEntity("An internal error occurred while processing the request.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    @GetMapping(value = "/search/{target}/{id}", produces = "application/json")
    @Operation(
            summary = "Get a record or document by ID and target type.",
            description = "This API returns a document or record from elastic search based on the provided ID and target type (researcher, grant, organisation)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400", description = "Invalid input parameters"),
            @ApiResponse(responseCode = "404", description = "Record or Document not found!"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> searchByID(
            @PathVariable("id") @Parameter(description = "ID of the record or document to be fetched", schema = @Schema(implementation = String.class)) String id,
            @PathVariable("target") @Parameter(description = "Target type (researcher, grant, organisation)", schema = @Schema(implementation = String.class)) String target
    ) {
        try {
            if (id == null || id.isEmpty() || target == null || target.isEmpty()) {
                return formErrorResponseEntity("ID and target must be provided.", HttpStatus.BAD_REQUEST);
            }

            Optional<?> document = elasticSearchService.getByIdAndTarget(id, target);

            if (document.isPresent()) {
                Object simplifiedDocument;
                switch (target.toLowerCase()) {
                    case "researcher":
                        simplifiedDocument = getSimplifiedResearcherDocument((ResearcherDocument) document.get());
                        break;
                    case "grant":
                        simplifiedDocument = getSimplifiedGrantDocument((GrantDocument) document.get());
                        break;
                    case "organisation":
                        simplifiedDocument = getSimplifiedOrganisationDocument((OrganisationDocument) document.get());
                        break;
                    default:
                        return formErrorResponseEntity("Invalid target type.", HttpStatus.BAD_REQUEST);
                }
                return ResponseEntity.ok(simplifiedDocument);
            } else {
                return formErrorResponseEntity("Record or Document not found.", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            log.error("An error occurred: ", e);
            return formErrorResponseEntity("An internal error occurred while processing the request.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @NotNull
    private static SimplifiedResearcherDocument getSimplifiedResearcherDocument(ResearcherDocument original) {
        SimplifiedResearcherDocument simplified = new SimplifiedResearcherDocument();
        simplified.setId(original.getId());
        simplified.setFullName(original.getFullName());
        simplified.setFirstName(original.getFirstName());
        simplified.setLastName(original.getLastName());
        simplified.setOrcid(original.getOrcid());
        simplified.setScopusAuthorId(original.getScopusAuthorId());
        simplified.setPublicationTitles(original.getPublicationTitles());
        simplified.setSummary(original.getSummary());
        simplified.setPublications(original.getPublications());
        simplified.setCurrentOrganisationName(original.getCurrentOrganisationName());
        simplified.setUrl(original.getUrl());
        simplified.setKey(original.getKey());
        simplified.setLastUpdated(original.getLastUpdated());
        simplified.setSource(original.getSource());
        simplified.setType(original.getType());
        simplified.setStatus(original.getStatus());
        simplified.setParentRelationshipType(original.getParentRelationshipType());
        simplified.setCurrent(original.isCurrent());
        simplified.setStartDate(original.getStartDate());
        simplified.setEndDate(original.getEndDate());
        simplified.setCountries(original.getCountries());
        simplified.setCountryCodes(original.getCountryCodes());
        simplified.setCities(original.getCities());
        simplified.setStateCodes(original.getStateCodes());
        simplified.setSuburbs(original.getSuburbs());
        simplified.setStates(original.getStates());
        simplified.setLocation(original.getLocation());
        simplified.setLocations(original.getLocations());

        // Set nested grant and organisation IDs
        if (original.getGrants() != null) {
            List<String> grantIds = original.getGrants().stream()
                    .map(NestedGrantDocument::getId)
                    .collect(Collectors.toList());
            simplified.setGrantIds(grantIds);
        }

        if (original.getOrganisations() != null) {
            List<String> organisationIds = original.getOrganisations().stream()
                    .map(NestedOrganisationDocument::getId)
                    .collect(Collectors.toList());
            simplified.setOrganisationIds(organisationIds);
        }
        return simplified;
    }

    @NotNull
    private static SimplifiedGrantDocument getSimplifiedGrantDocument(GrantDocument original) {
        SimplifiedGrantDocument simplified = new SimplifiedGrantDocument();
        simplified.setId(original.getId());
        simplified.setTitle(original.getTitle());
        simplified.setFunder(original.getFunder());
        simplified.setGrantId(original.getGrantId());
        simplified.setFundingScheme(original.getFundingScheme());
        simplified.setFundingAmount(original.getFundingAmount());
        simplified.setParticipantList(original.getParticipantList());
        simplified.setGrantSummary(original.getGrantSummary());
        simplified.setGrantStatement(original.getGrantStatement());
        simplified.setSummary(original.getSummary());
        simplified.setUrl(original.getUrl());
        simplified.setKey(original.getKey());
        simplified.setLastUpdated(original.getLastUpdated());
        simplified.setSource(original.getSource());
        simplified.setType(original.getType());
        simplified.setStatus(original.getStatus());
        simplified.setParentRelationshipType(original.getParentRelationshipType());
        simplified.setCurrent(original.isCurrent());
        simplified.setStartDate(original.getStartDate());
        simplified.setEndDate(original.getEndDate());
        simplified.setCountries(original.getCountries());
        simplified.setCountryCodes(original.getCountryCodes());
        simplified.setCities(original.getCities());
        simplified.setStateCodes(original.getStateCodes());
        simplified.setSuburbs(original.getSuburbs());
        simplified.setStates(original.getStates());
        simplified.setLocation(original.getLocation());
        simplified.setLocations(original.getLocations());

        // Set nested researcher and organisation IDs
        if (original.getResearchers() != null) {
            List<String> researcherIds = original.getResearchers().stream()
                    .map(NestedResearcherDocument::getId)
                    .collect(Collectors.toList());
            simplified.setResearcherIds(researcherIds);
        }

        if (original.getOrganisations() != null) {
            List<String> organisationIds = original.getOrganisations().stream()
                    .map(NestedOrganisationDocument::getId)
                    .collect(Collectors.toList());
            simplified.setOrganisationIds(organisationIds);
        }
        return simplified;
    }

    @NotNull
    private static SimplifiedOrganisationDocument getSimplifiedOrganisationDocument(OrganisationDocument original) {
        SimplifiedOrganisationDocument simplified = new SimplifiedOrganisationDocument();
        simplified.setId(original.getId());
        simplified.setName(original.getName());
        simplified.setAbn(original.getAbn());
        simplified.setDoi(original.getDoi());
        simplified.setAddress(original.getAddress());
        simplified.setSummary(original.getSummary());
        simplified.setUrl(original.getUrl());
        simplified.setKey(original.getKey());
        simplified.setLastUpdated(original.getLastUpdated());
        simplified.setSource(original.getSource());
        simplified.setType(original.getType());
        simplified.setStatus(original.getStatus());
        simplified.setParentRelationshipType(original.getParentRelationshipType());
        simplified.setCurrent(original.isCurrent());
        simplified.setStartDate(original.getStartDate());
        simplified.setEndDate(original.getEndDate());
        simplified.setCountries(original.getCountries());
        simplified.setCountryCodes(original.getCountryCodes());
        simplified.setCities(original.getCities());
        simplified.setStateCodes(original.getStateCodes());
        simplified.setSuburbs(original.getSuburbs());
        simplified.setStates(original.getStates());
        simplified.setLocation(original.getLocation());
        simplified.setLocations(original.getLocations());

        // Set nested researcher, grant, and organisation IDs
        if (original.getResearchers() != null) {
            List<String> researcherIds = original.getResearchers().stream()
                    .map(NestedResearcherDocument::getId)
                    .collect(Collectors.toList());
            simplified.setResearcherIds(researcherIds);
        }

        if (original.getGrants() != null) {
            List<String> grantIds = original.getGrants().stream()
                    .map(NestedGrantDocument::getId)
                    .collect(Collectors.toList());
            simplified.setGrantIds(grantIds);
        }

        if (original.getOrganisations() != null) {
            List<String> organisationIds = original.getOrganisations().stream()
                    .map(NestedOrganisationDocument::getId)
                    .collect(Collectors.toList());
            simplified.setOrganisationIds(organisationIds);
        }

        // Set instruments
        simplified.setInstruments(original.getInstruments());
        return simplified;
    }

    public boolean isBrowser(String userAgent) {
        if (userAgent == null) {
            return false;
        }
        String userAgentLowerCase = userAgent.toLowerCase();
        for (String identifier : browserIdentifiers) {
            if (userAgentLowerCase.contains(identifier)) {
                return true;
            }
        }
        return false;
    }
}
