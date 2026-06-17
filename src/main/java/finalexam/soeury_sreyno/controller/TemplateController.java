package finalexam.soeury_sreyno.controller;

import finalexam.soeury_sreyno.model.Template;
import finalexam.soeury_sreyno.service.TemplateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/templates")
public class TemplateController {

    @Autowired
    private TemplateService service;

    // List all templates
    @GetMapping
    public String listTemplates(Model model) {
        List<Template> templates = service.findAll();
        model.addAttribute("templates", templates);
        return "templates/list";
    }

    // Show form to create new template
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("template", new Template());
        return "templates/create";
    }

    // Search templates by name
    @GetMapping("/search")
    public String searchTemplates(@RequestParam("name") String name, Model model) {
        List<Template> templates = service.searchByName(name);
        model.addAttribute("templates", templates);
        model.addAttribute("searchTerm", name);
        return "templates/list";
    }

    // Save new template
    @PostMapping
    public String createTemplate(@Valid @ModelAttribute Template template, 
                                  BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "templates/create";
        }
        service.save(template);
        return "redirect:/templates";
    }

    // Show edit form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Template template = service.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        model.addAttribute("template", template);
        return "templates/edit";
    }

    // Update template
    @PostMapping("/{id}")
    public String updateTemplate(@PathVariable Long id, 
                                  @Valid @ModelAttribute Template template, 
                                  BindingResult result) {
        if (result.hasErrors()) {
            return "templates/edit";
        }
        service.update(id, template);
        return "redirect:/templates";
    }

    // Delete template
    @PostMapping("/{id}/delete")
    public String deleteTemplate(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/templates";
    }
}