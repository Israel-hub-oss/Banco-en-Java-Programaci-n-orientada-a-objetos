package banco;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Historial de movimientos, un archivo CSV por cuenta:
 *   Historial/Historial_<numeroCuenta>.csv
 *
 * Verificaciones al leer cada fila:
 *  - ID de usuario: la columna Cuenta debe ser la cuenta a la que pertenece el archivo.
 *  - ID de registro: debe ser consecutivo (1, 2, 3...) dentro de ese archivo.
 * Las filas que no cumplan se avisan y se omiten.
 *
 * Verificacion de acceso: un cliente solo puede consultar su propia cuenta;
 * el administrador puede consultar cualquiera.
 */
public class Historial {

    public static final String DEPOSITO = "DEPOSITO";
    public static final String PRESTAMO = "PRESTAMO";
    public static final String ABONO = "ABONO";
    public static final String TRANSFERENCIA_ENVIADA = "TRANSF_ENVIADA";
    public static final String TRANSFERENCIA_RECIBIDA = "TRANSF_RECIBIDA";

    private static final String CARPETA = "Historial";
    private static final String ENCABEZADO =
            "IDRegistro,Cuenta,FechaHora,Tipo,Monto,SaldoResultante,Detalle";

    // ------------------------------------------------------------------
    // Escritura
    // ------------------------------------------------------------------

    /**
     * Agrega un movimiento al final del archivo de la cuenta.
     * Devuelve true si se pudo guardar.
     */
    public static boolean registrar(int cuenta, String tipo, double monto,
                                    double saldoResultante, String detalle) {
        try {
            Path ruta = rutaDe(cuenta);
            Files.createDirectories(ruta.getParent());

            int siguienteId = 1;

            if (!Files.exists(ruta)) {
                try (PrintWriter archivo = new PrintWriter(Files.newBufferedWriter(ruta))) {
                    archivo.println(ENCABEZADO);
                }
            } else {
                List<Movimiento> existentes = leer(cuenta, false);
                if (!existentes.isEmpty()) {
                    siguienteId = existentes.get(existentes.size() - 1).idRegistro + 1;
                }
            }

            String fecha = LocalDateTime.now().format(Movimiento.FORMATO);

            try (PrintWriter archivo = new PrintWriter(
                    Files.newBufferedWriter(ruta, StandardOpenOption.APPEND))) {
                archivo.println(
                        siguienteId + "," +
                        cuenta + "," +
                        fecha + "," +
                        tipo + "," +
                        String.format(Locale.US, "%.2f", monto) + "," +
                        String.format(Locale.US, "%.2f", saldoResultante) + "," +
                        csv(detalle)
                );
            }
            return true;

        } catch (IOException e) {
            System.out.println("No se pudo guardar el movimiento en el historial: " + e.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Lectura con control de acceso
    // ------------------------------------------------------------------

    /**
     * Historial de una cuenta. Un cliente solo puede pedir la suya;
     * el administrador puede pedir cualquiera.
     */
    public static List<Movimiento> obtener(Cliente solicitante, int numeroCuenta) {
        boolean esAdmin = solicitante.rol.equalsIgnoreCase("ADMIN");
        boolean esDueno = solicitante.cuenta.numero == numeroCuenta;

        if (!esAdmin && !esDueno) {
            System.out.println("Acceso denegado: no puede consultar el historial de otra cuenta.");
            return new ArrayList<>();
        }
        return leer(numeroCuenta, true);
    }

    /**
     * Historial de todos los clientes, en orden cronologico. Solo para el administrador.
     */
    public static List<Movimiento> obtenerTodos(Cliente solicitante, ArrayList<Cliente> clientes) {
        List<Movimiento> todos = new ArrayList<>();

        if (!solicitante.rol.equalsIgnoreCase("ADMIN")) {
            System.out.println("Acceso denegado: solo el administrador puede ver el historial general.");
            return todos;
        }

        for (Cliente c : clientes) {
            if (!c.rol.equalsIgnoreCase("ADMIN")) {
                todos.addAll(leer(c.cuenta.numero, true));
            }
        }

        todos.sort(Comparator
                .comparing((Movimiento m) -> m.fechaHora)
                .thenComparingInt(m -> m.cuenta)
                .thenComparingInt(m -> m.idRegistro));

        return todos;
    }

    // ------------------------------------------------------------------
    // Presentacion
    // ------------------------------------------------------------------

    public static void imprimir(List<Movimiento> movimientos) {
        if (movimientos.isEmpty()) {
            System.out.println("No hay movimientos registrados.");
            return;
        }

        System.out.println("\n--- Historial de Movimientos ---");
        System.out.printf("%-4s | %-7s | %-19s | %-15s | %12s | %12s | %s%n",
                "ID", "Cuenta", "Fecha y hora", "Tipo", "Monto", "Saldo", "Detalle");
        System.out.println("---------------------------------------------------------------------------------------------");

        for (Movimiento m : movimientos) {
            System.out.printf("%-4d | %-7d | %-19s | %-15s | %12.2f | %12.2f | %s%n",
                    m.idRegistro, m.cuenta, m.fechaHora.format(Movimiento.FORMATO),
                    m.tipo, m.monto, m.saldoResultante, m.detalle);
        }
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    private static Path rutaDe(int cuenta) {
        return Paths.get(CARPETA, "Historial_" + cuenta + ".csv");
    }

    private static List<Movimiento> leer(int cuenta, boolean avisar) {
        List<Movimiento> lista = new ArrayList<>();
        Path ruta = rutaDe(cuenta);

        if (!Files.exists(ruta)) {
            return lista; // cuenta sin movimientos todavia
        }

        try (BufferedReader archivo = Files.newBufferedReader(ruta)) {

            archivo.readLine(); // encabezado

            String linea;
            int numLinea = 1;
            int esperado = 1;

            while ((linea = archivo.readLine()) != null) {
                numLinea++;

                if (linea.trim().isEmpty()) {
                    continue;
                }

                try {
                    List<String> datos = separar(linea);

                    if (datos.size() < 7) {
                        aviso(avisar, cuenta, numLinea, "fila incompleta");
                        continue;
                    }

                    int idRegistro = Integer.parseInt(datos.get(0));
                    int cuentaFila = Integer.parseInt(datos.get(1));

                    // Verificacion del ID de usuario
                    if (cuentaFila != cuenta) {
                        aviso(avisar, cuenta, numLinea,
                                "pertenece a la cuenta " + cuentaFila + ", no a la " + cuenta);
                        continue;
                    }

                    // Verificacion del ID de registro
                    if (idRegistro != esperado) {
                        aviso(avisar, cuenta, numLinea,
                                "ID de registro " + idRegistro + " (se esperaba " + esperado + ")");
                        continue;
                    }

                    LocalDateTime fecha = LocalDateTime.parse(datos.get(2), Movimiento.FORMATO);
                    String tipo = datos.get(3);
                    double monto = Double.parseDouble(datos.get(4));
                    double saldo = Double.parseDouble(datos.get(5));
                    String detalle = datos.get(6);

                    lista.add(new Movimiento(idRegistro, cuentaFila, fecha, tipo, monto, saldo, detalle));
                    esperado++;

                } catch (NumberFormatException | DateTimeParseException e) {
                    aviso(avisar, cuenta, numLinea, "datos invalidos");
                }
            }

        } catch (IOException e) {
            System.out.println("Error al leer el historial de la cuenta " + cuenta + ": " + e.getMessage());
        }

        return lista;
    }

    private static void aviso(boolean avisar, int cuenta, int numLinea, String motivo) {
        if (avisar) {
            System.out.println("Historial cuenta " + cuenta + ", linea " + numLinea
                    + ": " + motivo + ". Se omite.");
        }
    }

    private static String csv(String texto) {
        if (texto == null) {
            texto = "";
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    private static List<String> separar(String linea) {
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
