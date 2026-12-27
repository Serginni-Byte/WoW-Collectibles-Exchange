import java.util.Scanner;

public class MenuAcceso {

    private static final double ORO_INICIAL_REGISTRO = 50000.0;

    public static Coleccionista mostrar(Scanner sc, GestorAutenticacion auth, GestorPersistencia persistencia) {
        while (true) {
            System.out.println("\n=== WOW COLLECTIBLES EXCHANGE ===");
            System.out.println("1. Ingresar");
            System.out.println("2. Registrarse");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");

            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1": {
                    System.out.print("Usuario: ");
                    String usuario = sc.nextLine().trim();
                    System.out.print("Contraseña: ");
                    String contrasena = sc.nextLine();

                    Coleccionista sesion = auth.login(usuario, contrasena);
                    if (sesion != null) {
                        System.out.println("Sesión iniciada. Bienvenido, " + sesion.getUsuario() + ".");
                        return sesion;
                    }
                    System.out.println("Usuario o contraseña incorrectos.");
                    break;
                }
                case "2": {
                    System.out.print("Nuevo usuario: ");
                    String usuario = sc.nextLine().trim();
                    System.out.print("Contraseña: ");
                    String contrasena = sc.nextLine();

                    boolean creado = auth.registrar(usuario, contrasena, ORO_INICIAL_REGISTRO);
                    if (creado) {
                        if (persistencia != null) {
                            persistencia.guardarUsuarios(auth.getUsuariosPorNombre().values());
                        }
                        System.out.println("Cuenta registrada con " + ORO_INICIAL_REGISTRO + " de oro inicial. Ahora puedes ingresar.");
                    } else {
                        System.out.println("No se pudo registrar (campos vacíos o usuario ya existente).");
                    }
                    break;
                }
                case "0":
                    return null;
                default:
                    System.out.println("Opción no válida.");
                    break;
            }
        }
    }
}