package mx.edu.utez.calificacionesweb.dto.materia;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MateriaResponseDTO {
    private Long id_materia;
    private String nombre;
    private int cuatrimestre;
    private int creditos;
    private Long id_carrera;
    private String carrera;
    private Long id_profesor;
    private String profesor;
}