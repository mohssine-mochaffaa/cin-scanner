package com.scanner.backend.repositories;

import com.scanner.backend.entities.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface CardRepository extends JpaRepository<Card,Long> {
}
