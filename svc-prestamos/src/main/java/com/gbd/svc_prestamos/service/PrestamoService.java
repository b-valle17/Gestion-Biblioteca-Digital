package com.gbd.svc_prestamos.service;

import com.gbd.svc_prestamos.model.Prestamo;
import com.gbd.svc_prestamos.repository.PrestamoRepository;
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
public class PrestamoService {

    private static final String CACHE_PREFIX = "prestamos:prestamo:";
    private static final long TTL_SEGUNDOS = 60L;
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    private final PrestamoRepository repository;
    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    public PrestamoService(PrestamoRepository repository,
                           StringRedisTemplate redisTemplate,
                           JsonMapper jsonMapper) {
        this.repository = repository;
        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
    }

    public Prestamo crearPrestamo(Prestamo prestamo) {
        LocalDate hoy = LocalDate.now();
        if (prestamo.getId() == null || prestamo.getId().isBlank()) {
            prestamo.setId("PRE-" + System.currentTimeMillis());
        }
        if (prestamo.getFechaPrestamo() == null || prestamo.getFechaPrestamo().isBlank()) {
            prestamo.setFechaPrestamo(hoy.format(FORMATO_FECHA));
        }
        if (prestamo.getFechaDevolucionEstimada() == null || prestamo.getFechaDevolucionEstimada().isBlank()) {
            prestamo.setFechaDevolucionEstimada(hoy.plusDays(14).format(FORMATO_FECHA));
        }
        prestamo.setFechaDevolucionReal(null);
        if (prestamo.getEstado() == null || prestamo.getEstado().isBlank()) {
            prestamo.setEstado("ACTIVO");
        }
        return repository.save(prestamo);
    }

    public Optional<Map<String, Object>> obtenerPorId(String id) {
        long inicio = System.currentTimeMillis();
        String cacheKey = CACHE_PREFIX + id;

        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            Prestamo prestamo = jsonMapper.readValue(cached, Prestamo.class);
            long elapsed = System.currentTimeMillis() - inicio;
            return Optional.of(buildResponse(prestamo, "CACHE Redis (~2ms)", elapsed));
        }

        Optional<Prestamo> opt = repository.findById(id);
        if (opt.isEmpty()) {
            return Optional.empty();
        }

        try {
            Thread.sleep(75);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Prestamo prestamo = opt.get();
        redisTemplate.opsForValue().set(
                cacheKey,
                jsonMapper.writeValueAsString(prestamo),
                Duration.ofSeconds(TTL_SEGUNDOS)
        );

        long elapsed = System.currentTimeMillis() - inicio;
        return Optional.of(buildResponse(prestamo, "BASE DE DATOS (~80ms)", elapsed));
    }

    public Optional<Prestamo> devolverPrestamo(String id) {
        Optional<Prestamo> opt = repository.findById(id);
        if (opt.isEmpty()) {
            return Optional.empty();
        }

        Prestamo prestamo = opt.get();
        prestamo.setEstado("DEVUELTO");
        prestamo.setFechaDevolucionReal(LocalDate.now().format(FORMATO_FECHA));
        Prestamo guardado = repository.save(prestamo);

        redisTemplate.delete(CACHE_PREFIX + id);
        return Optional.of(guardado);
    }

    private Map<String, Object> buildResponse(Prestamo prestamo, String fuente, long tiempoMs) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("fuente", fuente);
        response.put("tiempoRespuestaMs", tiempoMs);
        response.put("ttlSegundos", TTL_SEGUNDOS);
        response.put("prestamo", prestamo);
        return response;
    }
}
