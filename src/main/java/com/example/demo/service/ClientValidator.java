package com.example.demo.service;

import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.repository.jpa.definition.ClientRepositoryJpa;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ClientValidator {
    @Autowired
    private ClientRepositoryJpa clientRepository;

    public void validateClientExists(long id) throws EntityNotFoundException {
        if (clientRepository.existsById(id)) {
            throw new EntityNotFoundException("Client not found");
        }
    }

}
