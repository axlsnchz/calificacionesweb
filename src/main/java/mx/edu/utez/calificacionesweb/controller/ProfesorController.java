package mx.edu.utez.calificacionesweb.controller;

import jakarta.validation.Valid;
import mx.edu.utez.calificacionesweb.dto.profesor.ProfesorRequestDTO;
import mx.edu.utez.calificacionesweb.dto.profesor.ProfesorResponseDTO;
import mx.edu.utez.calificacionesweb.service.ProfesorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profesores")
@CrossOrigin(origins = "*")
public class ProfesorController {

    private final ProfesorService profesorService;

    public ProfesorController(ProfesorService profesorService) {
        this.profesorService = profesorService;
    }

    @PostMapping
    public ResponseEntity<ProfesorResponseDTO> crear(@Valid @RequestBody ProfesorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profesorService.crear(dto));
    }

    @GetMapping
    public ResponseEntity<List<ProfesorResponseDTO>> listar() {
        return ResponseEntity.ok(profesorService.listar());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ProfesorResponseDTO>> activos() {
        return ResponseEntity.ok(profesorService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfesorResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(profesorService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfesorResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProfesorRequestDTO dto) {
        return ResponseEntity.ok(profesorService.actualizar(id, dto));
    }

    @PatchMapping("/{id}/baja")
    public ResponseEntity<ProfesorResponseDTO> darDeBaja(@PathVariable Long id) {
        return ResponseEntity.ok(profesorService.darDeBaja(id));
    }
}