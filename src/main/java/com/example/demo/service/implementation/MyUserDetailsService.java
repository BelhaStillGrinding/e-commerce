package com.example.demo.service.implementation;

import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.model.Client;
import com.example.demo.repository.jpa.definition.ClientRepositoryJpa;
import com.example.demo.specification.ClientSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MyUserDetailsService implements UserDetailsService {
    private final ClientRepositoryJpa repository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Specification<Client> specification = ClientSpecification.findByEmail(email);
        try {
            return repository.findOne(specification).orElseThrow(()->new EntityNotFoundException("Email not found in database, signup"));
        } catch (EntityNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
