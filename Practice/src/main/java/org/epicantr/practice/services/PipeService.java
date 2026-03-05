package org.epicantr.practice.services;

import org.epicantr.practice.entities.Pipe;
import org.epicantr.practice.repositories.PipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PipeService {

    private final PipeRepository pipeRepository;

    @Autowired
    public PipeService(PipeRepository pipeRepository) {
        this.pipeRepository = pipeRepository;
    }

    public List<Pipe> findAll() {
        return pipeRepository.findAll();
    }

    public Optional<Pipe> findById(Integer id) {
        return pipeRepository.findById(id);
    }

    public Pipe save(Pipe pipe) {
        return pipeRepository.save(pipe);
    }

    public Pipe update(Integer id, Pipe pipe) {
        if (pipeRepository.existsById(id)) {
            pipe.setId(id);
            return pipeRepository.save(pipe);
        }
        throw new RuntimeException("Pipe not found with id: " + id);
    }

    public void deleteById(Integer id) {
        pipeRepository.deleteById(id);
    }

    public boolean existsById(Integer id) {
        return pipeRepository.existsById(id);
    }
}

