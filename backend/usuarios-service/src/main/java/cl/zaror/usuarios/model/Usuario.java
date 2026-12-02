package cl.zaror.usuarios.model;

import cl.zaror.usuarios.dto.UsuarioResponse;
import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("usuarios")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {
    @Id private ObjectId id;
    private String nombre;
    private String correo;
    private String contrasenaHash;
    private RolUsuario rol;
    private boolean activo;

    public UsuarioResponse identidad() { return new UsuarioResponse(id.toHexString(), nombre, correo, rol, activo); }
}
