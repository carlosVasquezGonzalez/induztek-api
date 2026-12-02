package com.induztek.api.controller;

import com.induztek.api.model.EquipoPrueba;
import com.induztek.api.service.EquipoPruebaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/equipos-prueba")
public class EquipoPruebaController {

    private final EquipoPruebaService service;

    public EquipoPruebaController(EquipoPruebaService service) {
        this.service = service;
    }

    // GET /api/equipos-prueba  (opcional: ?visitaId=1 para ver los equipos de una visita)
    @GetMapping
    public List<EquipoPrueba> getAll(@RequestParam(required = false) Integer visitaId) {
        return service.findAll(visitaId);
    }

    // GET /api/equipos-prueba/{id}
    @GetMapping("/{id}")
    public EquipoPrueba getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/equipos-prueba
    @PostMapping
    public ResponseEntity<EquipoPrueba> create(@Valid @RequestBody EquipoPrueba datos) {
        EquipoPrueba creado = service.create(datos);
        return ResponseEntity.created(URI.create("/api/equipos-prueba/" + creado.getId())).body(creado);
    }

    // PUT /api/equipos-prueba/{id}
    @PutMapping("/{id}")
    public EquipoPrueba update(@PathVariable Integer id, @Valid @RequestBody EquipoPrueba datos) {
        return service.update(id, datos);
    }

    // DELETE /api/equipos-prueba/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}