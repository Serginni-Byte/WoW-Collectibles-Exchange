import java.util.HashMap;
import java.util.Map;

public class GestorAutenticacion {
    private final Map<String, Coleccionista> usuariosPorNombre = new HashMap<>();

    public boolean registrar(String usuario, String contrasena, double oroInicial) {
        if (usuario == null || usuario.isBlank() || contrasena == null || contrasena.isBlank()) {
            return false;
        }
        String clave = usuario.trim().toLowerCase();
        if (usuariosPorNombre.containsKey(clave)) {
            return false; // Usuario ya existe
        }

        Coleccionista nuevo = new Coleccionista();
        nuevo.setUsuario(usuario.trim());
        nuevo.setConstrasena(contrasena);
        if (oroInicial > 0) {
            nuevo.actualizarOro(oroInicial, true);
        }

        usuariosPorNombre.put(clave, nuevo);
        return true;
    }

    public Coleccionista login(String usuario, String contrasena) {
        if (usuario == null || contrasena == null) {
            return null;
        }
        Coleccionista cuenta = usuariosPorNombre.get(usuario.trim().toLowerCase());
        if (cuenta != null && contrasena.equals(cuenta.getConstrasena())) {
            return cuenta;
        }
        return null;
    }

    public boolean existeUsuario(String usuario) {
        if (usuario == null) {
            return false;
        }
        return usuariosPorNombre.containsKey(usuario.trim().toLowerCase());
    }


    //Getter para exponer a GestorPersistencia
    public Map<String, Coleccionista> getUsuariosPorNombre() {
        return usuariosPorNombre;
    }
}