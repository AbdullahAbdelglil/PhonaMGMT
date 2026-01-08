package com.example.PhonaBankTool;

import com.example.PhonaBankTool.DeltaSynch.CustomerBulkProcessingService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class LdapAuthApplication {

    public static void main(String[] args) {
		SpringApplication.run(LdapAuthApplication.class, args);
	}

}
