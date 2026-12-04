package au.edu.ardc.rla.service.impl;

import au.edu.ardc.rla.elastic.OrganisationDocument;
import au.edu.ardc.rla.repository.OrganisationRepository;
import au.edu.ardc.rla.service.OrganisationService;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class DefaultOrganisationService implements OrganisationService {

    private final OrganisationRepository organisationRepository;

    public DefaultOrganisationService(OrganisationRepository organisationRepository) {
        this.organisationRepository = organisationRepository;
    }

    @Override
    public Optional<OrganisationDocument> findById(String id) {
        return organisationRepository.findById(id);
    }

    @Override
    public Optional<OrganisationDocument> getById(String id) {
        return organisationRepository.findById(id);
    }
    @Override
    public Optional<OrganisationDocument> findDistinctFirstById(String id) {
        return organisationRepository.findById(id);
    }

    @Override
    public long count(){
        return organisationRepository.count();
    }

}
