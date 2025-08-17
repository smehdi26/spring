package org.example.spring.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
public class ClientModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name cannot be empty")
    @Size(min = 1, message = "Name must have at least 1 character")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email should be valid")
    @Column(nullable = false, unique = true)
    private String email;

    @Size(min = 3, max = 200, message = "Description must be between 3 and 200 characters")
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

    // Relationship management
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
