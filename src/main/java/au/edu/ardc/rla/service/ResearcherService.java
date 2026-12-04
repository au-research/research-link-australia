package au.edu.ardc.rla.service;

import au.edu.ardc.rla.elastic.ResearcherDocument;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface ResearcherService {


    public Optional<ResearcherDocument> findById(String name);
    public Optional<ResearcherDocument> findDistinctFirstByOrcid(String name);

    public Optional<ResearcherDocument> getById(String id);

    public long count();
}
