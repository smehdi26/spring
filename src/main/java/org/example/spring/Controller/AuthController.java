package org.example.spring.Controller;

import org.example.spring.Model.UserModel;
import org.example.spring.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(Model model, String error, String logout) {
        if (error != null) {
            model.addAttribute("error", "Your username and password are invalid.");
        }

        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }

        return "login";
    }

    @GetMapping("/registration")
    public String registration(Model model) {
        model.addAttribute("user", new UserModel());
        return "registration";
    }

    @PostMapping("/registration")
    public String createNewUser(@Valid @ModelAttribute("user") UserModel user,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {

        // Check if username already exists
        if (userService.findByUsername(user.getUsername()) != null) {
            bindingResult.rejectValue("username", "error.user", "Username is already taken");
        }

        // Check if email already exists
        if (userService.findByEmail(user.getEmail()) != null) {
            bindingResult.rejectValue("email", "error.user", "Email is already registered");
        }

        // Return to registration page if there are errors
        if (bindingResult.hasErrors()) {
            return "registration";
        }

        // Save user and redirect to login with success message
        userService.saveUser(user);
        redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please login.");
        return "redirect:/login";
    }

    @GetMapping("/welcome")
    public String welcome(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName(); // This gets the principal (username or email)

        // Fetch the full user details to get the display username
        UserModel user = userService.findByUsername(username);
        if (user == null) {
            // If not found by username, try by email (if you're using email as username)
            user = userService.findByEmail(username);
        }

        if (user != null) {
            model.addAttribute("username", user.getUsername()); // Use the actual username
        } else {
            model.addAttribute("username", username); // Fallback to principal name
        }

        return "welcome";
    }
}