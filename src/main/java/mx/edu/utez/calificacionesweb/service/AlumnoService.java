package mx.edu.utez.calificacionesweb.service;

import jakarta.persistence.EntityNotFoundException;
import mx.edu.utez.calificacionesweb.dto.alumno.AlumnoRequestDTO;
import mx.edu.utez.calificacionesweb.dto.alumno.AlumnoResponseDTO;
import mx.edu.utez.calificacionesweb.dto.alumno.PromedioAlumnoDTO;
import mx.edu.utez.calificacionesweb.model.alumno.Alumno;
import mx.edu.utez.calificacionesweb.model.calificacion.Calificacion;
import mx.edu.utez.calificacionesweb.model.grupo.Grupo;
import mx.edu.utez.calificacionesweb.model.usuario.Roles;
import mx.edu.utez.calificacionesweb.model.usuario.Usuario;
import mx.edu.utez.calificacionesweb.repository.alumno.AlumnoRepository;
import mx.edu.utez.calificacionesweb.repository.calificacion.CalificacionRepository;
import mx.edu.utez.calificacionesweb.repository.grupo.GrupoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AlumnoService {

    private final AlumnoRepository alumnoRepository;
    private final GrupoRepository grupoRepository;
    private final CalificacionRepository calificacionRepository;
    private final UsuarioService usuarioService;

    public AlumnoService(
            AlumnoRepository alumnoRepository,
            GrupoRepository grupoRepository,
            CalificacionRepository calificacionRepository,
            UsuarioService usuarioService) {
        this.alumnoRepository = alumnoRepository;
        this.grupoRepository = grupoRepository;
        this.calificacionRepository = calificacionRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional
    public AlumnoResponseDTO crear(AlumnoRequestDTO dto) {
        String matricula = dto.getMatricula().trim().toUpperCase(Locale.ROOT);
        if (alumnoRepository.existsByMatricula(matricula)) {
            throw new IllegalStateException("Ya existe un alumno con la matrícula " + matricula);
        }

        Grupo grupo = grupoRepository.findById(dto.getId_grupo())
                .orElseThrow(() -> new EntityNotFoundException("El grupo no existe"));

        Usuario usuario = resolverUsuario(dto);

        Alumno alumno = new Alumno();
        alumno.setMatricula(matricula);
        alumno.setTelefono(dto.getTelefono() != null ? dto.getTelefono().trim() : null);
        alumno.setEstado(dto.getEstado() == null || dto.getEstado().isBlank()
                ? "ACTIVO"
                : dto.getEstado().trim().toUpperCase(Locale.ROOT));
        alumno.setGrupo(grupo);
        alumno.setUsuario(usuario);

        return toResponseDTO(alumnoRepository.save(alumno));
    }

    @Transactional(readOnly = true)
    public List<AlumnoResponseDTO> listar() {
        return alumnoRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AlumnoResponseDTO> listarActivos() {
        return alumnoRepository.findAll().stream()
                .filter(a -> "ACTIVO".equalsIgnoreCase(a.getEstado()))
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public AlumnoResponseDTO obtenerPorId(Long id) {
        return toResponseDTO(buscar(id));
    }

    @Transactional
    public AlumnoResponseDTO actualizar(Long id, AlumnoRequestDTO dto) {
        Alumno alumno = buscar(id);
        String matricula = dto.getMatricula().trim().toUpperCase(Locale.ROOT);

        alumnoRepository.findByMatricula(matricula).ifPresent(otro -> {
            if (!otro.getId_alumno().equals(id)) {
                throw new IllegalStateException("Ya existe un alumno con la matrícula " + matricula);
            }
        });

        Grupo grupo = grupoRepository.findById(dto.getId_grupo())
                .orElseThrow(() -> new EntityNotFoundException("El grupo no existe"));

        alumno.setMatricula(matricula);
        alumno.setTelefono(dto.getTelefono() != null ? dto.getTelefono().trim() : null);
        alumno.setGrupo(grupo);

        if (dto.getEstado() != null && !dto.getEstado().isBlank()) {
            alumno.setEstado(dto.getEstado().trim().toUpperCase(Locale.ROOT));
        }

        return toResponseDTO(alumnoRepository.save(alumno));
    }

    @Transactional(readOnly = true)
    public PromedioAlumnoDTO calcularPromedio(Long id) {
        buscar(id);
        List<Calificacion> calificaciones = calificacionRepository.findByAlumnoId(id);
        double promedio = calificaciones.stream()
                .mapToDouble(Calificacion::getCalificacion)
                .average()
                .orElse(0.0);
        return new PromedioAlumnoDTO(id, promedio, calificaciones.size());
    }

    @Transactional
    public AlumnoResponseDTO darDeBaja(Long id) {
        Alumno alumno = buscar(id);
        alumno.setEstado("BAJA");
        if (alumno.getUsuario() != null) {
            usuarioService.cambiarEstado(alumno.getUsuario().getId_usuario(), false);
        }
        return toResponseDTO(alumnoRepository.save(alumno));
    }

    private Usuario resolverUsuario(AlumnoRequestDTO dto) {
        if (dto.getId_usuario() != null) {
            Usuario usuario = usuarioService.obtenerPorId(dto.getId_usuario());
            if (usuario.getRol() != Roles.ALUMNO) {
                throw new IllegalStateException("El usuario seleccionado debe tener rol ALUMNO");
            }
            if (alumnoRepository.findByUsuario(usuario).isPresent()) {
                throw new IllegalStateException("El usuario ya está asignado a otro alumno");
            }
            return usuario;
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(dto.getNombre());
        nuevoUsuario.setApellidos(dto.getApellidos());
        nuevoUsuario.setCorreo(dto.getCorreo());
        nuevoUsuario.setContraseña(dto.getContraseña());
        nuevoUsuario.setRol(Roles.ALUMNO);
        return usuarioService.crear(nuevoUsuario);
    }

    private Alumno buscar(Long id) {
        return alumnoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El alumno no existe"));
    }

    private AlumnoResponseDTO toResponseDTO(Alumno a) {
        Usuario u = a.getUsuario();
        Grupo g = a.getGrupo();
        String nombreCompleto = u != null ? u.getNombre() + " " + u.getApellidos() : null;
        String grupoLabel = (g != null && g.getGeneracion() != null)
                ? g.getCuatrimestre_actual() + "° " + g.getLetra() + " (" + g.getGeneracion().getNombre() + ")"
                : (g != null ? g.getCuatrimestre_actual() + "° " + g.getLetra() : null);
        String carreraNombre = (g != null && g.getGeneracion() != null && g.getGeneracion().getCarrera() != null)
                ? g.getGeneracion().getCarrera().getNombre()
                : null;

        return new AlumnoResponseDTO(
                a.getId_alumno(),
                a.getMatricula(),
                a.getTelefono(),
                a.getEstado(),
                u != null ? u.getId_usuario() : null,
                nombreCompleto,
                u != null ? u.getCorreo() : null,
                g != null ? g.getId_grupo() : null,
                grupoLabel,
                g != null ? g.getCuatrimestre_actual() : null,
                carreraNombre
        );
    }
}