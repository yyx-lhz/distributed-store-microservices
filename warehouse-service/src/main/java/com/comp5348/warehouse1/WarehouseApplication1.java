package com.comp5348.warehouse1;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@PropertySource("classpath:application-w01.properties")
@SpringBootApplication(scanBasePackages = "com.comp5348.warehouse")
@EnableJpaRepositories(basePackages = "com.comp5348.warehouse")
@EntityScan("com.comp5348.warehouse")
public class WarehouseApplication1 {

    public static void main(String[] args) {
        SpringApplication.run(WarehouseApplication1.class, args);
    }

}
