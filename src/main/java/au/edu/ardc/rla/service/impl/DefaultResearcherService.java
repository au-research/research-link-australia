package au.edu.ardc.rla.service.impl;

import au.edu.ardc.rla.elastic.ResearcherDocument;
import au.edu.ardc.rla.repository.ResearcherRepository;
import au.edu.ardc.rla.service.ResearcherService;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DefaultResearcherService implements ResearcherService {

    private final ResearcherRepository researcherRepository;

    public DefaultResearcherService(ResearcherRepository researcherRepository) {
        this.researcherRepository = researcherRepository;
    }

    @Override
    public Optional<ResearcherDocument> findById(String id) {
        return researcherRepository.findById(id);
    }

    @Override
    public Optional<ResearcherDocument> getById(String id) {
        return researcherRepository.findById(id);
    }
    @Override
    public Optional<ResearcherDocument> findDistinctFirstByOrcid(String id) {
        return researcherRepository.findById(id);
    }

    @Override
    public long count(){
        return researcherRepository.count();
    }

}
