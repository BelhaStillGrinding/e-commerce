package com.example.demo.repository.jpa.definition;

import com.example.demo.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepositoryJpa extends JpaRepository<Client, Long> {
}
