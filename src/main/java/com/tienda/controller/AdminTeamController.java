package com.tienda.controller;

import com.tienda.entity.Team;
import com.tienda.service.TeamService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/admin/team")
public class AdminTeamController {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private final TeamService teamService;
    private final Path uploadDir;

    public AdminTeamController(TeamService teamService,
                               @Value("${tienda.upload-dir}") String uploadDir) {
        this.teamService = teamService;
        this.uploadDir = Path.of(uploadDir);
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("members", teamService.getTeam());
        return "admin/team";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new TeamForm(null, "", "", ""));
        model.addAttribute("action", "/admin/team");
        return "admin/team-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        var member = teamService.getMember(id);
        if (member.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Miembro no encontrado");
            return "redirect:/admin/team";
        }
        Team t = member.get();
        model.addAttribute("form", new TeamForm(t.getId(), t.getName(), t.getDesignation(), t.getPhoto()));
        model.addAttribute("action", "/admin/team/" + t.getId());
        return "admin/team-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") TeamForm form,
                         BindingResult bindingResult,
                         @RequestParam("photoFile") MultipartFile photoFile,
                         RedirectAttributes redirectAttributes,
                         Model model) throws IOException {
        // La columna photo es NOT NULL en la base de datos original
        boolean noPhoto = (form.photo() == null || form.photo().isBlank())
                && (photoFile == null || photoFile.isEmpty());
        if (noPhoto) {
            bindingResult.rejectValue("photo", "photo.required", "La foto es obligatoria");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("action", "/admin/team");
            return "admin/team-form";
        }
        Team team = new Team();
        applyForm(team, form, photoFile);
        teamService.save(team);
        redirectAttributes.addFlashAttribute("success", "Miembro creado correctamente");
        return "redirect:/admin/team";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("form") TeamForm form,
                         BindingResult bindingResult,
                         @RequestParam("photoFile") MultipartFile photoFile,
                         RedirectAttributes redirectAttributes,
                         Model model) throws IOException {
        var existing = teamService.getMember(id);
        if (existing.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Miembro no encontrado");
            return "redirect:/admin/team";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("form", new TeamForm(id, form.name(), form.designation(), form.photo()));
            model.addAttribute("action", "/admin/team/" + id);
            return "admin/team-form";
        }
        Team team = existing.get();
        applyForm(team, form, photoFile);
        teamService.save(team);
        redirectAttributes.addFlashAttribute("success", "Miembro actualizado correctamente");
        return "redirect:/admin/team";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        teamService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Miembro eliminado correctamente");
        return "redirect:/admin/team";
    }

    private void applyForm(Team team, TeamForm form, MultipartFile photoFile) throws IOException {
        team.setName(form.name());
        team.setDesignation(form.designation());
        if (form.photo() != null && !form.photo().isBlank()) {
            team.setPhoto(form.photo());
        }
        if (photoFile != null && !photoFile.isEmpty()) {
            team.setPhoto(storeImage(photoFile));
        }
    }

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

    public record TeamForm(
            Integer id,
            @NotBlank(message = "El nombre es obligatorio") String name,
            @NotBlank(message = "El cargo es obligatorio") String designation,
            String photo) {
    }
}
