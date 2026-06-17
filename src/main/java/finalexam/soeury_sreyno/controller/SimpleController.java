package finalexam.soeury_sreyno.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SimpleController {
    
    @GetMapping("/hello")
    public String hello() {
        return "Hello! The application is running!";
    }
    
    @GetMapping("/test")
    public String test() {
        return "Test is working!";
    }
}