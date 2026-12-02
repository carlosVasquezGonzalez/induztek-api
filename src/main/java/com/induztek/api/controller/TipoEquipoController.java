package com.induztek.api.controller;

import com.induztek.api.model.TipoEquipo;
import com.induztek.api.service.TipoEquipoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tipos-equipo")
public class TipoEquipoController {

    private final TipoEquipoService service;

    public TipoEquipoController(TipoEquipoService service) {
        this.service = service;
    }

    // GET /api/tipos-equipo
    @GetMapping
    public List<TipoEquipo> getAll() {
        return service.findAll();
    }

    // GET /api/tipos-equipo/{id}
    @GetMapping("/{id}")
    public TipoEquipo getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/tipos-equipo
    @PostMapping
    public ResponseEntity<TipoEquipo> create(@Valid @RequestBody TipoEquipo datos) {
        TipoEquipo creado = service.create(datos);
        return ResponseEntity.created(URI.create("/api/tipos-equipo/" + creado.getId())).body(creado);
    }

    // PUT /api/tipos-equipo/{id}
    @PutMapping("/{id}")
    public TipoEquipo update(@PathVariable Integer id, @Valid @RequestBody TipoEquipo datos) {
        return service.update(id, datos);
    }

    // DELETE /api/tipos-equipo/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}