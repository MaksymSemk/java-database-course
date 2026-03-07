package org.epicantr.practice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@Table(name = "base_items")
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class BaseItem {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "base_item_seq")
    @SequenceGenerator(name = "base_item_seq", sequenceName = "item_hierarchy_seq", allocationSize = 1)
    private Integer id;

    @Column()
    private String name;

    @Column()
    private String description;

    @Column()
    private BigDecimal price;

    @Column
    private Double weight;
}
