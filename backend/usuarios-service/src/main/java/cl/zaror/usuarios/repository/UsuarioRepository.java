package cl.zaror.usuarios.repository;

import cl.zaror.usuarios.model.RolUsuario;
import cl.zaror.usuarios.model.Usuario;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UsuarioRepository extends MongoRepository<Usuario, ObjectId> {
    Optional<Usuario> findByCorreo(String correo);
    long countByRolAndActivoTrue(RolUsuario rol);
}
