package org.example.spring.Model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
public class ClientModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String description;

    @OneToMany(
            mappedBy = "clientModel",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<ClientPhoneNumber> phoneNumbers = new ArrayList<>();

    // Constructors
    public ClientModel() {}

    public ClientModel(String name, String email, String description) {
        this.name = name;
        this.email = email;
        this.description = description;
    }

    // Relationship management methods
    public void addPhoneNumber(ClientPhoneNumber phoneNumber) {
        phoneNumbers.add(phoneNumber);
        phoneNumber.setClientModel(this);
    }

    public void removePhoneNumber(ClientPhoneNumber phoneNumber) {
        phoneNumbers.remove(phoneNumber);
        phoneNumber.setClientModel(null);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<ClientPhoneNumber> getPhoneNumbers() { return phoneNumbers; }
    public void setPhoneNumbers(List<ClientPhoneNumber> phoneNumbers) { this.phoneNumbers = phoneNumbers; }
}