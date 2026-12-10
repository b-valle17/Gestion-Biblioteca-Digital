package com.gbd.svc_catalogo.config;

import com.gbd.svc_catalogo.model.Libro;
import com.gbd.svc_catalogo.repository.LibroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initCatalogo(LibroRepository libroRepository) {
        return args -> {
            if (libroRepository.count() == 0) {
                libroRepository.save(new Libro(
                        "978-3-16-148410-0",
                        "Cien Años de Soledad",
                        "Gabriel García Márquez",
                        "Realismo mágico",
                        1967,
                        true,
                        5,
                        3
                ));
            }
        };
    }
}
