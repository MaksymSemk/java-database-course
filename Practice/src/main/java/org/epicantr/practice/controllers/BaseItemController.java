package org.epicantr.practice.controllers;

import org.epicantr.practice.entities.BaseItem;
import org.epicantr.practice.services.BaseItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/base-items")
public class BaseItemController {

    private final BaseItemService baseItemService;

    @Autowired
    public BaseItemController(BaseItemService baseItemService) {
        this.baseItemService = baseItemService;
    }

    @GetMapping
    public ResponseEntity<List<BaseItem>> getAllBaseItems() {
        List<BaseItem> baseItems = baseItemService.findAll();
        return ResponseEntity.ok(baseItems);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseItem> getBaseItemById(@PathVariable Integer id) {
        Optional<BaseItem> baseItem = baseItemService.findById(id);
        return baseItem.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BaseItem> createBaseItem(@RequestBody BaseItem baseItem) {
        BaseItem savedBaseItem = baseItemService.save(baseItem);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBaseItem);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseItem> updateBaseItem(@PathVariable Integer id, @RequestBody BaseItem baseItem) {
        try {
            BaseItem updatedBaseItem = baseItemService.update(id, baseItem);
            return ResponseEntity.ok(updatedBaseItem);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBaseItem(@PathVariable Integer id) {
        if (baseItemService.existsById(id)) {
            baseItemService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

