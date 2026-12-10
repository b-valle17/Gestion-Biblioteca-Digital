package com.gbd.svc_catalogo.service;

import com.gbd.svc_catalogo.model.Libro;
import com.gbd.svc_catalogo.repository.LibroRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class LibroService {

    private static final String CACHE_PREFIX = "catalogo:libro:";
    private static final long TTL_SEGUNDOS = 60L;

    private final LibroRepository libroRepository;
    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    public LibroService(LibroRepository libroRepository,
                        StringRedisTemplate redisTemplate,
                        JsonMapper jsonMapper) {
        this.libroRepository = libroRepository;
        this.redisTemplate = redisTemplate;
        this.jsonMapper = jsonMapper;
    }

    public Optional<Map<String, Object>> obtenerPorIsbn(String isbn) {
        long inicio = System.currentTimeMillis();
        String cacheKey = CACHE_PREFIX + isbn;

        String cachedJson = redisTemplate.opsForValue().get(cacheKey);
        if (cachedJson != null) {
            Libro libro = jsonMapper.readValue(cachedJson, Libro.class);
            long tiempoMs = System.currentTimeMillis() - inicio;
            return Optional.of(construirRespuesta(libro, "CACHE Redis (~2ms)", tiempoMs));
        }

        Optional<Libro> libroOpt = libroRepository.findById(isbn);
        if (libroOpt.isEmpty()) {
            return Optional.empty();
        }

        simularLatenciaBaseDatos();
        Libro libro = libroOpt.get();
        redisTemplate.opsForValue().set(
                cacheKey,
                jsonMapper.writeValueAsString(libro),
                Duration.ofSeconds(TTL_SEGUNDOS)
        );

        long tiempoMs = System.currentTimeMillis() - inicio;
        return Optional.of(construirRespuesta(libro, "BASE DE DATOS (~80ms)", tiempoMs));
    }

    public Libro crearLibro(Libro libro) {
        if (libro.getCopiasDisponibles() == null) {
            libro.setCopiasDisponibles(libro.getCopiasTotales());
        }
        if (libro.getDisponible() == null) {
            libro.setDisponible(libro.getCopiasDisponibles() != null && libro.getCopiasDisponibles() > 0);
        }
        Libro guardado = libroRepository.save(libro);
        redisTemplate.delete(CACHE_PREFIX + guardado.getIsbn());
        return guardado;
    }

    private Map<String, Object> construirRespuesta(Libro libro, String fuente, long tiempoMs) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("fuente", fuente);
        respuesta.put("tiempoRespuestaMs", tiempoMs);
        respuesta.put("ttlSegundos", TTL_SEGUNDOS);
        respuesta.put("libro", libro);
        return respuesta;
    }

    private void simularLatenciaBaseDatos() {
        try {
            Thread.sleep(75);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
