package com.tienda.controller;

import com.tienda.repository.ProductRepository;
import com.tienda.repository.TeamRepository;
import com.tienda.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductRepository productRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public AdminController(ProductRepository productRepository,
                           TeamRepository teamRepository,
                           UserRepository userRepository) {
        this.productRepository = productRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("productCount", productRepository.count());
        model.addAttribute("teamCount", teamRepository.count());
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("recentProducts", productRepository.findAll());
        return "admin/dashboard";
    }
}
