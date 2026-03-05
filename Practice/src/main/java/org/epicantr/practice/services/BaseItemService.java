package org.epicantr.practice.services;

import org.epicantr.practice.entities.BaseItem;
import org.epicantr.practice.repositories.BaseItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BaseItemService {

    private final BaseItemRepository baseItemRepository;

    @Autowired
    public BaseItemService(BaseItemRepository baseItemRepository) {
        this.baseItemRepository = baseItemRepository;
    }

    public List<BaseItem> findAll() {
        return baseItemRepository.findAll();
    }

    public Optional<BaseItem> findById(Integer id) {
        return baseItemRepository.findById(id);
    }

    public BaseItem save(BaseItem baseItem) {
        return baseItemRepository.save(baseItem);
    }

    public BaseItem update(Integer id, BaseItem baseItem) {
        if (baseItemRepository.existsById(id)) {
            baseItem.setId(id);
            return baseItemRepository.save(baseItem);
        }
        throw new RuntimeException("BaseItem not found with id: " + id);
    }

    public void deleteById(Integer id) {
        baseItemRepository.deleteById(id);
    }

    public boolean existsById(Integer id) {
        return baseItemRepository.existsById(id);
    }
}

