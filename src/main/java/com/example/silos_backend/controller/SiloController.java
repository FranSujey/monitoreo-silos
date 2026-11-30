package com.example.silos_backend.controller;

import com.example.silos_backend.model.Silo;
import com.example.silos_backend.repository.SiloRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/silos")
@CrossOrigin(origins = "*")
public class SiloController {

    private final SiloRepository repository;

    public SiloController(SiloRepository repository) {
        this.repository = repository;
    }

    // 1. READ (Listar todos)
    @GetMapping
    public List<Silo> obtenerTodos() {
        return repository.findAll();
    }

    // 2. CREATE (Crear nuevo silo)
    @PostMapping
    public Silo crearSilo(@RequestBody Silo silo) {
        return repository.save(silo);
    }

    // 3. UPDATE (Actualizar stock/estado del silo)
    @PutMapping("/{id}")
    public ResponseEntity<Silo> actualizarSilo(@PathVariable Integer id, @RequestBody Silo datos) {
        return repository.findById(id)
                .map(silo -> {
                    silo.setGranjaId(datos.getGranjaId());
                    silo.setCapacidadTotal(datos.getCapacidadTotal());
                    silo.setCantidadDisponible(datos.getCantidadDisponible());
                    silo.setPorcentajeLlenado(datos.getPorcentajeLlenado());
                    silo.setTipoAlimento(datos.getTipoAlimento());
                    silo.setEstado(datos.getEstado());
                    return ResponseEntity.ok(repository.save(silo));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 4. DELETE (Eliminar silo)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarSilo(@PathVariable Integer id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
