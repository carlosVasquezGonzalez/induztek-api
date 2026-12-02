package com.induztek.api.controller;

import com.induztek.api.model.Direccion;
import com.induztek.api.service.DireccionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/direcciones")
public class DireccionController {

    private final DireccionService service;

    public DireccionController(DireccionService service) {
        this.service = service;
    }

    // GET /api/direcciones  (opcional: ?clienteId=1)
    @GetMapping
    public List<Direccion> getAll(@RequestParam(required = false) Integer clienteId) {
        return service.findAll(clienteId);
    }

    // GET /api/direcciones/{id}
    @GetMapping("/{id}")
    public Direccion getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/direcciones
    @PostMapping
    public ResponseEntity<Direccion> create(@Valid @RequestBody Direccion datos) {
        Direccion creada = service.create(datos);
        return ResponseEntity.created(URI.create("/api/direcciones/" + creada.getId())).body(creada);
    }

    // PUT /api/direcciones/{id}
    @PutMapping("/{id}")
    public Direccion update(@PathVariable Integer id, @Valid @RequestBody Direccion datos) {
        return service.update(id, datos);
    }

    // DELETE /api/direcciones/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}