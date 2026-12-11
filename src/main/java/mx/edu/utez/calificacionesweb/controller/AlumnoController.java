package mx.edu.utez.calificacionesweb.controller;

import jakarta.validation.Valid;
import mx.edu.utez.calificacionesweb.dto.alumno.AlumnoRequestDTO;
import mx.edu.utez.calificacionesweb.dto.alumno.AlumnoResponseDTO;
import mx.edu.utez.calificacionesweb.dto.alumno.PromedioAlumnoDTO;
import mx.edu.utez.calificacionesweb.service.AlumnoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alumnos")
@CrossOrigin(origins = "*")
public class AlumnoController {

    private final AlumnoService alumnoService;

    public AlumnoController(AlumnoService alumnoService) {
        this.alumnoService = alumnoService;
    }

    @PostMapping
    public ResponseEntity<AlumnoResponseDTO> crear(@Valid @RequestBody AlumnoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alumnoService.crear(dto));
    }

    @GetMapping
    public ResponseEntity<List<AlumnoResponseDTO>> listar() {
        return ResponseEntity.ok(alumnoService.listar());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<AlumnoResponseDTO>> activos() {
        return ResponseEntity.ok(alumnoService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlumnoResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(alumnoService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlumnoResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody AlumnoRequestDTO dto) {
        return ResponseEntity.ok(alumnoService.actualizar(id, dto));
    }

    @GetMapping("/{id}/promedio")
    public ResponseEntity<PromedioAlumnoDTO> promedio(@PathVariable Long id) {
        return ResponseEntity.ok(alumnoService.calcularPromedio(id));
    }

    @PatchMapping("/{id}/baja")
    public ResponseEntity<AlumnoResponseDTO> darDeBaja(@PathVariable Long id) {
        return ResponseEntity.ok(alumnoService.darDeBaja(id));
    }
}