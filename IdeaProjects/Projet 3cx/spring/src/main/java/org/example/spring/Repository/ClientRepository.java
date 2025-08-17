package org.example.spring.Repository;

import org.example.spring.Model.ClientModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<ClientModel, Long> {

    List<ClientModel> findByNameContaining(String name);
    List<ClientModel> findByNameContainingIgnoreCase(String name);

    @Query("""
        SELECT DISTINCT c 
        FROM ClientModel c
        LEFT JOIN c.phoneNumbers p
        WHERE 
            CAST(c.id AS string) LIKE %:keyword% OR
            LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
            LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
            LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
            LOWER(p.number) LIKE LOWER(CONCAT('%', :keyword, '%'))
    """)
    List<ClientModel> searchAllFields(@Param("keyword") String keyword);
}
