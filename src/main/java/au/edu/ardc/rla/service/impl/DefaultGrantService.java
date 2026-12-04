package au.edu.ardc.rla.service.impl;

import au.edu.ardc.rla.elastic.GrantDocument;
import au.edu.ardc.rla.repository.GrantRepository;
import au.edu.ardc.rla.service.GrantService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DefaultGrantService implements GrantService {

    private final GrantRepository grantRepository;

    public DefaultGrantService(GrantRepository grantRepository) {
        this.grantRepository = grantRepository;
    }

    @Override
    public Optional<GrantDocument> findById(String id) {
        return grantRepository.findById(id);
    }

    @Override
    public Optional<GrantDocument> getById(String id) {
        return grantRepository.findById(id);
    }
    @Override
    public Optional<GrantDocument> findDistinctFirstByid(String id) {
        return grantRepository.findById(id);
    }

    @Override
    public long count(){
        return grantRepository.count();
    }

}
