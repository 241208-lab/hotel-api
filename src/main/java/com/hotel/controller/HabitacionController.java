package com.hotel.controller;

import com.hotel.model.Habitacion;
import com.hotel.repository.HabitacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/habitaciones")
public class HabitacionController {

    private final HabitacionRepository repo;

    public HabitacionController(HabitacionRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Habitacion> listar(@RequestParam(required = false) String estado) {
        if (estado != null && !estado.isBlank()) {
            return repo.findByEstado(estado.toUpperCase());
        }
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public Habitacion obtener(@PathVariable Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Habitación no encontrada"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Habitacion crear(@RequestBody Habitacion habitacion) {
        return repo.save(habitacion);
    }

    @PutMapping("/{id}")
    public Habitacion actualizar(@PathVariable Long id, @RequestBody Habitacion datos) {
        Habitacion hab = obtener(id);
        hab.setNumero(datos.getNumero());
        hab.setTipo(datos.getTipo());
        hab.setPrecioNoche(datos.getPrecioNoche());
        hab.setEstado(datos.getEstado());
        return repo.save(hab);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        repo.delete(obtener(id));
    }
}