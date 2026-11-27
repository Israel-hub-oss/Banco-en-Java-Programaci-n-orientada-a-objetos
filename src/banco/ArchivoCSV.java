package banco;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ArchivoCSV {

    private static final String ARCHIVO = "Clientes.csv";
    private static final String RESPALDO = "Clientes_respaldo.csv";
    private static final String ENCABEZADO =
            "Nombre,Direccion,Telefono,RFC,Cuenta,Saldo,Deuda,Usuario,Contrasena,Rol";

    public static void cargarCSV(ArrayList<Cliente> clientes) {

        Path ruta = Paths.get(ARCHIVO);

        if (!Files.exists(ruta)) {
            try (PrintWriter archivo = new PrintWriter(ARCHIVO)) {
                archivo.println(ENCABEZADO);
            } catch (IOException e) {
                System.out.println("No se pudo crear el CSV.");
            }
        }

        try (BufferedReader archivo = Files.newBufferedReader(ruta)) {

            String encabezado = archivo.readLine();

            if (encabezado == null || !encabezado.trim().equals(ENCABEZADO)) {
                // Formato viejo: se respalda para no perder datos al guardar de nuevo
                archivo.close();
                Files.copy(ruta, Paths.get(RESPALDO), StandardCopyOption.REPLACE_EXISTING);
                System.out.println("El CSV tiene un formato anterior. Se guardo una copia en "
                        + RESPALDO + " y se empezara con un archivo nuevo.");
            } else {
                String linea;
                int numLinea = 1;

                while ((linea = archivo.readLine()) != null) {
                    numLinea++;
                    if (linea.trim().isEmpty()) {
                        continue;
                    }

                    try {
                        List<String> datos = separarCSV(linea);

                        if (datos.size() < 10) {
                            System.out.println("Linea " + numLinea + " del CSV incompleta, se omite.");
                            continue;
                        }

                        String nombre = datos.get(0);
                        String direccion = datos.get(1);
                        String telefono = datos.get(2);
                        String rfc = datos.get(3);
                        int numero = Integer.parseInt(datos.get(4));
                        double saldo = Double.parseDouble(datos.get(5));
                        double deuda = Double.parseDouble(datos.get(6));
                        String usuario = datos.get(7);
                        String contrasena = datos.get(8);
                        String rol = datos.get(9);

                        Cuenta cuenta = new Cuenta(numero, saldo, deuda);

                        clientes.add(new Cliente(nombre, direccion, telefono, rfc,
                                usuario, contrasena, rol, cuenta));

                    } catch (NumberFormatException e) {
                        System.out.println("Linea " + numLinea + " del CSV con numeros invalidos, se omite.");
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error al leer el CSV: " + e.getMessage());
        }

        crearAdmin(clientes);
    }

    private static void crearAdmin(ArrayList<Cliente> clientes) {

        for (Cliente c : clientes) {
            if (c.rol.equalsIgnoreCase("ADMIN")) {
                return;
            }
        }

        Cuenta cuentaAdmin = new Cuenta(999999, 0, 0);

        Cliente admin = new Cliente(
                "Administrador",
                "Sistema",
                "0000000000",
                "ADMIN",
                "admin",
                "admin123",
                "ADMIN",
                cuentaAdmin
        );

        clientes.add(admin);

        guardarCSV(clientes);
    }

    public static void guardarCSV(ArrayList<Cliente> clientes) {

        try (PrintWriter archivo = new PrintWriter(ARCHIVO)) {

            archivo.println(ENCABEZADO);

            for (Cliente c : clientes) {

                archivo.println(
                        csv(c.nombre) + "," +
                        csv(c.direccion) + "," +
                        csv(c.numero) + "," +
                        csv(c.RFC) + "," +
                        c.cuenta.numero + "," +
                        c.cuenta.saldo + "," +
                        c.cuenta.deuda + "," +
                        csv(c.usuario) + "," +
                        csv(c.contrasena) + "," +
                        csv(c.rol)
                );
            }

        } catch (IOException e) {
            System.out.println("No se pudo guardar el CSV.");
        }
    }

    private static String csv(String texto) {
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    private static List<String> separarCSV(String linea) {

        ArrayList<String> datos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean comillas = false;

        for (int i = 0; i < linea.length(); i++) {

            char c = linea.charAt(i);

            if (c == '"') {
                if (comillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else {
                    comillas = !comillas;
                }
            } else if (c == ',' && !comillas) {
                datos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(c);
            }
        }

        datos.add(campo.toString());

        return datos;
    }
}
