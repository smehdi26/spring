package org.example.spring.Service;

import org.example.spring.Model.ClientModel;
import org.example.spring.Model.ClientPhoneNumber;
import org.example.spring.Repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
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

    // Save a new client
    public ClientModel saveClient(ClientModel client) throws DataAccessException {
        if (client == null) throw new IllegalArgumentException("Client cannot be null");

        cleanPhoneNumbers(client);

        try {
            return clientRepository.save(client);
        } catch (DataAccessException e) {
            throw new DataAccessException("Failed to save client: " + e.getMessage(), e) {};
        }
    }

    // Update an existing client
    public ClientModel updateClient(Long id, ClientModel clientDetails) throws DataAccessException {
        if (id == null || clientDetails == null)
            throw new IllegalArgumentException("ID and client details cannot be null");

        return clientRepository.findById(id)
                .map(existingClient -> {
                    existingClient.setName(clientDetails.getName());
                    existingClient.setEmail(clientDetails.getEmail());
                    existingClient.setDescription(clientDetails.getDescription());

                    // Clear existing phone numbers and add updated ones
                    existingClient.getPhoneNumbers().clear();
                    if (clientDetails.getPhoneNumbers() != null) {
                        clientDetails.getPhoneNumbers().forEach(phone -> {
                            if (phone != null && StringUtils.hasText(phone.getNumber())) {
                                ClientPhoneNumber newPhone = new ClientPhoneNumber();
                                newPhone.setId(phone.getId()); // Preserve ID if exists
                                newPhone.setNumber(phone.getNumber().trim());
                                newPhone.setClientModel(existingClient);
                                existingClient.getPhoneNumbers().add(newPhone);
                            }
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

    // Delete client
    public void deleteClient(Long id) throws DataAccessException {
        if (id == null || id <= 0) throw new IllegalArgumentException("Invalid client ID");

        try {
            if (clientRepository.existsById(id)) clientRepository.deleteById(id);
        } catch (DataAccessException e) {
            throw new DataAccessException("Failed to delete client: " + e.getMessage(), e) {};
        }
    }

    // Get all clients
    @Transactional(readOnly = true)
    public List<ClientModel> getAllClients() {
        try {
            return clientRepository.findAll();
        } catch (DataAccessException e) {
            return Collections.emptyList();
        }
    }

    // Get client by ID
    @Transactional(readOnly = true)
    public Optional<ClientModel> getClientById(Long id) {
        if (id == null || id <= 0) return Optional.empty();
        try {
            return clientRepository.findById(id);
        } catch (DataAccessException e) {
            return Optional.empty();
        }
    }

    // Search clients by name, ID, or phone number
    @Transactional(readOnly = true)
    public List<ClientModel> searchClients(String keyword) {
        if (!StringUtils.hasText(keyword)) return getAllClients();
        String searchKeyword = keyword.trim();

        try {
            if (searchKeyword.matches("\\d+")) {
                // Search by ID
                Long id = Long.parseLong(searchKeyword);
                List<ClientModel> byId = clientRepository.findById(id)
                        .map(List::of)
                        .orElse(List.of());

                // Search by phone number
                List<ClientModel> byPhone = clientRepository.findAll().stream()
                        .filter(client -> client.getPhoneNumbers().stream()
                                .anyMatch(phone -> phone.getNumber().contains(searchKeyword)))
                        .toList();

                List<ClientModel> merged = new ArrayList<>(byId);
                byPhone.forEach(client -> {
                    if (!merged.contains(client)) merged.add(client);
                });

                return merged;
            } else {
                // Search by name
                return clientRepository.findByNameContainingIgnoreCase(searchKeyword);
            }
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    // Check if client exists
    @Transactional(readOnly = true)
    public boolean clientExists(Long id) {
        if (id == null || id <= 0) return false;
        try {
            return clientRepository.existsById(id);
        } catch (DataAccessException e) {
            return false;
        }
    }

    // Helper: clean and set phone numbers
    private void cleanPhoneNumbers(ClientModel client) {
        if (client.getPhoneNumbers() != null) {
            client.getPhoneNumbers().removeIf(phone ->
                    phone == null || !StringUtils.hasText(phone.getNumber()) || phone.getNumber().trim().length() > 20
            );
            client.getPhoneNumbers().forEach(phone -> {
                phone.setClientModel(client);
                phone.setNumber(phone.getNumber().trim());
            });
        }
    }
}
