package co.edu.usco.pw.spring_restful_swagger.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.edu.usco.pw.spring_restful_swagger.model.TipoVehiculo;
import co.edu.usco.pw.spring_restful_swagger.repository.TipoVehiculoRepository;

@RestController
@RequestMapping("/tiposvehiculo")
public class TipoVehiculoController {

    private final TipoVehiculoRepository tipoRepo;

    @Autowired
    public TipoVehiculoController(TipoVehiculoRepository tipoRepo) {
        this.tipoRepo = tipoRepo;
    }

    // Listar tipos: accesible para ADMINISTRADOR, CLIENTE y ACOMODADOR
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CLIENTE','ACOMODADOR')")
    public List<TipoVehiculo> listar() {
        return tipoRepo.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','CLIENTE','ACOMODADOR')")
    public ResponseEntity<TipoVehiculo> obtener(@PathVariable Long id) {
        return tipoRepo.findById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
