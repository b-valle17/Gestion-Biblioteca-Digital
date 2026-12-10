package com.gbd.svc_catalogo.controller;

import com.gbd.svc_catalogo.model.Libro;
import com.gbd.svc_catalogo.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping("/libros/{isbn}")
    public ResponseEntity<?> obtenerLibro(@PathVariable String isbn) {
        return libroService.obtenerPorIsbn(isbn)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Libro no encontrado con ISBN: " + isbn)));
    }

    @PostMapping("/libros")
    public ResponseEntity<Libro> crearLibro(@Valid @RequestBody Libro libro) {
        Libro creado = libroService.crearLibro(libro);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping("/catalogo/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("servicio", "svc-catalogo");
        status.put("estado", "UP");
        status.put("puerto", 8091);
        return ResponseEntity.ok(status);
    }
}
