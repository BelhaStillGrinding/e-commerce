package com.example.demo.repository.jpa.definition;

import com.example.demo.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ClientRepositoryJpa extends JpaRepository<Client, Long> , JpaSpecificationExecutor<Client> {
}
