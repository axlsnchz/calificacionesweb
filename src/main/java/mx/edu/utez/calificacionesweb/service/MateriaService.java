package mx.edu.utez.calificacionesweb.service;

import jakarta.persistence.EntityNotFoundException;
import mx.edu.utez.calificacionesweb.dto.materia.MateriaRequestDTO;
import mx.edu.utez.calificacionesweb.dto.materia.MateriaResponseDTO;
import mx.edu.utez.calificacionesweb.model.carrera.Carrera;
import mx.edu.utez.calificacionesweb.model.materia.Materia;
import mx.edu.utez.calificacionesweb.model.profesor.Profesor;
import mx.edu.utez.calificacionesweb.model.usuario.Usuario;
import mx.edu.utez.calificacionesweb.repository.carrera.CarreraRepository;
import mx.edu.utez.calificacionesweb.repository.materia.MateriaRepository;
import mx.edu.utez.calificacionesweb.repository.profesor.ProfesorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MateriaService {

    private final MateriaRepository materiaRepository;
    private final CarreraRepository carreraRepository;
    private final ProfesorRepository profesorRepository;

    public MateriaService(
            MateriaRepository materiaRepository,
            CarreraRepository carreraRepository,
            ProfesorRepository profesorRepository) {
        this.materiaRepository = materiaRepository;
        this.carreraRepository = carreraRepository;
        this.profesorRepository = profesorRepository;
    }

    @Transactional
    public MateriaResponseDTO crear(MateriaRequestDTO dto) {
        Carrera carrera = carreraRepository.findById(dto.getId_carrera())
                .orElseThrow(() -> new EntityNotFoundException("La carrera no existe"));

        Profesor profesor = obtenerProfesorActivo(dto.getId_profesor());
        validarCuatrimestre(dto.getCuatrimestre(), carrera);

        Materia materia = new Materia();
        materia.setNombre(dto.getNombre().trim());
        materia.setCuatrimestre(dto.getCuatrimestre());
        materia.setCreditos(dto.getCreditos());
        materia.setCarrera(carrera);
        materia.setProfesor(profesor);

        return toResponseDTO(materiaRepository.save(materia));
    }

    @Transactional
    public MateriaResponseDTO actualizar(Long id, MateriaRequestDTO dto) {
        Materia materia = buscar(id);
        Carrera carrera = carreraRepository.findById(dto.getId_carrera())
                .orElseThrow(() -> new EntityNotFoundException("La carrera no existe"));

        Profesor profesor = obtenerProfesorActivo(dto.getId_profesor());
        validarCuatrimestre(dto.getCuatrimestre(), carrera);

        materia.setNombre(dto.getNombre().trim());
        materia.setCuatrimestre(dto.getCuatrimestre());
        materia.setCreditos(dto.getCreditos());
        materia.setCarrera(carrera);
        materia.setProfesor(profesor);

        return toResponseDTO(materiaRepository.save(materia));
    }

    @Transactional(readOnly = true)
    public List<MateriaResponseDTO> listar() {
        return materiaRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public MateriaResponseDTO obtenerPorId(Long id) {
        return toResponseDTO(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<MateriaResponseDTO> listarPorCarrera(Long carreraId) {
        Carrera carrera = carreraRepository.findById(carreraId)
                .orElseThrow(() -> new EntityNotFoundException("La carrera no existe"));
        return materiaRepository.findByCarrera(carrera).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private Profesor obtenerProfesorActivo(Long profesorId) {
        Profesor profesor = profesorRepository.findById(profesorId)
                .orElseThrow(() -> new EntityNotFoundException("El profesor no existe"));
        if (profesor.getUsuario() == null || !profesor.getUsuario().isActivo()) {
            throw new IllegalStateException("El profesor no está activo");
        }
        return profesor;
    }

    private void validarCuatrimestre(int cuatrimestre, Carrera carrera) {
        if (cuatrimestre < 1 || cuatrimestre > carrera.getNumCuatrimestres()) {
            throw new IllegalStateException(
                    "El cuatrimestre debe estar entre 1 y " + carrera.getNumCuatrimestres());
        }
    }

    private Materia buscar(Long id) {
        return materiaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La materia no existe"));
    }

    private MateriaResponseDTO toResponseDTO(Materia m) {
        Carrera c = m.getCarrera();
        Profesor p = m.getProfesor();
        Usuario u = p != null ? p.getUsuario() : null;

        return new MateriaResponseDTO(
                m.getId_materia(),
                m.getNombre(),
                m.getCuatrimestre(),
                m.getCreditos(),
                c != null ? c.getId() : null,
                c != null ? c.getNombre() : null,
                p != null ? p.getId_profesor() : null,
                u != null ? u.getNombre() + " " + u.getApellidos() : null
        );
    }
}