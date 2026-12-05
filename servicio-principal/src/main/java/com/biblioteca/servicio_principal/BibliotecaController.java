package com.biblioteca.servicio_principal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class BibliotecaController {

    private final AutorRepository autorRepo;
    private final LibroRepository libroRepo;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${auxiliar.url}")
    private String auxiliarUrl;

    public BibliotecaController(AutorRepository autorRepo, LibroRepository libroRepo) {
        this.autorRepo = autorRepo;
        this.libroRepo = libroRepo;
    }

    // --- AUTORES ---

    @GetMapping("/autores")
    public List<Autor> listarAutores() {
        List<Autor> autores = autorRepo.findAll();
        for (Autor a : autores) {
            for (Libro l : a.getLibros()) {
                ponerMulta(l);
            }
        }
        return autores;
    }

    @PostMapping("/autores")
    public ResponseEntity<?> crearAutor(@RequestBody Autor autor) {
        if (autor.getNombre() == null || autor.getNombre().isBlank()) {
            return ResponseEntity.badRequest().body("Falta el nombre del autor");
        }
        Autor guardado = autorRepo.save(autor);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @GetMapping("/autores/{id}/libros")
    public ResponseEntity<?> librosPorAutor(@PathVariable Long id) {
        if (!autorRepo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Autor no encontrado");
        }
        List<Libro> libros = libroRepo.findByAutorId(id);
        for (Libro l : libros) {
            ponerMulta(l);
        }
        return ResponseEntity.ok(libros);
    }

    // --- LIBROS ---

    @GetMapping("/libros")
    public List<Libro> listarLibros() {
        List<Libro> libros = libroRepo.findAll();
        for (Libro l : libros) {
            ponerMulta(l);
        }
        return libros;
    }

    @GetMapping("/libros/{id}")
    public ResponseEntity<?> buscarLibro(@PathVariable Long id) {
        Optional<Libro> encontrado = libroRepo.findById(id);
        if (encontrado.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Libro no encontrado");
        }
        Libro libro = encontrado.get();
        ponerMulta(libro);
        return ResponseEntity.ok(libro);
    }

    @PostMapping("/libros")
    public ResponseEntity<?> crearLibro(@RequestBody Map<String, Object> datos) {
        String titulo = (String) datos.get("titulo");
        String seccion = (String) datos.get("seccion");
        Object autorIdObj = datos.get("autorId");

        // Validacion basica -> 400 si faltan datos
        if (titulo == null || titulo.isBlank() || seccion == null || seccion.isBlank() || autorIdObj == null) {
            return ResponseEntity.badRequest().body("Faltan datos obligatorios: titulo, seccion, autorId");
        }

        Long autorId = Long.valueOf(autorIdObj.toString());
        Optional<Autor> autorOpt = autorRepo.findById(autorId);
        if (autorOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("El autorId no existe");
        }

        Libro nuevo = new Libro();
        nuevo.setTitulo(titulo.trim());
        nuevo.setSeccion(seccion.trim().toUpperCase());
        nuevo.setAutor(autorOpt.get());

        Libro guardado = libroRepo.save(nuevo);
        ponerMulta(guardado);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // Pregunta al servicio auxiliar por HTTP. Si esta caido, no truena (deja multaPorDia en null).
    private void ponerMulta(Libro libro) {
        try {
            String url = auxiliarUrl + "/api/multas/calcular?seccion=" + libro.getSeccion() + "&diasAtraso=1";
            Map<?, ?> resp = restTemplate.getForObject(url, Map.class);
            if (resp != null && resp.get("multaPorDia") != null) {
                libro.setMultaPorDia(Double.valueOf(resp.get("multaPorDia").toString()));
            }
        } catch (Exception e) {
            libro.setMultaPorDia(null);
        }
    }
}