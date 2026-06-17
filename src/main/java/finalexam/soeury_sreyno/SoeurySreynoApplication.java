package finalexam.soeury_sreyno;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "finalexam.soeury_sreyno.repository")
@EntityScan(basePackages = "finalexam.soeury_sreyno.model")
public class SoeurySreynoApplication {

	public static void main(String[] args) {
		SpringApplication.run(SoeurySreynoApplication.class, args);
	}
}