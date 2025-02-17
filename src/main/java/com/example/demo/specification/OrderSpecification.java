
package com.example.demo.specification;

import com.example.demo.model.Order;
import com.example.demo.model.OrderState;
import org.springframework.data.jpa.domain.Specification;

import javax.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderSpecification {

    public static Specification<Order> getOrdersByCriteria(LocalDate from, double total) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("orderDate"), from.atStartOfDay()));
            }
            if (total > 0) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("total"), total));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Order> isPendingAndOlderThan15Minutes() {
        return (root, query, criteriaBuilder) -> {
            LocalDateTime fifteenMinutesAgo = LocalDateTime.now().minusMinutes(15);

            // Find orders that are pending and created older than 15 minutes
            return criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("state"), OrderState.PENDING),
                    criteriaBuilder.lessThan(root.get("orderDate"), fifteenMinutesAgo)
            );
        };
    }
}

