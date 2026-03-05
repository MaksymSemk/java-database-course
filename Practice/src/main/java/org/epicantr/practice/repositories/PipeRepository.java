package org.epicantr.practice.repositories;

import org.epicantr.practice.entities.Pipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PipeRepository extends JpaRepository<Pipe, Integer> {
}

