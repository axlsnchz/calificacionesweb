package mx.edu.utez.calificacionesweb.controller;

import mx.edu.utez.calificacionesweb.model.usuario.Roles;
import mx.edu.utez.calificacionesweb.model.usuario.Usuario;
import mx.edu.utez.calificacionesweb.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@RequestBody Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(usuario));
    }

    @GetMapping
    public ResponseEntity<List<Usuario>> listar(@RequestParam(required = false) Roles rol) {
        return ResponseEntity.ok(rol == null ? usuarioService.listar() : usuarioService.listarPorRol(rol));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        return ResponseEntity.ok(usuarioService.actualizar(id, usuario));
    }

    @PatchMapping("/{id}/baja")
    public ResponseEntity<Usuario> darDeBaja(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, false));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<Usuario> activar(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, true));
    }
}
