package co.edu.usco.pw.spring_restful_swagger.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import co.edu.usco.pw.spring_restful_swagger.model.Parqueadero;
import co.edu.usco.pw.spring_restful_swagger.repository.ParqueaderoRepository;

@RestController
@RequestMapping("/parqueaderos")
public class ParqueaderoController {

    private final ParqueaderoRepository parqueaderoRepository;

    @Autowired
    public ParqueaderoController(ParqueaderoRepository parqueaderoRepository) {
        this.parqueaderoRepository = parqueaderoRepository;
    }

    // Visualizar lista de parqueaderos: ADMINISTRADOR, CLIENTE y ACOMODADOR
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CLIENTE','ACOMODADOR')")
    public List<Parqueadero> listar() {
        return parqueaderoRepository.findAll();
    }

    // Visualizar un parqueadero por id: ADMINISTRADOR, CLIENTE y ACOMODADOR
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CLIENTE','ACOMODADOR')")
    public ResponseEntity<Parqueadero> obtener(@PathVariable Long id) {
        return parqueaderoRepository.findById(id)
                .map(p -> ResponseEntity.ok(p))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Actualizar solo la ubicación (y opcionalmente horaSalida/horaEntrada si es necesario)
    // Solo ADMINISTRADOR y ACOMODADOR pueden actualizar ubicaciones
    @PatchMapping("/{id}/ubicacion")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ACOMODADOR')")
    public ResponseEntity<Parqueadero> actualizarUbicacion(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String nuevaUbicacion = body.get("ubicacion");
        if (nuevaUbicacion == null || nuevaUbicacion.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return parqueaderoRepository.findById(id).map(existing -> {
            existing.setUbicacion(nuevaUbicacion);
            Parqueadero saved = parqueaderoRepository.save(existing);
            return ResponseEntity.ok(saved);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Endpoint para actualizar más campos (solo ADMINISTRADOR)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Parqueadero> actualizarCompleto(@PathVariable Long id, @RequestBody Parqueadero updated) {
        return parqueaderoRepository.findById(id).map(existing -> {
            // Actualizar solo los campos permitidos
            if (updated.getPlaca() != null) existing.setPlaca(updated.getPlaca());
            if (updated.getHoraEntrada() != null) existing.setHoraEntrada(updated.getHoraEntrada());
            if (updated.getHoraSalida() != null) existing.setHoraSalida(updated.getHoraSalida());
            if (updated.getUbicacion() != null) existing.setUbicacion(updated.getUbicacion());
            if (updated.getTipoVehiculo() != null) existing.setTipoVehiculo(updated.getTipoVehiculo());
            Parqueadero saved = parqueaderoRepository.save(existing);
            return ResponseEntity.ok(saved);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
