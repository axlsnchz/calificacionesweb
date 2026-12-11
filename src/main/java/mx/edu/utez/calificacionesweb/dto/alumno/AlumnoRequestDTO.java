package mx.edu.utez.calificacionesweb.dto.alumno;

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
public class AlumnoRequestDTO {

    @NotBlank(message = "La matrícula es obligatoria")
    @Size(max = 20, message = "La matrícula no puede exceder 20 caracteres")
    private String matricula;

    @Size(max = 20, message = "El teléfono no puede exceder 20 caracteres")
    private String telefono;

    private String estado;

    @NotNull(message = "El grupo es obligatorio")
    private Long id_grupo;

    private Long id_usuario;

    private String nombre;
    private String apellidos;
    private String correo;
    private String contraseña;
}