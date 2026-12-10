package com.gbd.svc_miembros.service;

import com.gbd.svc_miembros.model.Miembro;
import com.gbd.svc_miembros.repository.MiembroRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
public class MiembroService {

    private static final String CACHE_PREFIX = "miembros:miembro:";
    private static final long TTL_SEGUNDOS = 120L;
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final MiembroRepository repository;
    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    public MiembroService(MiembroRepository repository,
                          StringRedisTemplate redisTemplate,
                          JsonMapper jsonMapper) {
        this.repository = repository;
        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
    }

    public Miembro crearMiembro(Miembro miembro) {
        if (miembro.getId() == null || miembro.getId().isBlank()) {
            long siguiente = repository.count() + 1;
            String generado = String.format("M%03d", siguiente);
            while (repository.existsById(generado)) {
                siguiente++;
                generado = String.format("M%03d", siguiente);
            }
            miembro.setId(generado);
        }
        if (miembro.getFechaRegistro() == null || miembro.getFechaRegistro().isBlank()) {
            miembro.setFechaRegistro(LocalDate.now().format(FORMATO_FECHA));
        }
        if (miembro.getPrestamosActivos() == null) {
            miembro.setPrestamosActivos(0);
        }
        Miembro guardado = repository.save(miembro);
        redisTemplate.delete(CACHE_PREFIX + guardado.getId());
        return guardado;
    }

    public Optional<Map<String, Object>> obtenerPorId(String id) {
        long inicio = System.currentTimeMillis();
        String cacheKey = CACHE_PREFIX + id;

        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            Miembro miembro = jsonMapper.readValue(cached, Miembro.class);
            long elapsed = System.currentTimeMillis() - inicio;
            return Optional.of(buildResponse(miembro, "CACHE Redis (~2ms)", elapsed));
        }

        Optional<Miembro> opt = repository.findById(id);
        if (opt.isEmpty()) {
            return Optional.empty();
        }

        try {
            Thread.sleep(75);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Miembro miembro = opt.get();
        redisTemplate.opsForValue().set(
                cacheKey,
                jsonMapper.writeValueAsString(miembro),
                Duration.ofSeconds(TTL_SEGUNDOS)
        );

        long elapsed = System.currentTimeMillis() - inicio;
        return Optional.of(buildResponse(miembro, "BASE DE DATOS (~80ms)", elapsed));
    }

    private Map<String, Object> buildResponse(Miembro miembro, String fuente, long tiempoMs) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("fuente", fuente);
        response.put("tiempoRespuestaMs", tiempoMs);
        response.put("ttlSegundos", TTL_SEGUNDOS);
        response.put("miembro", miembro);
        return response;
    }
}
