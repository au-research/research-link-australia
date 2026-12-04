package au.edu.ardc.rla.service;

import au.edu.ardc.rla.config.ApplicationProperties;
import au.edu.ardc.rla.elastic.*;
import au.edu.ardc.rla.model.AggregationResult;
import au.edu.ardc.rla.model.Bucket;
import au.edu.ardc.rla.model.Facet;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.index.query.*;
import org.apache.commons.lang3.ArrayUtils;
import org.elasticsearch.search.aggregations.*;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.clients.elasticsearch7.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.IndicesOptions;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.*;

import static org.elasticsearch.index.query.QueryBuilders.*;

@Service
public class ElasticSearchService {
    private static final Logger logger = LoggerFactory.getLogger(ElasticSearchService .class);

    final VocabService vocabService;
    final ApplicationProperties applicationProperties;
    final ElasticsearchOperations elasticsearchOperations;


    final ResearcherService researcherService;

    final GrantService grantService;

    final OrganisationService organisationService;

    public ElasticSearchService(VocabService vocabService, ApplicationProperties applicationProperties, ElasticsearchOperations elasticsearchOperations, ResearcherService researcherService, GrantService grantService, OrganisationService organisationService) {
        this.vocabService = vocabService;
        this.applicationProperties = applicationProperties;
        this.elasticsearchOperations = elasticsearchOperations;
        this.researcherService = researcherService;
        this.grantService = grantService;
        this.organisationService = organisationService;
    }

    public Map<String, String> currentSelection (String q, String fq, String target) {
        int counter;
        String[] filterQueries = fq.split(",(?! )");
        Map<String, String> currentFilter = new HashMap<String, String>();
        if (!q.isEmpty()){
            currentFilter.put(q,"q");
        }
        if(filterQueries.length > 0){
            for (counter = 0; counter < filterQueries.length; counter++) {

                //remove filterQueries[counter] from the fq and put in "fq"
                String fqNew = getNewFilterQuery(filterQueries, counter);
                // add facet labels
                Map<String, String> facetMap = getFacetMap();
                DecimalFormat df = new DecimalFormat("###,###,###,###");
                df.setMaximumFractionDigits(0);
                String[] fQuery = filterQueries[counter].split(":"); logger.debug(fQuery[0]);

                if(fQuery.length > 1) {
                    /** RLADEV-173 (internal ticket):
                     * switched to keyWord summary.subjectLabels
                    if(fQuery[0].equals("summary.forSubjectCodes")) {
                        currentFilter.put(facetMap.get(fQuery[0]) + " : " + vocabService.getVocabForNotation(fQuery[1],"FOR").getLabel(), fqNew);
                    }
                    else if(fQuery[0].equals("summary.seoSubjectCodes")) {
                        currentFilter.put(facetMap.get(fQuery[0]) + " : " + vocabService.getVocabForNotation(fQuery[1],"SEO").getLabel(), fqNew);
                    }**/
                    switch (fQuery[0]) {
                        case "research-topic":
                        case "summary.subjects":
                            currentFilter.put("Research Topic" + " : " + fQuery[1], fqNew);
                            break;
                        case "summary.totalFunding":
                        case "fundingAmount":
                            currentFilter.put(facetMap.get(fQuery[0]) + " : " + String.format("$%s", df.format(Double.parseDouble(fQuery[1]))), fqNew);
                            break;
                        case "countryCodes":
                            // get the country name
                            String countryName = this.vocabService.getCountryName(fQuery[1].toUpperCase());
                            if (countryName != null) {
                                currentFilter.put(facetMap.get(fQuery[0]) + " : " + countryName, fqNew);
                            } else {
                                currentFilter.put(facetMap.get(fQuery[0]) + " : " + fQuery[1], fqNew);
                            }
                            break;
                        case "stateCodes":
                            currentFilter.put(facetMap.get(fQuery[0]) + " : " + fQuery[1].toUpperCase(), fqNew);
                            break;
                        default:
                            currentFilter.put(facetMap.get(fQuery[0]) + " : " + fQuery[1], fqNew);
                            break;
                    }

                }
            }
        }
        return currentFilter;
    }
    public Map<String, String> currentAdvanceSelection (String aq, String target) {
        int counter;
        Map<String, String> currentFilter = new HashMap<String, String>();
        String[] advanceQueries = aq.split(",(?! )");


        if(advanceQueries.length > 0 && !aq.isEmpty()){
            for (counter = 0; counter < advanceQueries.length; counter++) {
                String aqNew = getNewFilterQuery(advanceQueries, counter);
                //logger.debug("advanceQueries[counter]: "+advanceQueries[counter]);
                String[] fQuery = advanceQueries[counter].split(":");

                switch (fQuery[0]) {
                    case "firstName":
                        currentFilter.put("First Name" + " : " + fQuery[1], aqNew);
                        break;
                    case "lastName":
                        currentFilter.put("Last Name" + " : " + fQuery[1], aqNew);
                        break;
                    case "publications.title":
                        currentFilter.put("Publication Title" + " : " + fQuery[1], aqNew);
                        break;
                    case "research-topic":
                    case "summary.subjects":
                        currentFilter.put("Research Topic" + " : " + fQuery[1], aqNew);
                        break;
                    case "stateCodes":
                        currentFilter.put("Location" + " : " + fQuery[1], aqNew);
                        break;
                    case "abrTypeRaw":
                        currentFilter.put("Organisation Type" + " : " + fQuery[1], aqNew);
                        break;
                    case "status":
                        currentFilter.put("Funding Status" + " : " + fQuery[1], aqNew);
                        break;
                    default:
                        currentFilter.put(fQuery[0] + " : " + fQuery[1], aqNew);
                        break;
                }
            }
        }

        return currentFilter;
    }

    private String getNewFilterQuery(String[] filterQueries, int toBeRemoved){
        int counter;
        String newFilter = "";
        ArrayList<String> newFilters = new ArrayList<String>();
        String removeEntries = filterQueries[toBeRemoved].trim();
        for (counter = 0; counter < filterQueries.length; counter++) {
            // don't add the current one
            if(!filterQueries[counter].trim().equals(removeEntries)){
                newFilters.add(filterQueries[counter]);
            }
        }
        if(!newFilters.isEmpty()){
            // return all the current filters as comma separated string
            return String.join(",", newFilters);
        }
        // or empty
        return newFilter;
    }

    private Map<String, String> getFacetMap(){
        Map<String, String> facetMap = new HashMap<String, String>();

        int counter;
        // get all the facets in case there was switch between researchers and companies and grants
        String[] facets = applicationProperties.getPortalFacetResearcher();
        String[] oFacet = applicationProperties.getPortalFacetOrganisation();
        String[] gFacet = applicationProperties.getPortalFacetGrant();
        facets = (String[]) ArrayUtils.addAll(facets , oFacet);
        facets = (String[]) ArrayUtils.addAll(facets , gFacet);

        for (counter = 0; counter < facets.length; counter++) {
            String[] facet = facets[counter].split(":");
            if(!facetMap.containsKey(facet[1])){
                facetMap.put(facet[1], facet[0]);
            }
        }

        return facetMap;
    }

    private BoolQueryBuilder getBoolQuery(String target, String text, String filterQuery, String advancedSearchQuery) {
        logger.debug("##################  "+ target +"  ########################");
        logger.debug("Inside getSimpleQueryString function..");
        logger.debug("target == " + target);
        logger.debug("text == " + text);
        logger.debug("filterQuery == " + filterQuery);
        logger.debug("advancedSearchQuery == " + advancedSearchQuery);

        String filters = String.format("%s,%s", advancedSearchQuery, filterQuery).replaceAll("^,|,$", "").trim();

        BoolQueryBuilder boolQuery = boolQuery();
        BoolQueryBuilder innerBoolQuery = boolQuery();

        Map<String, Float> fields = new HashMap<>();

        if (!text.isEmpty()){
            switch (target) {
                case "researcher":
                    fields.put("orcid", 1.0f);
                    fields.put("key", 1.0f);
                    fields.put("summary.subjects", 1.0f);
                    fields.put("firstName", 1.0f);
                    fields.put("lastName", 1.0f);
                    fields.put("fullName", 1.0f);
                    fields.put("summary.forSubjectCodes", 1.0f);

                    // Create a nested query for search on publications
                    BoolQueryBuilder nestedBoolQuery = QueryBuilders.boolQuery();
                    Map<String, Float> nestedFields = new HashMap<>();
                    nestedFields.put("publications.title", 1.0f);
                    nestedFields.put("publications.abstract", 1.0f);

                    SimpleQueryStringBuilder nestedSimpleQuery = QueryBuilders.simpleQueryStringQuery(text)
                            .fields(nestedFields)
                            .defaultOperator(Operator.AND);
                        nestedBoolQuery.must(nestedSimpleQuery);
                    NestedQueryBuilder nestedQuery = QueryBuilders.nestedQuery("publications", nestedBoolQuery, ScoreMode.Max);
                    innerBoolQuery.should(nestedQuery);
                    break;
                case "organisation":
                    fields.put("doi", 1.0f);
                    fields.put("key", 1.0f);
                    fields.put("name", 1.0f);
                    fields.put("summary.subjects", 1.0f);
                    fields.put("summary.forSubjectCodes", 1.0f);
                    break;
                case "grant":
                    fields.put("title", 1.0f);
                    fields.put("grantSummary", 1.0f);
                    fields.put("key", 1.0f);
                    fields.put("summary.subjects", 1.0f);
                    fields.put("funder", 1.0f);
                    fields.put("summary.forSubjectCodes", 1.0f);
                    break;

                default:
                    break;
            }
            SimpleQueryStringBuilder simpleQuery = QueryBuilders.simpleQueryStringQuery(text)
                    .fields(fields)
                    .defaultOperator(Operator.AND);
            innerBoolQuery.should(simpleQuery);
            boolQuery.must(innerBoolQuery);
        }

        // Form ES boolean query based on input Advanced Search Query
        if(!filters.isEmpty()){
            logger.debug("advancedSearchQuery is not null..");
            int counter;
            String[] asQueries = filters.split(",(?! )");
            if (asQueries.length > 0) {
                for (counter = 0; counter < asQueries.length; counter++) {
                    String[] asQuery = asQueries[counter].split(":");
                    if (asQuery.length == 2) {
                        switch (target) {
                            case "researcher":
                                switch (asQuery[0]) {
                                    case "research-topic":
                                        boolQuery.must(matchPhraseQuery("summary.subjects", asQuery[1]));
                                        break;
                                    case "firstName":
                                        boolQuery.must(matchQuery("firstName", asQuery[1]));
                                        break;
                                    case "lastName":
                                        boolQuery.must(matchQuery("lastName", asQuery[1]));
                                        break;
                                    case "publications.title":
                                        boolQuery.must(nestedQuery("publications",
                                                boolQuery().must(matchPhraseQuery("publications.title", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "status":
                                            boolQuery.must(nestedQuery("grants", boolQuery().must(matchPhraseQuery("grants.status", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "stateCodes":
                                        boolQuery.must(nestedQuery("organisations", boolQuery().must(matchPhraseQuery("organisations.stateCodes", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "abrTypeRaw":
                                            boolQuery.must(nestedQuery("organisations", boolQuery().must(matchPhraseQuery("organisations.abrTypeRaw", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "fundingAmount":
                                    case "summary.fundingAmounts":
                                        boolQuery.must(QueryBuilders.matchQuery("summary.fundingAmounts", asQuery[1]));
                                        break;
                                    case "fundingScheme":
                                        boolQuery.must(nestedQuery("grants", boolQuery().must(matchPhraseQuery("grants.fundingScheme", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "funder":
                                        boolQuery.must(nestedQuery("grants", boolQuery().must(matchPhraseQuery("grants.funder", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "countryCodes":
                                        boolQuery.must(QueryBuilders.matchQuery("countryCodes", asQuery[1]));
                                        break;
                                    default:
                                        boolQuery.must(QueryBuilders.matchQuery(asQuery[0], asQuery[1]));
                                        break;
                                }
                                break;

                            case "organisation":
                                switch (asQuery[0]) {
                                    case "research-topic":
                                        boolQuery.must(matchPhraseQuery("summary.subjects", asQuery[1]));
                                        break;
                                    case "stateCodes":
                                        boolQuery.must(matchPhraseQuery("stateCodes", asQuery[1]));
                                        break;
                                    case "abrTypeRaw":
                                            boolQuery.must(matchPhraseQuery("abrTypeRaw", asQuery[1]));
                                        break;
                                    case "firstName":
                                        boolQuery.must(nestedQuery("researchers", boolQuery().must(matchQuery("researchers.firstName", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "lastName":
                                        boolQuery.must(nestedQuery("researchers", boolQuery().must(matchQuery("researchers.lastName", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "status":
                                            boolQuery.must(nestedQuery("grants", boolQuery().must(matchPhraseQuery("grants.status", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "publications.title":
                                        boolQuery.must(nestedQuery("researchers", boolQuery().must(matchQuery("researchers.publicationTitles", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "fundingAmount":
                                    case "summary.fundingAmounts":
                                        boolQuery.must(QueryBuilders.matchQuery("summary.fundingAmounts", asQuery[1]));
                                        break;
                                    case "fundingScheme":
                                        boolQuery.must(nestedQuery("grants", boolQuery().must(matchPhraseQuery("grants.fundingScheme", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "funder":
                                        boolQuery.must(nestedQuery("grants", boolQuery().must(matchPhraseQuery("grants.funder", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "countryCodes":
                                        boolQuery.must(QueryBuilders.matchQuery("countryCodes", asQuery[1]));
                                        break;
                                    default:
                                        boolQuery.must(QueryBuilders.matchQuery(asQuery[0], asQuery[1]));
                                        break;
                                }
                                break;

                            case "grant":
                                switch (asQuery[0]) {
                                    case "research-topic":
                                        boolQuery.must(matchPhraseQuery("summary.subjects", asQuery[1]));
                                        break;
                                    case "status":
                                            boolQuery.must(matchQuery("status", asQuery[1]));
                                        break;
                                    case "firstName":
                                        boolQuery.must(nestedQuery("researchers", boolQuery().must(matchQuery("researchers.firstName", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "lastName":
                                        boolQuery.must(nestedQuery("researchers", boolQuery().must(matchQuery("researchers.lastName", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "publications.title":
                                        boolQuery.must(nestedQuery("researchers", boolQuery().must(matchQuery("researchers.publicationTitles", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "stateCodes":
                                        boolQuery.must(nestedQuery("organisations", boolQuery().must(matchPhraseQuery("organisations.stateCodes", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "abrTypeRaw":
                                            boolQuery.must(nestedQuery("organisations", boolQuery().must(matchPhraseQuery("organisations.abrTypeRaw", asQuery[1])), ScoreMode.None));
                                        break;
                                    case "fundingAmount":
                                    case "summary.fundingAmounts":
                                        boolQuery.must(QueryBuilders.matchQuery("fundingAmount", asQuery[1]));
                                        break;
                                    case "countryCodes":
                                        boolQuery.must(QueryBuilders.matchQuery("countryCodes", asQuery[1]));
                                        break;
                                    default:
                                        boolQuery.must(QueryBuilders.matchQuery(asQuery[0], asQuery[1]));
                                        break;
                                }
                                break;
                        }
                    }
                }
            }
        }


        if (text.isEmpty() && filters.isEmpty()) {
            boolQuery.must(matchAllQuery());
            boolQuery.should(matchQuery("countryCodes", "AU").boost(1.0f));
        }

        if(!text.isEmpty()) {
            boolQuery.should(matchQuery("countryCodes", "AU").boost(1.0f));
        }


        // Changes related to RLADEV-222, boosting based on currentOrganisationCountryCode of a researcher, when target is 'Researcher'
        /* if("researcher".equalsIgnoreCase(target)){
            boolQuery.should(matchQuery("currentOrganisationCountryCode", "AU").boost(1.1f));
        } else {
            boolQuery.should(matchQuery("countryCodes", "AU").boost(1.1f));
        } */


        logger.debug("boolQuery == \n"+boolQuery.toString());
        return boolQuery;
    }


    public SearchHits<ResearcherDocument> findResearchers(String text, String filterQuery, String advancedSearchQuery,
                                                          Pageable pageable, boolean useSourceFilter){
        logger.debug("################## findResearchers ########################");

        String[] sourceFields = {"id", "fullName", "currentOrganisationName", "orcid", "summary.publicationCount", "summary.grantCount", "summary.vocabs", "grants"};

        NativeSearchQueryBuilder qb = new NativeSearchQueryBuilder()
                .withPageable(pageable)
                .withIndicesOptions(IndicesOptions.LENIENT_EXPAND_OPEN);

        if (useSourceFilter) {
            qb.withSourceFilter(new FetchSourceFilter(sourceFields, null));
        }

        BoolQueryBuilder boolQueryBuilder = getBoolQuery("researcher", text, filterQuery, advancedSearchQuery);

        String[] facetStr = applicationProperties.getPortalFacetResearcher();
        addAggregation(qb, facetStr);
        qb.withTrackTotalHits(true);
        SearchHits<ResearcherDocument> hits = elasticsearchOperations.search(qb.withQuery(boolQueryBuilder).build(), ResearcherDocument.class);
        /**
         *
         * THIS IS A TEMPORARY FIX TO HIDE LLM SUBJECTS FOR RESEARCHERS
         *
         *
         */

        for(SearchHit<ResearcherDocument> searchHit: hits){
            ResearcherDocument researcherDocument = searchHit.getContent();
            // IF NO GRANTS DELETE VOCABS
            if(researcherDocument.getGrants().isEmpty() && !researcherDocument.getSummary().getVocabs().isEmpty()){
                researcherDocument.getSummary().setVocabs(new ArrayList<>());
                researcherDocument.getSummary().setSubjects(new ArrayList<>());
                researcherDocument.getSummary().setForSubjects(new ArrayList<>());
                researcherDocument.getSummary().setForSubjectCodes(new ArrayList<>());

            }else if(!researcherDocument.getSummary().getVocabs().isEmpty()){
                // IF HAS GRANTS BUT ALL IS FOR2020 THEN ALSO 99% they are LLM generated
                boolean hasNonLLMSubjects = false;
                for(Vocab vocab: researcherDocument.getSummary().getVocabs()){
                    if (!vocab.getVersion().equals("2020")) {
                        hasNonLLMSubjects = true;
                        break;
                    }
                }
                if(!hasNonLLMSubjects){
                    researcherDocument.getSummary().setVocabs(new ArrayList<>());
                    researcherDocument.getSummary().setSubjects(new ArrayList<>());
                    researcherDocument.getSummary().setForSubjects(new ArrayList<>());
                    researcherDocument.getSummary().setForSubjectCodes(new ArrayList<>());
                }
            }
        }


        logger.debug(String.format(" %d index found for %s", hits.getSearchHits().size(), text));
        return hits;
    }

    public SearchHits<GrantDocument> findGrants(String text, String filterQuery, String advancedSearchQuery,
                                                Pageable pageable, boolean useSourceFilter){
        logger.debug("################## findGrants ########################");

        String[] sourceFields = {"id", "status", "title", "funder", "fundingAmount", "grantSummary"};

        NativeSearchQueryBuilder qb = new NativeSearchQueryBuilder()
                .withPageable(pageable)
                .withIndicesOptions(IndicesOptions.LENIENT_EXPAND_OPEN);

        if (useSourceFilter) {
            qb.withSourceFilter(new FetchSourceFilter(sourceFields, null));
        }

        BoolQueryBuilder boolQueryBuilder = getBoolQuery("grant", text, filterQuery, advancedSearchQuery);

        String[] facetStr = applicationProperties.getPortalFacetGrant();
        addAggregation(qb, facetStr);
        qb.withTrackTotalHits(true);
        SearchHits<GrantDocument> hits = elasticsearchOperations.search(qb.withQuery(boolQueryBuilder).build(), GrantDocument.class);
        logger.debug(String.format(" %d index found for %s", hits.getSearchHits().size(), text));
        return hits;
    }

    public SearchHits<OrganisationDocument> findOrganisations(String text, String filterQuery, String advancedSearchQuery,
                                                              Pageable pageable, boolean useSourceFilter){
        logger.debug("################## findOrganisations ########################");

        String[] sourceFields = {"id", "abn", "ror", "summary.grantCount", "summary.highestFunding", "name"};

        NativeSearchQueryBuilder qb = new NativeSearchQueryBuilder()
                .withPageable(pageable)
                .withIndicesOptions(IndicesOptions.LENIENT_EXPAND_OPEN);

        if (useSourceFilter) {
            qb.withSourceFilter(new FetchSourceFilter(sourceFields, null));
        }

        BoolQueryBuilder boolQueryBuilder = getBoolQuery("organisation", text, filterQuery, advancedSearchQuery);

        String[] facetStr = applicationProperties.getPortalFacetOrganisation();
        qb.withTrackTotalHits(true);
        addAggregation(qb, facetStr);
        SearchHits<OrganisationDocument> hits = elasticsearchOperations.search(qb.withQuery(boolQueryBuilder).build(), OrganisationDocument.class);
        logger.debug(String.format(" %d index found for %s", hits.getSearchHits().size(), text));
        return hits;
    }

    private void addAggregation(NativeSearchQueryBuilder nativeSearchQueryBuilder, String[] facetStr) {
        int counter;
        if(facetStr != null && facetStr.length > 0) {
            for (counter = 0; counter < facetStr.length; counter++) {
                String[] facet = facetStr[counter].split(":");
                if(facet.length > 1) {
                    nativeSearchQueryBuilder.withAggregations(AggregationBuilders.terms(facet[0]).field(facet[1]).size(applicationProperties.getMaxFacetSize()));
                }
            }
        }
    }

    public long getResearcherCount(String text, String filterQuery, String advancedSearchQuery){
        logger.debug("################## getResearcherCount ########################");
        long researcherCount = 0;
        if(text.isEmpty() && filterQuery.isEmpty() && advancedSearchQuery.isEmpty()) {
            //logger.info("everything is empty..");
            researcherCount = researcherService.count();
        }else{
            NativeSearchQueryBuilder nativeSearchQueryBuilder = new NativeSearchQueryBuilder()
                    .withPageable(EmptyPage.INSTANCE)
                    .withIndicesOptions(IndicesOptions.LENIENT_EXPAND_OPEN);
            BoolQueryBuilder boolQueryBuilder = getBoolQuery("researcher", text, filterQuery, advancedSearchQuery);

            nativeSearchQueryBuilder.withTrackTotalHits(true);
            SearchHits<ResearcherDocument> hits = elasticsearchOperations.search(nativeSearchQueryBuilder.withQuery(boolQueryBuilder).build(), ResearcherDocument.class);
            researcherCount = hits.getTotalHits();
        }
        logger.debug("researcherCount == "+researcherCount);
        return researcherCount;
    }

    public long getGrantCount(String text, String filterQuery, String advancedSearchQuery){
        logger.debug("################## getGrantCount ########################");
        long grantCount = 0 ;
        if(text.isEmpty() && filterQuery.isEmpty() && advancedSearchQuery.isEmpty()) {
            //logger.info("everything is empty..");
            grantCount = grantService.count();
        }else {
            NativeSearchQueryBuilder nativeSearchQueryBuilder = new NativeSearchQueryBuilder()
                    .withPageable(EmptyPage.INSTANCE)
                    .withIndicesOptions(IndicesOptions.LENIENT_EXPAND_OPEN);
            BoolQueryBuilder boolQueryBuilder = getBoolQuery("grant", text, filterQuery, advancedSearchQuery);
            nativeSearchQueryBuilder.withTrackTotalHits(true);
            SearchHits<GrantDocument> hits = elasticsearchOperations.search(nativeSearchQueryBuilder.withQuery(boolQueryBuilder).build(), GrantDocument.class);
            grantCount =  hits.getTotalHits();
        }
        logger.debug("grantCount == "+grantCount);
        return grantCount;
    }

    public long getOrganisationCount(String text, String filterQuery, String advancedSearchQuery){
        logger.debug("################## getOrganisationCount ########################");
        long organisationCount = 0;
        if(text.isEmpty() && filterQuery.isEmpty() && advancedSearchQuery.isEmpty()) {
            //logger.info("everything is empty..");
            organisationCount =organisationService.count();
        }else {
            int counter = 0;
            NativeSearchQueryBuilder nativeSearchQueryBuilder = new NativeSearchQueryBuilder()
                    .withPageable(EmptyPage.INSTANCE)
                    .withIndicesOptions(IndicesOptions.LENIENT_EXPAND_OPEN);
            BoolQueryBuilder boolQueryBuilder = getBoolQuery("organisation", text, filterQuery, advancedSearchQuery);
            nativeSearchQueryBuilder.withTrackTotalHits(true);
            SearchHits<OrganisationDocument> hits = elasticsearchOperations.search(nativeSearchQueryBuilder.withQuery(boolQueryBuilder).build(), OrganisationDocument.class);
            organisationCount = hits.getTotalHits();
        }
        logger.debug("organisationCount == "+organisationCount);
        return organisationCount;
    }

    public Facet[] portalFilters()
    {
        Facet[] filters = new Facet[0];
        String[] filtersStr = applicationProperties.getPortalFilters();
        if(filtersStr != null && filtersStr.length > 0) {
            filters = new Facet[filtersStr.length];
            int counter;
            for (counter = 0; counter < filtersStr.length; counter++) {
                logger.debug(String.format("%d, %s", counter, filtersStr[counter]));
                Facet facet = new Facet(filtersStr[counter]);
                filters[counter] = facet;
            }
        }
        return filters;
    }

    public Facet[] targetFilters()
    {
        Facet[] filters = new Facet[0];
        String[] filtersStr = applicationProperties.getTargetFilters();
        if(filtersStr != null && filtersStr.length > 0) {
            filters = new Facet[filtersStr.length];
            int counter;
            for (counter = 0; counter < filtersStr.length; counter++) {
                logger.debug(String.format("%d, %s", counter, filtersStr[counter]));
                Facet facet = new Facet(filtersStr[counter]);
                filters[counter] = facet;
            }
        }
        return filters;
    }
    public Facet[] advancedSearchResearcher()
    {
        Facet[] filters = new Facet[0];
        String[] filtersStr = applicationProperties.getAdvancedSearchResearcher();
        if(filtersStr != null && filtersStr.length > 0) {
            filters = new Facet[filtersStr.length];
            int counter;
            for (counter = 0; counter < filtersStr.length; counter++) {
                logger.debug(String.format("%d, %s", counter, filtersStr[counter]));
                Facet facet = new Facet(filtersStr[counter]);
                filters[counter] = facet;
            }
        }
        return filters;
    }
    public Facet[] advancedSearchOrganisation()
    {
        Facet[] filters = new Facet[0];
        String[] filtersStr = applicationProperties.getAdvancedSearchOrganisation();
        if(filtersStr != null && filtersStr.length > 0) {
            filters = new Facet[filtersStr.length];
            int counter;
            for (counter = 0; counter < filtersStr.length; counter++) {
                logger.debug(String.format("%d, %s", counter, filtersStr[counter]));
                Facet facet = new Facet(filtersStr[counter]);
                filters[counter] = facet;
            }
        }
        return filters;
    }
    public Facet[] advancedSearchGrant()
    {
        Facet[] filters = new Facet[0];
        String[] filtersStr = applicationProperties.getAdvancedSearchGrant();
        if(filtersStr != null && filtersStr.length > 0) {
            filters = new Facet[filtersStr.length];
            int counter;
            for (counter = 0; counter < filtersStr.length; counter++) {
                logger.debug(String.format("%d, %s", counter, filtersStr[counter]));
                Facet facet = new Facet(filtersStr[counter]);
                filters[counter] = facet;
            }
        }
        return filters;
    }

    public List<AggregationResult> getAggregations(ElasticsearchAggregations aggregations, String target) {
        List<AggregationResult> aggregationResults = new ArrayList<>();
        String[] facetStr = null;
        DecimalFormat df = new DecimalFormat("###,###,###,###");
        df.setMaximumFractionDigits(0);
        switch (target) {
            case "researcher":
                facetStr = applicationProperties.getPortalFacetResearcher();
                break;
            case "funding":
                facetStr = applicationProperties.getPortalFacetGrant();
                break;
            case "company":
                facetStr = applicationProperties.getPortalFacetOrganisation();
                break;
        }

        if(facetStr != null && facetStr.length > 0) {
            int counter;
            for (counter = 0; counter < facetStr.length; counter++) {
                String[] facet = facetStr[counter].split(":");

                if(facet.length > 1)
                {
                    AggregationResult aggregationResult = new AggregationResult();
                    aggregationResult.setField(facet[1]);
                    aggregationResult.setLabel(facet[0]);
                    Terms researchTopics = aggregations.aggregations().get(facet[0]);
                    List<Bucket> bucketList = new ArrayList<>();
                    logger.debug("facet: {} ", facet[1]);
                    for (Terms.Bucket bucket : researchTopics.getBuckets()) {
                        Bucket rlaBucket = new Bucket();
                        rlaBucket.setValue(bucket.getKeyAsString());
                        rlaBucket.setCount(bucket.getDocCount());
                        if(facet[1].equals("summary.fundingAmounts") || facet[1].equals("fundingAmount")){
                            // Format numbers
                            logger.debug("Funding Amount:  " + bucket.getKeyAsString() + " count:" +  bucket.getDocCount());
                            rlaBucket.setLabel(String.format("$%s", df.format(Double.parseDouble(bucket.getKeyAsString()))));
                        }else if(facet[1].equals("stateCodes")){
                            // Capitalise States
                            logger.debug("State Code:  " + bucket.getKeyAsString() + " count:" +  bucket.getDocCount());
                            rlaBucket.setLabel(bucket.getKeyAsString().toUpperCase());
                        }
                        else if(facet[1].equals("countryCodes")){
                            // get the country name
                            logger.debug("Country Code:  " + bucket.getKeyAsString() + " count:" +  bucket.getDocCount());
                            // TODO update the label from the code not "bucket.getKeyAsString()"
                            //String countryName = bucket.getKeyAsString().toUpperCase();
                            String countryName = this.vocabService.getCountryName(bucket.getKeyAsString().toUpperCase());
                            if (countryName != null) {
                                rlaBucket.setLabel(countryName);
                            }else{
                                rlaBucket.setLabel(bucket.getKeyAsString().toUpperCase());
                            }
                        }
                        else{
                            rlaBucket.setLabel(bucket.getKeyAsString());
                        }
                        bucketList.add(rlaBucket);
                    }
                    aggregationResult.setBuckets(bucketList);
                    aggregationResults.add(aggregationResult);
                }
            }
            return aggregationResults;
        }
        return aggregationResults;
    }

    public Optional<?> getByIdAndTarget(String id, String target) {
        switch (target.toLowerCase()) {
            case "researcher":
                return researcherService.getById(id);
            case "grant":
                return grantService.getById(id);
            case "organisation":
                return organisationService.getById(id);
            default:
                return Optional.empty();
        }
    }
}
