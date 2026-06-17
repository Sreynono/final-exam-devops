package finalexam.soeury_sreyno;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "finalexam.soeury_sreyno")
public class SoeurySreynoApplication {
    public static void main(String[] args) {
        SpringApplication.run(SoeurySreynoApplication.class, args);
    }
}