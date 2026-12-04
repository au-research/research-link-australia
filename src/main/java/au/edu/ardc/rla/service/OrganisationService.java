package au.edu.ardc.rla.service;


import au.edu.ardc.rla.elastic.OrganisationDocument;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface OrganisationService {


    public Optional<OrganisationDocument> findById(String id);
    public Optional<OrganisationDocument> findDistinctFirstById(String id);
    public Optional<OrganisationDocument> getById(String id);

    public long count();
}
