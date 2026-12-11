package mx.edu.utez.calificacionesweb.dto.materia;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MateriaRequestDTO {

    @NotBlank(message = "El nombre de la materia es obligatorio")
    @Size(max = 120, message = "El nombre no puede exceder 120 caracteres")
    private String nombre;

    @NotNull(message = "El cuatrimestre es obligatorio")
    @Min(value = 1, message = "El cuatrimestre debe ser mayor o igual a 1")
    private Integer cuatrimestre;

    @NotNull(message = "Los créditos son obligatorios")
    @Min(value = 1, message = "Los créditos deben ser mayores a 0")
    private Integer creditos;

    @NotNull(message = "La carrera es obligatoria")
    private Long id_carrera;

    @NotNull(message = "El profesor es obligatorio")
    private Long id_profesor;
}