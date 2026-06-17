package finalexam.soeury_sreyno.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Profile {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(updatable = false, nullable = false)
    private UUID id;
    
    @Column(unique = true, nullable = false)
    private String registrationNumber;
    
    @Column(nullable = false)
    private String fullName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileType type;
    
    @Column(nullable = false)
    private String department;
    
    private String title;
    
    @Column(unique = true)
    private String email;
    
    private String phoneNumber;
    
    private LocalDate dateOfBirth;
    
    private String bloodGroup;
    
    private LocalDate issueDate;
    
    private LocalDate expiryDate;
    
    @Enumerated(EnumType.STRING)
    private BarcodeType barcodeType = BarcodeType.CODE_128;
    
    private String photoPath;
    
    @ManyToOne
    @JoinColumn(name = "template_id")
    private Template template;
    
    private String qrCodeData;
    
    private String barcodeData;
    
    private Boolean isActive = true;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (issueDate == null) {
            issueDate = LocalDate.now();
        }
        if (expiryDate == null) {
            expiryDate = issueDate.plusYears(4);
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}