package mx.edu.utez.calificacionesweb.service;

import jakarta.persistence.EntityNotFoundException;
import mx.edu.utez.calificacionesweb.model.usuario.Roles;
import mx.edu.utez.calificacionesweb.model.usuario.Usuario;
import mx.edu.utez.calificacionesweb.repository.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Usuario crear(Usuario usuario) {
        validar(usuario, true);
        String correo = normalizarCorreo(usuario.getCorreo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalStateException("Ya existe un usuario con el correo " + correo);
        }

        Usuario nuevo = new Usuario();
        nuevo.setNombre(usuario.getNombre().trim());
        nuevo.setApellidos(usuario.getApellidos().trim());
        nuevo.setCorreo(correo);
        nuevo.setContraseña(usuario.getContraseña());
        nuevo.setRol(usuario.getRol());
        nuevo.setActivo(true);
        nuevo.setFecha_registro(LocalDate.now());
        return usuarioRepository.save(nuevo);
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarPorRol(Roles rol) {
        return usuarioRepository.findByRol(rol);
    }

    @Transactional(readOnly = true)
    public Usuario obtenerPorId(Long id) {
        return buscar(id);
    }

    @Transactional
    public Usuario actualizar(Long id, Usuario datos) {
        Usuario usuario = buscar(id);
        validar(datos, false);

        String correo = normalizarCorreo(datos.getCorreo());
        usuarioRepository.findByCorreo(correo).ifPresent(otro -> {
            if (!otro.getId_usuario().equals(id)) {
                throw new IllegalStateException("Ya existe un usuario con el correo " + correo);
            }
        });

        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellidos(datos.getApellidos().trim());
        usuario.setCorreo(correo);
        usuario.setRol(datos.getRol());
        if (datos.getContraseña() != null && !datos.getContraseña().isBlank()) {
            validarContraseña(datos.getContraseña());
            usuario.setContraseña(datos.getContraseña());
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario cambiarEstado(Long id, boolean activo) {
        Usuario usuario = buscar(id);
        usuario.setActivo(activo);
        return usuarioRepository.save(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El usuario con ID " + id + " no existe"));
    }

    private void validar(Usuario usuario, boolean contraseñaObligatoria) {
        if (usuario.getNombre() == null || usuario.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (usuario.getApellidos() == null || usuario.getApellidos().isBlank()) {
            throw new IllegalArgumentException("Los apellidos son obligatorios");
        }
        if (usuario.getCorreo() == null || usuario.getCorreo().isBlank()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }
        if (!usuario.getCorreo().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("El correo no tiene un formato valido");
        }
        if (usuario.getRol() == null) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }
        if (contraseñaObligatoria) {
            if (usuario.getContraseña() == null || usuario.getContraseña().isBlank()) {
                throw new IllegalArgumentException("La contraseña es obligatoria");
            }
            validarContraseña(usuario.getContraseña());
        }
    }

    private void validarContraseña(String contraseña) {
        if (contraseña.length() < 6 || contraseña.length() > 12) {
            throw new IllegalArgumentException("La contraseña debe tener entre 6 y 12 caracteres");
        }
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
