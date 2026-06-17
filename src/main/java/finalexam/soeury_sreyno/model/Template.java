package finalexam.soeury_sreyno.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Template {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String htmlContent;
    
    @Column(columnDefinition = "TEXT")
    private String cssContent;
    
    private Boolean isDefault = false;
    
    private String backgroundColor;
    private String textColor;
    private String accentColor;
    public Object getCode() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getCode'");
    }
    public void setCode(Object code) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setCode'");
    }
    public Object getOrganizationName() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getOrganizationName'");
    }
    public void setOrganizationName(Object organizationName) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setOrganizationName'");
    }
    public Object getLayout() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getLayout'");
    }
    public void setLayout(Object layout) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setLayout'");
    }
    public Object getSecondaryColor() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getSecondaryColor'");
    }
    public Object getPrimaryColor() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPrimaryColor'");
    }
    public void setPrimaryColor(Object primaryColor) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setPrimaryColor'");
    }
    public void setSecondaryColor(Object secondaryColor) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setSecondaryColor'");
    }
    public Object getTagline() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTagline'");
    }
    public void setTagline(Object tagline) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setTagline'");
    }
}