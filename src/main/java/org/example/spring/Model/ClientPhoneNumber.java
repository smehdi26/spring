package org.example.spring.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "client_phone_numbers")
public class ClientPhoneNumber {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String number;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_model_id", nullable = false)
    private ClientModel clientModel;

    // Constructors
    public ClientPhoneNumber() {}

    public ClientPhoneNumber(String number) {
        this.number = number;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public ClientModel getClientModel() { return clientModel; }
    public void setClientModel(ClientModel clientModel) { this.clientModel = clientModel; }
}