package finalexam.soeury_sreyno.service;

import finalexam.soeury_sreyno.model.ProfileType;
import finalexam.soeury_sreyno.repository.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class RegistrationNumberService {
    
    @Autowired
    private ProfileRepository profileRepository;
    
    public String generateRegistrationNumber(ProfileType type) {
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String typePrefix = switch (type) {
            case STUDENT -> "ENG";
            case EMPLOYEE -> "MAR";
            case USER -> "USR";
        };
        
        // Get count of profiles with same type and year
        long count = profileRepository.countByType(type) + 1;
        String sequence = String.format("%03d", count);
        
        return year + "-" + typePrefix + "-" + sequence;
    }
}