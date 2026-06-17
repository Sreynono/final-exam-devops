package finalexam.soeury_sreyno.repository;

import finalexam.soeury_sreyno.model.Profile;
import finalexam.soeury_sreyno.model.ProfileType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProfileRepository extends JpaRepository<Profile, UUID> {
    Optional<Profile> findByRegistrationNumber(String registrationNumber);
    Optional<Profile> findByEmail(String email);
    List<Profile> findByType(ProfileType type);
    List<Profile> findByDepartment(String department);
    
    @Query("SELECT p FROM Profile p WHERE LOWER(p.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Profile> searchProfiles(@Param("searchTerm") String searchTerm);
    
    boolean existsByEmail(String email);
    boolean existsByRegistrationNumber(String registrationNumber);
    
    @Query("SELECT COUNT(p) FROM Profile p WHERE p.type = :type")
    long countByType(@Param("type") ProfileType type);
}