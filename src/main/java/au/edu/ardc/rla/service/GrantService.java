package au.edu.ardc.rla.service;

import au.edu.ardc.rla.elastic.GrantDocument;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public interface GrantService {


    public Optional<GrantDocument> findById(String id);
    public Optional<GrantDocument> findDistinctFirstByid(String id);
    public Optional<GrantDocument> getById(String id);

    public long count();
}
