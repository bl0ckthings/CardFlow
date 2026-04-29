package com.vaadintest.cardflow.repository;

import com.vaadintest.cardflow.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardRepository extends JpaRepository<Card,Long> {



}
