package finalexam.soeury_sreyno.config;

import finalexam.soeury_sreyno.model.BarcodeType;
import finalexam.soeury_sreyno.model.Profile;
import finalexam.soeury_sreyno.model.ProfileType;
import finalexam.soeury_sreyno.model.Template;
import finalexam.soeury_sreyno.repository.ProfileRepository;
import finalexam.soeury_sreyno.repository.TemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private TemplateRepository templateRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Override
    @Transactional
    public void run(String... args) {
        System.out.println("=== DataLoader: Starting ===");
        
        // Create default templates if none exist
        if (templateRepository.count() == 0) {
            Template defaultTemplate = new Template();
            defaultTemplate.setName("Classic Blue");
            defaultTemplate.setDescription("Classic blue themed ID card");
            defaultTemplate.setIsDefault(true);
            defaultTemplate.setBackgroundColor("#1a237e");
            defaultTemplate.setAccentColor("#0d47a1");
            defaultTemplate.setTextColor("#ffffff");
            templateRepository.save(defaultTemplate);
            
            Template modernTemplate = new Template();
            modernTemplate.setName("Modern Teal");
            modernTemplate.setDescription("Modern teal themed ID card");
            modernTemplate.setIsDefault(false);
            modernTemplate.setBackgroundColor("#00695c");
            modernTemplate.setAccentColor("#004d40");
            modernTemplate.setTextColor("#ffffff");
            templateRepository.save(modernTemplate);
            
            System.out.println("Templates created");
        }

        // Create sample profiles if none exist
        if (profileRepository.count() == 0) {
            Template defaultTemplate = templateRepository.findByIsDefaultTrue().orElse(null);
            
            // Student profile
            Profile student = new Profile();
            student.setType(ProfileType.STUDENT);
            student.setFullName("Soeury Sreyno");
            student.setDepartment("Information and Communication Engineering");
            student.setTitle("Computer Science");
            student.setEmail("sreynosoeury@gmail.com");
            student.setBloodGroup("O+");
            student.setIssueDate(LocalDate.of(2026, 1, 17));
            student.setExpiryDate(LocalDate.now().plusYears(4));
            student.setBarcodeType(BarcodeType.CODE_128);
            student.setTemplate(defaultTemplate);
            student.setRegistrationNumber("2026-ENG-001");
            student.setQrCodeData("ID:e20220908|Name:Soeury Sreyno");
            student.setPhotoPath("2026-ENG-001.jpg");
            profileRepository.save(student);
            
            // Employee profile
            Profile employee = new Profile();
            employee.setType(ProfileType.EMPLOYEE);
            employee.setFullName("David Lim");
            employee.setDepartment("Marketing");
            employee.setTitle("Marketing Manager");
            employee.setEmail("david.lim@orderzone.net");
            employee.setBloodGroup("A+");
            employee.setIssueDate(LocalDate.now());
            employee.setExpiryDate(LocalDate.now().plusYears(4));
            employee.setBarcodeType(BarcodeType.CODE_128);
            employee.setTemplate(defaultTemplate);
            employee.setRegistrationNumber("2026-MAR-001");
            employee.setQrCodeData("ID:2026-MAR-001|Name:David Lim|Type:EMPLOYEE");
            profileRepository.save(employee);
            
            System.out.println("Sample profiles created");
        }
        
        System.out.println("=== DataLoader: Complete ===");
    }
}