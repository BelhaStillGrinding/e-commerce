package com.example.demo.specification;

import com.example.demo.model.Client;
import org.springframework.data.jpa.domain.Specification;

public class ClientSpecification {

    public static Specification<Client> findByEmail(String email) {
        return (root, query, cb) -> {
            if (email != null && !email.isEmpty()) {
                return cb.equal(root.get("email"), email);
            }
            return cb.conjunction();        };
    }
}
