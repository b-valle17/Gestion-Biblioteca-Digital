package com.gbd.svc_miembros.config;

import com.gbd.svc_miembros.model.Miembro;
import com.gbd.svc_miembros.repository.MiembroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initMiembros(MiembroRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Miembro(
                        "M001",
                        "Carla Mendoza",
                        "carla.mendoza@uisrael.edu.ec",
                        "ESTUDIANTE",
                        "Mon Jan 12 2026",
                        0
                ));
            }
        };
    }
}
