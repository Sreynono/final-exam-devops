package finalexam.soeury_sreyno.service;

import finalexam.soeury_sreyno.model.Template;
import finalexam.soeury_sreyno.repository.TemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TemplateService {

    @Autowired
    private TemplateRepository templateRepository;
    
    // Get all templates
    public List<Template> findAll() {
        return templateRepository.findAll();
    }
    
    // Find template by ID
    public Optional<Template> findById(Long id) {
        return templateRepository.findById(id);
    }
    
    // Find template by name
    public Optional<Template> findByName(String name) {
        return templateRepository.findByName(name);
    }
    
    // Search templates by name
    public List<Template> searchByName(String name) {
        // Simple search - you can implement more sophisticated search later
        return templateRepository.findAll().stream()
                .filter(t -> t.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
    }
    
    // Save/update template
    public Template save(Template template) {
        return templateRepository.save(template);
    }
    
    // Update template
    public Template update(Long id, Template template) {
        template.setId(id);
        return templateRepository.save(template);
    }
    
    // Delete template
    public void delete(Long id) {
        templateRepository.deleteById(id);
    }
    
    // Get default template
    public Template getDefaultTemplate() {
        return templateRepository.findByIsDefaultTrue()
                .orElseThrow(() -> new RuntimeException("No default template found"));
    }
}