package org.epicantr.practice.services;

import org.epicantr.practice.entities.Block;
import org.epicantr.practice.repositories.BlockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BlockService {

    private final BlockRepository blockRepository;

    @Autowired
    public BlockService(BlockRepository blockRepository) {
        this.blockRepository = blockRepository;
    }

    public List<Block> findAll() {
        return blockRepository.findAll();
    }

    public Optional<Block> findById(Integer id) {
        return blockRepository.findById(id);
    }

    public Block save(Block block) {
        return blockRepository.save(block);
    }

    public Block update(Integer id, Block block) {
        if (blockRepository.existsById(id)) {
            block.setId(id);
            return blockRepository.save(block);
        }
        throw new RuntimeException("Block not found with id: " + id);
    }

    public void deleteById(Integer id) {
        blockRepository.deleteById(id);
    }

    public boolean existsById(Integer id) {
        return blockRepository.existsById(id);
    }
}

