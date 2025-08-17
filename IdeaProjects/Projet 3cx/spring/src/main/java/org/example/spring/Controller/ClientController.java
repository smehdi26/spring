package org.example.spring.Controller;

import org.example.spring.Model.ClientModel;
import org.example.spring.Service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    @Autowired
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // Show all clients
    @GetMapping
    public String showAllClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "welcome";
    }

    // Search clients
    @GetMapping("/search")
    public String searchClients(@RequestParam(value = "name", required = false) String name, Model model) {
        List<ClientModel> clients = clientService.searchClients(name);
        model.addAttribute("clients", clients);
        model.addAttribute("searchTerm", name);
        return "welcome";
    }

    // Add new client form
    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("client", new ClientModel());
        return "client-form";
    }

    // Save new client
    @PostMapping("/save")
    public String saveClient(@ModelAttribute ClientModel client, RedirectAttributes redirectAttributes) {
        try {
            ClientModel savedClient = clientService.saveClient(client);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Client '" + savedClient.getName() + "' saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error saving client: " + e.getMessage());
        }
        return "redirect:/clients";
    }

    // Edit client form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<ClientModel> optionalClient = clientService.getClientById(id);
        if (optionalClient.isPresent()) {
            model.addAttribute("client", optionalClient.get());
            return "client-edit"; // template for editing
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Client not found!");
            return "redirect:/clients";
        }
    }

    // Update client
    @PostMapping("/{id}/update")
    public String updateClient(@PathVariable Long id, @ModelAttribute ClientModel client,
                               RedirectAttributes redirectAttributes) {
        try {
            ClientModel updatedClient = clientService.updateClient(id, client);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Client '" + updatedClient.getName() + "' updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error updating client: " + e.getMessage());
        }
        return "redirect:/clients";
    }

    // Delete client
    @GetMapping("/delete/{id}")
    public String deleteClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.deleteClient(id);
            redirectAttributes.addFlashAttribute("successMessage", "Client deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error deleting client: " + e.getMessage());
        }
        return "redirect:/clients";
    }
}
