package com.induztek.api.controller;

import com.induztek.api.model.Visita;
import com.induztek.api.service.VisitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/visitas")
public class VisitaController {

    private final VisitaService service;

    public VisitaController(VisitaService service) {
        this.service = service;
    }

    // GET /api/visitas  (opcional: ?tecnicoId=2 para ver solo las de un técnico)
    @GetMapping
    public List<Visita> getAll(@RequestParam(required = false) Integer tecnicoId) {
        return service.findAll(tecnicoId);
    }

    // GET /api/visitas/{id}
    @GetMapping("/{id}")
    public Visita getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/visitas
    @PostMapping
    public ResponseEntity<Visita> create(@Valid @RequestBody Visita datos) {
        Visita creada = service.create(datos);
        return ResponseEntity.created(URI.create("/api/visitas/" + creada.getId())).body(creada);
    }

    // PUT /api/visitas/{id}
    @PutMapping("/{id}")
    public Visita update(@PathVariable Integer id, @Valid @RequestBody Visita datos) {
        return service.update(id, datos);
    }

    // DELETE /api/visitas/{id}  (borra también sus equipos)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}