package mx.edu.utez.calificacionesweb.controller;

import jakarta.validation.Valid;
import mx.edu.utez.calificacionesweb.dto.materia.MateriaRequestDTO;
import mx.edu.utez.calificacionesweb.dto.materia.MateriaResponseDTO;
import mx.edu.utez.calificacionesweb.service.MateriaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materias")
@CrossOrigin(origins = "*")
public class MateriaController {

    private final MateriaService materiaService;

    public MateriaController(MateriaService materiaService) {
        this.materiaService = materiaService;
    }

    @PostMapping
    public ResponseEntity<MateriaResponseDTO> crear(@Valid @RequestBody MateriaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materiaService.crear(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MateriaResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MateriaRequestDTO dto) {
        return ResponseEntity.ok(materiaService.actualizar(id, dto));
    }

    @GetMapping
    public ResponseEntity<List<MateriaResponseDTO>> listar() {
        return ResponseEntity.ok(materiaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MateriaResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(materiaService.obtenerPorId(id));
    }

    @GetMapping("/carrera/{carreraId}")
    public ResponseEntity<List<MateriaResponseDTO>> porCarrera(@PathVariable Long carreraId) {
        return ResponseEntity.ok(materiaService.listarPorCarrera(carreraId));
    }
}