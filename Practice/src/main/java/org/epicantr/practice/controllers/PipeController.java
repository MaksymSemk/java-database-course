package org.epicantr.practice.controllers;

import org.epicantr.practice.entities.Pipe;
import org.epicantr.practice.services.PipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pipes")
public class PipeController {

    private final PipeService pipeService;

    @Autowired
    public PipeController(PipeService pipeService) {
        this.pipeService = pipeService;
    }

    @GetMapping
    public ResponseEntity<List<Pipe>> getAllPipes() {
        List<Pipe> pipes = pipeService.findAll();
        return ResponseEntity.ok(pipes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pipe> getPipeById(@PathVariable Integer id) {
        Optional<Pipe> pipe = pipeService.findById(id);
        return pipe.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Pipe> createPipe(@RequestBody Pipe pipe) {
        Pipe savedPipe = pipeService.save(pipe);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPipe);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pipe> updatePipe(@PathVariable Integer id, @RequestBody Pipe pipe) {
        try {
            Pipe updatedPipe = pipeService.update(id, pipe);
            return ResponseEntity.ok(updatedPipe);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePipe(@PathVariable Integer id) {
        if (pipeService.existsById(id)) {
            pipeService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

