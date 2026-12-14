package com.tienda.controller;

import com.tienda.service.ProductService;
import com.tienda.service.TeamService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    private final ProductService productService;
    private final TeamService teamService;

    public PageController(ProductService productService, TeamService teamService) {
        this.productService = productService;
        this.teamService = teamService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("products", productService.getProducts());
        return "page/index";
    }

    @GetMapping("/about")
    public String about() {
        return "page/about";
    }

    @GetMapping("/service")
    public String service() {
        return "page/service";
    }

    @GetMapping("/product")
    public String product(Model model) {
        model.addAttribute("products", productService.getProducts());
        return "product/product";
    }

    @GetMapping("/price")
    public String price() {
        return "page/price";
    }

    @GetMapping("/team")
    public String team(Model model) {
        model.addAttribute("team", teamService.getTeam());
        return "page/team";
    }

    @GetMapping("/testimonial")
    public String testimonial() {
        return "page/testimonial";
    }

    @GetMapping("/blog")
    public String blog() {
        return "blog/blog";
    }

    @GetMapping("/blog/detail")
    public String blogDetail() {
        return "blog/detail";
    }

    @GetMapping("/contact")
    public String contact() {
        return "page/contact";
    }
}
