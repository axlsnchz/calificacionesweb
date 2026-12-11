package mx.edu.utez.calificacionesweb.dto.profesor;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfesorResponseDTO {
    private Long id_profesor;
    private String num_empleado;
    private String especialidad;
    private Long id_usuario;
    private String nombreCompleto;
    private String correo;
    private boolean activo;
}