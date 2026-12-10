package com.sosi.treatments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class TreatmentsMedicationsApplication {
    public static void main(String[] args) { SpringApplication.run(TreatmentsMedicationsApplication.class, args); }
}
