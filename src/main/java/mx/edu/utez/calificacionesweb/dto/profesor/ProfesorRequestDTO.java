package mx.edu.utez.calificacionesweb.dto.profesor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfesorRequestDTO {

    @NotBlank(message = "El número de empleado es obligatorio")
    @Size(max = 20, message = "El número de empleado no puede exceder 20 caracteres")
    private String num_empleado;

    @Size(max = 100, message = "La especialidad no puede exceder 100 caracteres")
    private String especialidad;

    private Long id_usuario;

    private String nombre;
    private String apellidos;
    private String correo;
    private String contraseña;
}