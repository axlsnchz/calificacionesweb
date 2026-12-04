package mx.edu.utez.calificacionesweb.service;

import jakarta.persistence.EntityNotFoundException;
import mx.edu.utez.calificacionesweb.model.alumno.Alumno;
import mx.edu.utez.calificacionesweb.model.calificacion.Calificacion;
import mx.edu.utez.calificacionesweb.model.grupo.Grupo;
import mx.edu.utez.calificacionesweb.model.materia.Materia;
import mx.edu.utez.calificacionesweb.model.profesor.Profesor;
import mx.edu.utez.calificacionesweb.model.unidad.Unidad;
import mx.edu.utez.calificacionesweb.repository.alumno.AlumnoRepository;
import mx.edu.utez.calificacionesweb.repository.calificacion.CalificacionRepository;
import mx.edu.utez.calificacionesweb.repository.grupo.GrupoRepository;
import mx.edu.utez.calificacionesweb.repository.materia.MateriaRepository;
import mx.edu.utez.calificacionesweb.repository.profesor.ProfesorRepository;
import mx.edu.utez.calificacionesweb.repository.unidad.UnidadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GrupoService {

    private final GrupoRepository grupoRepository;
    private final ProfesorRepository profesorRepository;
    private final MateriaRepository materiaRepository;
    private final UnidadRepository unidadRepository;
    private final AlumnoRepository alumnoRepository;
    private final CalificacionRepository calificacionRepository;

    public GrupoService(GrupoRepository grupoRepository,
                        ProfesorRepository profesorRepository,
                        MateriaRepository materiaRepository,
                        UnidadRepository unidadRepository,
                        AlumnoRepository alumnoRepository,
                        CalificacionRepository calificacionRepository) {
        this.grupoRepository = grupoRepository;
        this.profesorRepository = profesorRepository;
        this.materiaRepository = materiaRepository;
        this.unidadRepository = unidadRepository;
        this.alumnoRepository = alumnoRepository;
        this.calificacionRepository = calificacionRepository;
    }

    @Transactional(readOnly = true)
    public List<Grupo> listarPorProfesor(Long profesorId) {
        Profesor profesor = profesorRepository.findById(profesorId)
                .orElseThrow(() -> new EntityNotFoundException("El profesor con ID " + profesorId + " no existe"));
        List<Materia> materias = materiaRepository.findByProfesor(profesor);

        return grupoRepository.findByEstado("ACTIVO").stream()
                .filter(g -> g.getGeneracion() != null && g.getGeneracion().getCarrera() != null)
                .filter(g -> materias.stream().anyMatch(m ->
                        m.getCuatrimestre() == g.getCuatrimestre_actual()
                                && m.getCarrera().getId().equals(g.getGeneracion().getCarrera().getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> avance(Long grupoId) {
        Grupo grupo = buscar(grupoId);

        List<Unidad> unidades = new ArrayList<>();
        for (Materia m : materiaRepository.findByCarrera(grupo.getGeneracion().getCarrera())) {
            if (m.getCuatrimestre() == grupo.getCuatrimestre_actual()) {
                unidades.addAll(unidadRepository.findByMateriaIdOrderByNumeroAsc(m.getId_materia()));
            }
        }

        List<Alumno> alumnos = alumnoRepository.findByGrupo(grupo).stream()
                .filter(a -> "ACTIVO".equalsIgnoreCase(a.getEstado()))
                .toList();

        Map<Long, Integer> calificadasPorAlumno = new HashMap<>();
        for (Unidad u : unidades) {
            for (Calificacion c : calificacionRepository.findByUnidadId(u.getId_unidad())) {
                calificadasPorAlumno.merge(c.getAlumno().getId_alumno(), 1, Integer::sum);
            }
        }

        int registradas = 0;
        List<Map<String, Object>> detalleAlumnos = new ArrayList<>();
        for (Alumno a : alumnos) {
            int calificadas = calificadasPorAlumno.getOrDefault(a.getId_alumno(), 0);
            registradas += calificadas;

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id_alumno", a.getId_alumno());
            item.put("matricula", a.getMatricula());
            item.put("calificadas", calificadas);
            item.put("esperadas", unidades.size());
            item.put("completo", calificadas == unidades.size());
            detalleAlumnos.add(item);
        }

        int esperadas = unidades.size() * alumnos.size();
        Map<String, Object> avance = new LinkedHashMap<>();
        avance.put("id_grupo", grupo.getId_grupo());
        avance.put("cuatrimestreActual", grupo.getCuatrimestre_actual());
        avance.put("totalAlumnos", alumnos.size());
        avance.put("calificacionesEsperadas", esperadas);
        avance.put("calificacionesRegistradas", registradas);
        avance.put("calificacionesPendientes", esperadas - registradas);
        avance.put("puedeAvanzar", esperadas > 0 && registradas == esperadas);
        avance.put("alumnos", detalleAlumnos);
        return avance;
    }

    @Transactional
    public Grupo avanzar(Long grupoId) {
        Grupo grupo = buscar(grupoId);
        if (!(boolean) avance(grupoId).get("puedeAvanzar")) {
            throw new IllegalStateException("Aún faltan calificaciones para poder avanzar de cuatrimestre");
        }
        if (grupo.getCuatrimestre_actual() >= grupo.getGeneracion().getCarrera().getNumCuatrimestres()) {
            throw new IllegalStateException("El grupo ya esta en el último cuatrimestre de la carrera");
        }
        grupo.setCuatrimestre_actual(grupo.getCuatrimestre_actual() + 1);
        return grupoRepository.save(grupo);
    }

    private Grupo buscar(Long id) {
        return grupoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El grupo con ID " + id + " no existe"));
    }
}
