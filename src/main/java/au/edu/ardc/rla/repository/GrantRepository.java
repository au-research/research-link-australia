package au.edu.ardc.rla.repository;

import au.edu.ardc.rla.elastic.GrantDocument;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GrantRepository extends ElasticsearchRepository<GrantDocument, String> {


    Optional<GrantDocument> findDistinctFirstById(String id);

    @NotNull
    Optional<GrantDocument> getById(@NotNull String id);

    @NotNull
    Optional<GrantDocument> findById(@NotNull String id);

}



