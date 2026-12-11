package mx.edu.utez.calificacionesweb.dto.alumno;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PromedioAlumnoDTO {
    private Long alumnoId;
    private double promedio;
    private int totalCalificaciones;
}