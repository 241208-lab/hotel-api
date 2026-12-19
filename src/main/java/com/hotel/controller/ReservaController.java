package com.hotel.controller;

import com.hotel.model.Habitacion;
import com.hotel.model.Reserva;
import com.hotel.repository.HabitacionRepository;
import com.hotel.repository.ReservaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaRepository reservaRepo;
    private final HabitacionRepository habitacionRepo;

    public ReservaController(ReservaRepository reservaRepo, HabitacionRepository habitacionRepo) {
        this.reservaRepo = reservaRepo;
        this.habitacionRepo = habitacionRepo;
    }

    @GetMapping
    public List<Reserva> listar() {
        return reservaRepo.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reserva crear(@RequestBody Reserva reserva) {
        Long habId = reserva.getHabitacion().getId();
        Habitacion hab = habitacionRepo.findById(habId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Habitación no existe"));

        if (!"DISPONIBLE".equalsIgnoreCase(hab.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La habitación no está disponible");
        }

        hab.setEstado("OCUPADA");
        habitacionRepo.save(hab);
        reserva.setHabitacion(hab);
        reserva.setEstado("CONFIRMADA");
        return reservaRepo.save(reserva);
    }

    @PatchMapping("/{id}/finalizar")
    public Reserva finalizar(@PathVariable Long id) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));

        reserva.setEstado("FINALIZADA");
        Habitacion hab = reserva.getHabitacion();
        hab.setEstado("DISPONIBLE");
        habitacionRepo.save(hab);
        return reservaRepo.save(reserva);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
        reservaRepo.delete(reserva);
    }
}