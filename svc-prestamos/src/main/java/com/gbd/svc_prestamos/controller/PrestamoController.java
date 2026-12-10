package com.gbd.svc_prestamos.controller;

import com.gbd.svc_prestamos.model.Prestamo;
import com.gbd.svc_prestamos.service.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class PrestamoController {

    private final PrestamoService service;

    public PrestamoController(PrestamoService service) {
        this.service = service;
    }

    @PostMapping("/prestamos")
    public ResponseEntity<Prestamo> crear(@Valid @RequestBody Prestamo prestamo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearPrestamo(prestamo));
    }

    @GetMapping("/prestamos/{id}")
    public ResponseEntity<?> obtener(@PathVariable String id) {
        return service.obtenerPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Préstamo no encontrado: " + id)));
    }

    @PutMapping("/prestamos/{id}/devolver")
    public ResponseEntity<?> devolver(@PathVariable String id) {
        return service.devolverPrestamo(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Préstamo no encontrado: " + id)));
    }

    @GetMapping("/prestamos/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "servicio", "svc-prestamos",
                "estado", "UP",
                "puerto", 8092
        ));
    }
}
