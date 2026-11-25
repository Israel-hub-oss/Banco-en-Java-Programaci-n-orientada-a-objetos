import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ArchivoCSV {
    public static void guardarCSV(ArrayList<Cliente> clientes) {
        for (Cliente c : clientes) {
            String nombreArchivo = c.cuenta.numero + ".csv";

            try (PrintWriter archivo = new PrintWriter(new FileWriter(nombreArchivo))) {
                archivo.println("Nombre,Direccion,Telefono,RFC,Cuenta,Saldo,Deuda");
                archivo.println(csv(c.nombre) + "," +
                        csv(c.direccion) + "," +
                        csv(c.numero) + "," +
                        csv(c.RFC) + "," +
                        c.cuenta.numero + "," +
                        c.cuenta.saldo + "," +
                        c.cuenta.deuda);
            } catch (IOException e) {
                System.out.println("No se pudo crear el archivo para el cliente: " + c.cuenta.numero);
            }
        }
    }

    public static void cargarCSV(ArrayList<Cliente> clientes) {
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(Paths.get("."), "*.csv")) {
            for (Path ruta : archivos) {
                try (BufferedReader archivo = Files.newBufferedReader(ruta)) {
                    archivo.readLine();
                    String linea = archivo.readLine();

                    if (linea != null) {
                        List<String> datos = separarCSV(linea);

                        if (datos.size() >= 7) {
                            String nombre = datos.get(0);
                            String direccion = datos.get(1);
                            String telefono = datos.get(2);
                            String rfc = datos.get(3);
                            int numero = Integer.parseInt(datos.get(4));
                            double saldo = Double.parseDouble(datos.get(5));
                            double deuda = Double.parseDouble(datos.get(6));

                            if (buscarCliente(clientes, numero) == null) {
                                Cuenta cuenta = new Cuenta(numero, saldo, deuda);
                                clientes.add(new Cliente(nombre, direccion, telefono, rfc, cuenta));
                            }
                        }
                    }
                } catch (Exception e) {
                    System.out.println("No se pudo leer correctamente el archivo: " + ruta.getFileName());
                }
            }
        } catch (IOException e) {
            System.out.println("No se pudieron revisar los archivos CSV.");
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

    private static Cliente buscarCliente(ArrayList<Cliente> clientes, int numero) {
        for (Cliente c : clientes) {
            if (c.cuenta.numero == numero) {
                return c;
            }
        }
        return null;
    }
}
