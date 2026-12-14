package com.tienda.controller;

import com.tienda.entity.Product;
import com.tienda.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final ProductService productService;
    private final Path uploadDir;

    public AdminProductController(ProductService productService,
                                  @Value("${tienda.upload-dir}") String uploadDir) {
        this.productService = productService;
        this.uploadDir = Path.of(uploadDir);
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.getProducts());
        return "admin/products";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new ProductForm(null, "", "", null));
        model.addAttribute("action", "/admin/products");
        return "admin/product-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        var product = productService.getProduct(id);
        if (product.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Producto no encontrado");
            return "redirect:/admin/products";
        }
        Product p = product.get();
        model.addAttribute("form", new ProductForm(p.getId(), p.getName(), p.getPhoto(), p.getPrice()));
        model.addAttribute("action", "/admin/products/" + p.getId());
        return "admin/product-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ProductForm form,
                         BindingResult bindingResult,
                         @RequestParam("photoFile") MultipartFile photoFile,
                         RedirectAttributes redirectAttributes,
                         Model model) throws IOException {
        if (bindingResult.hasErrors()) {
            model.addAttribute("action", "/admin/products");
            return "admin/product-form";
        }
        Product product = new Product();
        applyForm(product, form, photoFile);
        productService.save(product);
        redirectAttributes.addFlashAttribute("success", "Producto creado correctamente");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") ProductForm form,
                         BindingResult bindingResult,
                         @RequestParam("photoFile") MultipartFile photoFile,
                         RedirectAttributes redirectAttributes,
                         Model model) throws IOException {
        var existing = productService.getProduct(id);
        if (existing.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Producto no encontrado");
            return "redirect:/admin/products";
        }
        if (bindingResult.hasErrors()) {
            form = new ProductForm(id, form.name(), form.photo(), form.price());
            model.addAttribute("form", form);
            model.addAttribute("action", "/admin/products/" + id);
            return "admin/product-form";
        }
        Product product = existing.get();
        applyForm(product, form, photoFile);
        productService.save(product);
        redirectAttributes.addFlashAttribute("success", "Producto actualizado correctamente");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Producto eliminado correctamente");
        return "redirect:/admin/products";
    }

    private void applyForm(Product product, ProductForm form, MultipartFile photoFile) throws IOException {
        product.setName(form.name());
        product.setPrice(form.price());
        if (form.photo() != null && !form.photo().isBlank()) {
            product.setPhoto(form.photo());
        }
        if (photoFile != null && !photoFile.isEmpty()) {
            product.setPhoto(storeImage(photoFile));
        }
    }

    /**
     * Guarda la imagen subida en el directorio configurado (equivalente a
     * setUploadDir('public/img') de EasyAdmin) con un nombre único.
     */
    private String storeImage(MultipartFile file) throws IOException {
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String extension = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            extension = original.substring(dot + 1).toLowerCase();
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Formato de imagen no permitido: " + extension);
        }
        Files.createDirectories(uploadDir);
        String filename = UUID.randomUUID() + "." + extension;
        Files.copy(file.getInputStream(), uploadDir.resolve(filename));
        return filename;
    }

    public record ProductForm(
            Integer id,
            @NotBlank(message = "El nombre es obligatorio") String name,
            String photo,
            @NotNull(message = "El precio es obligatorio") @Positive(message = "El precio debe ser positivo") Double price) {
    }
}
