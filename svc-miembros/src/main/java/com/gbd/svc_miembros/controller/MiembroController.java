package com.gbd.svc_miembros.controller;

import com.gbd.svc_miembros.model.Miembro;
import com.gbd.svc_miembros.service.MiembroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class MiembroController {

    private final MiembroService service;

    public MiembroController(MiembroService service) {
        this.service = service;
    }

    @GetMapping("/miembros/{id}")
    public ResponseEntity<?> obtener(@PathVariable String id) {
        return service.obtenerPorId(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Miembro no encontrado: " + id)));
    }

    @PostMapping("/miembros")
    public ResponseEntity<Miembro> crear(@Valid @RequestBody Miembro miembro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearMiembro(miembro));
    }

    @GetMapping("/miembros/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "servicio", "svc-miembros",
                "estado", "UP",
                "puerto", 8093
        ));
    }
}
