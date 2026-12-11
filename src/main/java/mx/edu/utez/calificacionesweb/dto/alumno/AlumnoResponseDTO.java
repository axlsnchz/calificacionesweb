package mx.edu.utez.calificacionesweb.dto.alumno;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlumnoResponseDTO {
    private Long id_alumno;
    private String matricula;
    private String telefono;
    private String estado;
    private Long id_usuario;
    private String nombreCompleto;
    private String correo;
    private Long id_grupo;
    private String grupo;
    private Integer cuatrimestreActual;
    private String carrera;
}