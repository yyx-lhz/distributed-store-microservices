package com.comp5348.warehouse2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@PropertySource("classpath:application-w02.properties")
@SpringBootApplication  
@EnableJpaRepositories(basePackages = "com.comp5348.warehouse2.repository")
@EntityScan(basePackages = "com.comp5348.warehouse2.entity")
//@SpringBootApplication(scanBasePackages = "com.comp5348")
//@EnableJpaRepositories(basePackages = "com.comp5348")
//@EntityScan("com.comp5348")
public class WarehouseApplication2 {

    public static void main(String[] args) {
        SpringApplication.run(WarehouseApplication2.class, args);
    }

}
