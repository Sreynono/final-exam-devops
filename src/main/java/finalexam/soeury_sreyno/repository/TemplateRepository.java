package finalexam.soeury_sreyno.repository;

import finalexam.soeury_sreyno.model.Template;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TemplateRepository extends JpaRepository<Template, Long> {
    
    // Keep these custom methods
    Optional<Template> findByName(String name);
    
    Optional<Template> findByIsDefaultTrue();
    
    boolean existsByName(String name);
}