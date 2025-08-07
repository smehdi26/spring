package org.example.spring.Service;

import org.example.spring.Model.ClientModel;
import org.example.spring.Model.ClientPhoneNumber;
import org.example.spring.Repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;

    @Autowired
    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    /**
     * Saves a client with proper phone number relationship management
     */
    public ClientModel saveClient(ClientModel client) throws DataAccessException {
        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }

        // Validate and clean phone numbers
        if (client.getPhoneNumbers() != null) {
            client.getPhoneNumbers().removeIf(phone ->
                    phone == null ||
                            !StringUtils.hasText(phone.getNumber()) ||
                            phone.getNumber().trim().length() > 20
            );

            // Establish bidirectional relationship
            client.getPhoneNumbers().forEach(phone -> {
                phone.setClientModel(client);
                phone.setNumber(phone.getNumber().trim());
            });
        }

        try {
            return clientRepository.save(client);
        } catch (DataAccessException e) {
            throw new DataAccessException("Failed to save client: " + e.getMessage(), e) {};
        }
    }

    /**
     * Retrieves all clients with their phone numbers
     */
    @Transactional(readOnly = true)
    public List<ClientModel> getAllClients() {
        try {
            return clientRepository.findAll();
        } catch (DataAccessException e) {
            // Log error and return empty list
            return Collections.emptyList();
        }
    }

    /**
     * Finds a client by ID with proper error handling
     */
    @Transactional(readOnly = true)
    public Optional<ClientModel> getClientById(Long id) {
        if (id == null || id <= 0) {
            return Optional.empty();
        }

        try {
            return clientRepository.findById(id);
        } catch (DataAccessException e) {
            return Optional.empty();
        }
    }

    /**
     * Case-sensitive client name search
     */
    @Transactional(readOnly = true)
    public List<ClientModel> searchClientsByName(String name) {
        if (!StringUtils.hasText(name)) {
            return Collections.emptyList();
        }

        try {
            return clientRepository.findByNameContaining(name.trim());
        } catch (DataAccessException e) {
            return Collections.emptyList();
        }
    }

    /**
     * Case-insensitive client name search
     */
    @Transactional(readOnly = true)
    public List<ClientModel> searchClientsByNameIgnoreCase(String name) {
        if (!StringUtils.hasText(name)) {
            return Collections.emptyList();
        }

        try {
            return clientRepository.findByNameContainingIgnoreCase(name.trim());
        } catch (DataAccessException e) {
            return Collections.emptyList();
        }
    }

    /**
     * Updates a client and manages phone number relationships
     */
    public ClientModel updateClient(Long id, ClientModel clientDetails) throws DataAccessException {
        if (id == null || clientDetails == null) {
            throw new IllegalArgumentException("ID and client details cannot be null");
        }

        return clientRepository.findById(id)
                .map(existingClient -> {
                    // Update basic fields
                    existingClient.setName(clientDetails.getName());
                    existingClient.setEmail(clientDetails.getEmail());
                    existingClient.setDescription(clientDetails.getDescription());

                    // Handle phone numbers update
                    existingClient.getPhoneNumbers().clear();
                    if (clientDetails.getPhoneNumbers() != null) {
                        clientDetails.getPhoneNumbers().stream()
                                .filter(phone -> phone != null && StringUtils.hasText(phone.getNumber()))
                                .forEach(phone -> {
                                    phone.setClientModel(existingClient);
                                    phone.setNumber(phone.getNumber().trim());
                                    existingClient.getPhoneNumbers().add(phone);
                                });
                    }

                    try {
                        return clientRepository.save(existingClient);
                    } catch (DataAccessException e) {
                        throw new DataAccessException("Failed to update client: " + e.getMessage(), e) {};
                    }
                })
                .orElseThrow(() -> new IllegalArgumentException("Client with ID " + id + " not found"));
    }

    /**
     * Deletes a client with proper error handling
     */
    public void deleteClient(Long id) throws DataAccessException {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid client ID");
        }

        try {
            if (clientRepository.existsById(id)) {
                clientRepository.deleteById(id);
            }
        } catch (DataAccessException e) {
            throw new DataAccessException("Failed to delete client: " + e.getMessage(), e) {};
        }
    }

    /**
     * Checks if a client exists
     */
    @Transactional(readOnly = true)
    public boolean clientExists(Long id) {
        if (id == null || id <= 0) {
            return false;
        }

        try {
            return clientRepository.existsById(id);
        } catch (DataAccessException e) {
            return false;
        }
    }
}