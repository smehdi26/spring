package org.example.spring.Controller;

import org.example.spring.Model.ClientModel;
import org.example.spring.Service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
public class ClientController {
    private final ClientService clientService;

    @Autowired
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public String showAllClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "welcome";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("client", new ClientModel());
        return "client-form";
    }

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

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        clientService.getClientById(id).ifPresent(client ->
                model.addAttribute("client", client));
        return "client-form";
    }

    @PostMapping("/update/{id}")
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