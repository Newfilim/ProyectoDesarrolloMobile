package cl.zaror.usuarios.service;

import cl.zaror.usuarios.dto.UsuarioResponse;
import cl.zaror.usuarios.exception.ErrorApi;
import cl.zaror.usuarios.model.RolUsuario;
import cl.zaror.usuarios.model.Usuario;
import cl.zaror.usuarios.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuariosService {
    private static final Pattern CORREO = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private final UsuarioRepository repositorio;
    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
    private final String hashAlternativo = bcrypt.encode(UUID.randomUUID().toString());
    private final ReentrantLock escritura = new ReentrantLock();

    static ObjectId id(String valor) {
        if (!ObjectId.isValid(valor)) throw ErrorApi.datos();
        return new ObjectId(valor);
    }

    static String nombre(String valor) {
        if (valor == null || valor.trim().isBlank() || valor.trim().length() > 100) throw ErrorApi.datos();
        return valor.trim();
    }

    static String correo(String valor) {
        if (valor == null) throw ErrorApi.datos();
        String limpio = valor.trim().toLowerCase(Locale.ROOT);
        if (limpio.length() > 254 || !CORREO.matcher(limpio).matches()) throw ErrorApi.datos();
        return limpio;
    }

    static void validarContrasena(String valor) {
        if (valor == null || valor.isBlank() || valor.codePointCount(0, valor.length()) < 8
                || valor.getBytes(StandardCharsets.UTF_8).length > 72) throw ErrorApi.datos();
    }

    Usuario buscar(String valor) { return repositorio.findById(id(valor)).orElseThrow(ErrorApi::ausente); }
    public UsuarioResponse identidad(String valor) { return buscar(valor).identidad(); }

    public List<UsuarioResponse> todos() {
        return repositorio.findAll(Sort.by("nombre", "id")).stream().map(Usuario::identidad).toList();
    }

    public List<UsuarioResponse> porIds(List<String> ids) {
        return repositorio.findAllById(ids.stream().map(UsuariosService::id).toList())
                .stream().map(Usuario::identidad).toList();
    }

    public UsuarioResponse validar(String valorCorreo, String contrasena) {
        String correo = correo(valorCorreo);
        validarContrasena(contrasena);
        Usuario usuario = repositorio.findByCorreo(correo).orElse(null);
        boolean coincide = bcrypt.matches(contrasena, usuario == null ? hashAlternativo : usuario.getContrasenaHash());
        if (usuario == null || !usuario.isActivo() || !coincide) throw ErrorApi.sesion();
        return usuario.identidad();
    }

    public Usuario nuevo(String nombre, String correo, String contrasena, RolUsuario rol) {
        if (rol == null) throw ErrorApi.datos();
        validarContrasena(contrasena);
        return new Usuario(new ObjectId(), nombre(nombre), correo(correo), bcrypt.encode(contrasena), rol, true);
    }

    public UsuarioResponse crear(String nombre, String correo, String contrasena, RolUsuario rol) {
        Usuario usuario = nuevo(nombre, correo, contrasena, rol);
        escritura.lock();
        try {
            return repositorio.insert(usuario).identidad();
        } catch (DuplicateKeyException ex) {
            throw duplicado();
        } finally {
            escritura.unlock();
        }
    }

    public UsuarioResponse editar(String id, String nombre, String correo) {
        escritura.lock();
        try {
            Usuario usuario = buscar(id);
            usuario.setNombre(nombre(nombre));
            usuario.setCorreo(correo(correo));
            return repositorio.save(usuario).identidad();
        } catch (DuplicateKeyException ex) {
            throw duplicado();
        } finally {
            escritura.unlock();
        }
    }

    public UsuarioResponse estado(String id, boolean activo) {
        escritura.lock();
        try {
            Usuario usuario = buscar(id);
            if (usuario.isActivo() == activo) return usuario.identidad();
            if (!activo && usuario.getRol() == RolUsuario.ADMINISTRADOR
                    && repositorio.countByRolAndActivoTrue(RolUsuario.ADMINISTRADOR) <= 1) {
                throw ErrorApi.conflicto("ULTIMO_ADMINISTRADOR", "Debe permanecer un administrador activo.");
            }
            usuario.setActivo(activo);
            return repositorio.save(usuario).identidad();
        } finally {
            escritura.unlock();
        }
    }

    private ErrorApi duplicado() {
        return ErrorApi.conflicto("CORREO_DUPLICADO", "Ya existe una cuenta con ese correo.");
    }
}
