package com.gbd.svc_prestamos.config;

import com.gbd.svc_prestamos.model.Prestamo;
import com.gbd.svc_prestamos.repository.PrestamoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initPrestamos(PrestamoRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Prestamo(
                        "PRE-1780676532330",
                        "978-3-16-148410-0",
                        "M001",
                        "Fri Jun 05 2026",
                        "Fri Jun 19 2026",
                        null,
                        "ACTIVO"
                ));
            }
        };
    }
}
