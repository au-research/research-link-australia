package au.edu.ardc.rla.repository;

import au.edu.ardc.rla.elastic.OrganisationDocument;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrganisationRepository extends ElasticsearchRepository<OrganisationDocument, String> {


    Optional<OrganisationDocument> findDistinctFirstById(String id);

    @NotNull
    Optional<OrganisationDocument> getById(@NotNull String id);

    @NotNull
    Optional<OrganisationDocument> findById(@NotNull String id);

}



