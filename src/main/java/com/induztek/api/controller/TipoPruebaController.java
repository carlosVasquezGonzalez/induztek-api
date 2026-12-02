package com.induztek.api.controller;

import com.induztek.api.model.TipoPrueba;
import com.induztek.api.service.TipoPruebaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tipos-prueba")
public class TipoPruebaController {

    private final TipoPruebaService service;

    public TipoPruebaController(TipoPruebaService service) {
        this.service = service;
    }

    // GET /api/tipos-prueba
    @GetMapping
    public List<TipoPrueba> getAll() {
        return service.findAll();
    }

    // GET /api/tipos-prueba/{id}
    @GetMapping("/{id}")
    public TipoPrueba getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/tipos-prueba
    @PostMapping
    public ResponseEntity<TipoPrueba> create(@Valid @RequestBody TipoPrueba datos) {
        TipoPrueba creado = service.create(datos);
        return ResponseEntity.created(URI.create("/api/tipos-prueba/" + creado.getId())).body(creado);
    }

    // PUT /api/tipos-prueba/{id}
    @PutMapping("/{id}")
    public TipoPrueba update(@PathVariable Integer id, @Valid @RequestBody TipoPrueba datos) {
        return service.update(id, datos);
    }

    // DELETE /api/tipos-prueba/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}