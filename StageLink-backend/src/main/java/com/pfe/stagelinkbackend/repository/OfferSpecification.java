
package com.pfe.stagelinkbackend.repository;

import com.pfe.stagelinkbackend.entity.Offer;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

public class OfferSpecification {

    public static Specification<Offer> search(
            String keyword,
            String location,
            String category,
            String type) {

        return (root, query, cb) -> {

            var predicates = cb.conjunction();

            // Only show published offers
            predicates = cb.and(
                    predicates,
                    cb.equal(root.get("status"), "PUBLISHED")
            );

            // Search by title, description or company name
            if (keyword != null && !keyword.isBlank()) {

                String pattern = "%" + keyword.toLowerCase() + "%";

                Join<Object, Object> companyJoin =
                        root.join("companyOwner", JoinType.LEFT);

                var keywordPredicate = cb.or(
                        cb.like(
                                cb.lower(root.get("title")),
                                pattern
                        ),
                        cb.like(
                                cb.lower(root.get("description")),
                                pattern
                        ),
                        cb.like(
                                cb.lower(companyJoin.get("name")),
                                pattern
                        )
                );

                predicates = cb.and(predicates, keywordPredicate);
            }

            // Filter by location
            if (location != null && !location.isBlank()) {

                predicates = cb.and(
                        predicates,
                        cb.like(
                                cb.lower(root.get("location")),
                                "%" + location.toLowerCase() + "%"
                        )
                );
            }

            // Filter by category
            if (category != null && !category.isBlank()) {

                predicates = cb.and(
                        predicates,
                        cb.equal(
                                cb.lower(root.get("category")),
                                category.toLowerCase()
                        )
                );
            }

            // Filter by internship type
            if (type != null && !type.isBlank()) {

                predicates = cb.and(
                        predicates,
                        cb.equal(
                                cb.lower(root.get("type")),
                                type.toLowerCase()
                        )
                );
            }

            return predicates;
        };
    }
}
