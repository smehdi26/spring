package org.example.spring.Repository;

import org.example.spring.Model.ClientModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<ClientModel, Long> {
    List<ClientModel> findByNameContaining(String name);
    List<ClientModel> findByNameContainingIgnoreCase(String name);
}