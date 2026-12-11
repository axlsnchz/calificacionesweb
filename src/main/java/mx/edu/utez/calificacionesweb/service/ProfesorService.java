package mx.edu.utez.calificacionesweb.service;

import jakarta.persistence.EntityNotFoundException;
import mx.edu.utez.calificacionesweb.dto.profesor.ProfesorRequestDTO;
import mx.edu.utez.calificacionesweb.dto.profesor.ProfesorResponseDTO;
import mx.edu.utez.calificacionesweb.model.profesor.Profesor;
import mx.edu.utez.calificacionesweb.model.usuario.Roles;
import mx.edu.utez.calificacionesweb.model.usuario.Usuario;
import mx.edu.utez.calificacionesweb.repository.profesor.ProfesorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ProfesorService {

    private final ProfesorRepository profesorRepository;
    private final UsuarioService usuarioService;

    public ProfesorService(ProfesorRepository profesorRepository, UsuarioService usuarioService) {
        this.profesorRepository = profesorRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public ProfesorResponseDTO crear(ProfesorRequestDTO dto) {
        String numEmpleado = dto.getNum_empleado().trim().toUpperCase(Locale.ROOT);
        validarNumeroEmpleadoUnico(numEmpleado, null);

        Usuario usuario = resolverUsuario(dto);

        Profesor profesor = new Profesor();
        profesor.setNum_empleado(numEmpleado);
        profesor.setEspecialidad(dto.getEspecialidad() != null ? dto.getEspecialidad().trim() : null);
        profesor.setUsuario(usuario);

        return toResponseDTO(profesorRepository.save(profesor));
    }

    @Transactional(readOnly = true)
    public List<ProfesorResponseDTO> listar() {
        return profesorRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProfesorResponseDTO> listarActivos() {
        return profesorRepository.findAll().stream()
                .filter(p -> p.getUsuario() != null && p.getUsuario().isActivo())
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProfesorResponseDTO obtenerPorId(Long id) {
        return toResponseDTO(buscar(id));
    }

    @Transactional
    public ProfesorResponseDTO actualizar(Long id, ProfesorRequestDTO dto) {
        Profesor existente = buscar(id);
        String numEmpleado = dto.getNum_empleado().trim().toUpperCase(Locale.ROOT);
        validarNumeroEmpleadoUnico(numEmpleado, id);

        existente.setNum_empleado(numEmpleado);
        existente.setEspecialidad(dto.getEspecialidad() != null ? dto.getEspecialidad().trim() : null);

        if (dto.getId_usuario() != null
                && (existente.getUsuario() == null || !existente.getUsuario().getId_usuario().equals(dto.getId_usuario()))) {
            Usuario usuario = resolverUsuario(dto);
            existente.setUsuario(usuario);
        }

        return toResponseDTO(profesorRepository.save(existente));
    }

    @Transactional
    public ProfesorResponseDTO darDeBaja(Long id) {
        Profesor profesor = buscar(id);
        if (profesor.getUsuario() != null) {
            usuarioService.cambiarEstado(profesor.getUsuario().getId_usuario(), false);
        }
        return toResponseDTO(profesor);
    }

    private Usuario resolverUsuario(ProfesorRequestDTO dto) {
        if (dto.getId_usuario() != null) {
            Usuario usuario = usuarioService.obtenerPorId(dto.getId_usuario());
            if (usuario.getRol() != Roles.PROFESOR) {
                throw new IllegalStateException("El usuario seleccionado debe tener rol PROFESOR");
            }
            boolean yaAsignado = profesorRepository.findAll().stream()
                    .anyMatch(p -> p.getUsuario() != null
                            && p.getUsuario().getId_usuario().equals(usuario.getId_usuario()));
            if (yaAsignado) {
                throw new IllegalStateException("El usuario ya está asignado a otro profesor");
            }
            return usuario;
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(dto.getNombre());
        nuevoUsuario.setApellidos(dto.getApellidos());
        nuevoUsuario.setCorreo(dto.getCorreo());
        nuevoUsuario.setContraseña(dto.getContraseña());
        nuevoUsuario.setRol(Roles.PROFESOR);
        return usuarioService.crear(nuevoUsuario);
    }

    private void validarNumeroEmpleadoUnico(String numEmpleado, Long idActual) {
        boolean duplicado = profesorRepository.findAll().stream()
                .anyMatch(p -> numEmpleado.equalsIgnoreCase(p.getNum_empleado())
                        && (idActual == null || !p.getId_profesor().equals(idActual)));
        if (duplicado) {
            throw new IllegalStateException("Ya existe un profesor con el número de empleado " + numEmpleado);
        }
    }

    private Profesor buscar(Long id) {
        return profesorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El profesor no existe"));
    }

    private ProfesorResponseDTO toResponseDTO(Profesor p) {
        Usuario u = p.getUsuario();
        return new ProfesorResponseDTO(
                p.getId_profesor(),
                p.getNum_empleado(),
                p.getEspecialidad(),
                u != null ? u.getId_usuario() : null,
                u != null ? u.getNombre() + " " + u.getApellidos() : null,
                u != null ? u.getCorreo() : null,
                u != null && u.isActivo()
        );
    }
}