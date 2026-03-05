package org.epicantr.practice.controllers;

import org.epicantr.practice.entities.Block;
import org.epicantr.practice.services.BlockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/blocks")
public class BlockController {

    private final BlockService blockService;

    @Autowired
    public BlockController(BlockService blockService) {
        this.blockService = blockService;
    }

    @GetMapping
    public ResponseEntity<List<Block>> getAllBlocks() {
        List<Block> blocks = blockService.findAll();
        return ResponseEntity.ok(blocks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Block> getBlockById(@PathVariable Integer id) {
        Optional<Block> block = blockService.findById(id);
        return block.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Block> createBlock(@RequestBody Block block) {
        Block savedBlock = blockService.save(block);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBlock);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Block> updateBlock(@PathVariable Integer id, @RequestBody Block block) {
        try {
            Block updatedBlock = blockService.update(id, block);
            return ResponseEntity.ok(updatedBlock);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlock(@PathVariable Integer id) {
        if (blockService.existsById(id)) {
            blockService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

