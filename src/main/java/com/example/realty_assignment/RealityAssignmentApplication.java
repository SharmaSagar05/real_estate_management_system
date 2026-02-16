package com.example.realty_assignment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
  
@SpringBootApplication

public class RealityAssignmentApplication {

     public static void main(String[] args) {
        SpringApplication app = new SpringApplication(RealityAssignmentApplication.class);
        app.setDefaultProperties(java.util.Map.of("server.port", "9094"));
        app.run(args); 
    } 

    

   
}



