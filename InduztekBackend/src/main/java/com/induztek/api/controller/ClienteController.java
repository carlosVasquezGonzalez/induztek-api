package com.induztek.api.controller;

import com.induztek.api.model.Cliente;
import com.induztek.api.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    // GET /api/clientes
    @GetMapping
    public List<Cliente> getAll() {
        return service.findAll();
    }

    // GET /api/clientes/{id}
    @GetMapping("/{id}")
    public Cliente getById(@PathVariable Integer id) {
        return service.findById(id);
    }

    // POST /api/clientes
    @PostMapping
    public ResponseEntity<Cliente> create(@Valid @RequestBody Cliente datos) {
        Cliente creado = service.create(datos);
        return ResponseEntity.created(URI.create("/api/clientes/" + creado.getId())).body(creado);
    }

    // PUT /api/clientes/{id}
    @PutMapping("/{id}")
    public Cliente update(@PathVariable Integer id, @Valid @RequestBody Cliente datos) {
        return service.update(id, datos);
    }

    // DELETE /api/clientes/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}