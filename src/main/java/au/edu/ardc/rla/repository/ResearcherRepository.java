package au.edu.ardc.rla.repository;

import au.edu.ardc.rla.elastic.ResearcherDocument;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResearcherRepository extends ElasticsearchRepository<ResearcherDocument, String> {


    Optional<ResearcherDocument> findDistinctFirstByOrcid(String orcid);

    @NotNull
    Optional<ResearcherDocument> getById(@NotNull String id);

    @NotNull
    Optional<ResearcherDocument> findById(@NotNull String id);

}



