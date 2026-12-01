package banco;

import java.util.ArrayList;
import java.util.Scanner;

public class Banco {

    private static final double TASA_ANUAL = 12.9;
    private static final int MAX_INTENTOS = 3;

    private ArrayList<Cliente> clientes;
    private Scanner sc;
    private Validaciones validar;
    private Iniciar_sesion login;
    private int siguienteID;

    public Banco() {
        clientes = new ArrayList<>();
        sc = new Scanner(System.in);
        validar = new Validaciones(sc);
        login = new Iniciar_sesion();
        ArchivoCSV.cargarCSV(clientes);
        siguienteID = maxID();
    }

    // ------------------------------------------------------------------
    // Menu principal
    // ------------------------------------------------------------------

    public void iniciar() {
        while (true) {
            System.out.println("\n*** Menu Principal ***");
            System.out.println("1 <- Iniciar sesion");
            System.out.println("2 <- Registro");
            System.out.println("3 <- Salir");
            System.out.print("Seleccione una opcion: ");
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1":
                    Cliente sesion = iniciarSesion();
                    if (sesion != null) {
                        if (sesion.rol.equalsIgnoreCase("ADMIN")) {
                            menuAdmin(sesion);
                        } else {
                            menuCliente(sesion);
                        }
                    }
                    break;
                case "2":
                    Cliente nuevo = registro();
                    clientes.add(nuevo);
                    ArchivoCSV.guardarCSV(clientes);
                    System.out.println("Registro exitoso. Ya puede iniciar sesion.");
                    break;
                case "3":
                    System.out.println("Gracias, vuelva pronto :)");
                    return;
                default:
                    System.out.println("Ingrese una opcion valida.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Login y registro
    // ------------------------------------------------------------------

    private Cliente iniciarSesion() {
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            System.out.print("Usuario: ");
            String usuario = sc.nextLine().trim();
            System.out.print("Contrasena: ");
            String contrasena = sc.nextLine();

            Cliente c = login.verificarLogin(clientes, usuario, contrasena);
            if (c != null) {
                System.out.println("\nBienvenido, " + c.nombre + ".");
                return c;
            }

            System.out.println("Usuario o contrasena incorrectos. Intento "
                    + intento + " de " + MAX_INTENTOS + ".");
        }
        System.out.println("Demasiados intentos fallidos. Volviendo al menu principal.");
        return null;
    }

    private Cliente registro() {
        String nombre;

        while (true) {
            System.out.print("Nombre del cliente: ");
            nombre = sc.nextLine().trim();

            if (validar.verificarPalabra(nombre)) {
                break;
            }
            System.out.println("Se deben ingresar unicamente letras.");
        }

        System.out.print("Direccion: ");
        String direccion = sc.nextLine().trim();

        String telefono;
        while (true) {
            telefono = validar.longitud(10, 10, "Telefono (+52): ");
            if (validar.verificarNumero(telefono)) {
                break;
            }
            System.out.println("ERROR. El telefono debe contener solo numeros.");
        }

        String rfc = validar.longitud(13, 18, "RFC o CURP: ");

        String usuario;
        while (true) {
            usuario = validar.longitud(4, 20, "Usuario (4-20 caracteres): ");
            if (usuarioExiste(usuario)) {
                System.out.println("Ese usuario ya existe, elija otro.");
            } else {
                break;
            }
        }

        String contrasena = validar.longitud(4, 30, "Contrasena (4-30 caracteres): ");

        Cuenta cuenta = new Cuenta(siguienteID, 0.0, 0.0);

        System.out.println("\nSu numero de cuenta es: " + siguienteID);
        siguienteID++;

        return new Cliente(nombre, direccion, telefono, rfc,
                usuario, contrasena, "CLIENTE", cuenta);
    }

    // ------------------------------------------------------------------
    // Menu del administrador
    // ------------------------------------------------------------------

    private void menuAdmin(Cliente admin) {
        while (true) {
            System.out.println("\n--- Menu Administrador ---");
            System.out.println("1 <- Ver todos los clientes");
            System.out.println("2 <- Buscar cliente por numero de cuenta");
            System.out.println("3 <- Cerrar sesion");
            System.out.print("Seleccione una opcion: ");
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1":
                    listarClientes();
                    break;
                case "2":
                    int numero = validar.leerEntero("Ingrese numero de cuenta: ");
                    Cliente c = buscarCliente(numero);
                    if (c == null || c.rol.equalsIgnoreCase("ADMIN")) {
                        System.out.println("Cuenta no encontrada.");
                    } else {
                        listado(c);
                    }
                    break;
                case "3":
                    System.out.println("Sesion cerrada.");
                    return;
                default:
                    System.out.println("Opcion invalida.");
            }
        }
    }

    private void listarClientes() {
        int total = 0;
        for (Cliente c : clientes) {
            if (!c.rol.equalsIgnoreCase("ADMIN")) {
                listado(c);
                total++;
            }
        }
        if (total == 0) {
            System.out.println("No hay clientes registrados.");
        } else {
            System.out.println("\nTotal de clientes: " + total);
        }
    }

    // ------------------------------------------------------------------
    // Menu del cliente
    // ------------------------------------------------------------------

    private void menuCliente(Cliente cliente) {
        while (true) {
            System.out.println("\n--- Menu Cliente ---");
            System.out.println("1 <- Ver mis datos");
            System.out.println("2 <- Pedir prestamo");
            System.out.println("3 <- Abonar a prestamo");
            System.out.println("4 <- Depositar a otro usuario (Transferencia)");
            System.out.println("5 <- Depositar a mi cuenta (Autodeposito)");
            System.out.println("6 <- Cerrar sesion");
            System.out.print("Seleccione una opcion: ");
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1":
                    listado(cliente);
                    break;
                case "2":
                    prestamo(cliente);
                    break;
                case "3":
                    abonar(cliente);
                    break;
                case "4":
                    transferir(cliente);
                    break;
                case "5":
                    double monto = validar.leerDoublePositivo("Ingrese monto a depositarse: ");
                    depositar(cliente, monto);
                    ArchivoCSV.guardarCSV(clientes);
                    break;
                case "6":
                    System.out.println("Sesion cerrada.");
                    return;
                default:
                    System.out.println("Opcion invalida.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Operaciones
    // ------------------------------------------------------------------

    private void depositar(Cliente c, double monto) {
        if (monto > 0) {
            c.cuenta.saldo += monto;
            System.out.printf("Deposito exitoso. Nuevo saldo: $%.2f%n", c.cuenta.saldo);
        } else {
            System.out.println("Monto invalido.");
        }
        Historial.registrar(c.cuenta.numero, Historial.DEPOSITO, monto, c.cuenta.saldo, "Autodeposito");
    }

    private void listado(Cliente c) {
        System.out.println("\n--- Datos del Cliente ---");
        System.out.println("Nombre: " + c.nombre);
        System.out.println("Direccion: " + c.direccion);
        System.out.println("Telefono: " + c.numero);
        System.out.println("RFC o CURP: " + c.RFC);
        System.out.println("Usuario: " + c.usuario);
        System.out.println("Cuenta #: " + c.cuenta.numero);
        System.out.printf("Saldo: $%.2f%n", c.cuenta.saldo);
        System.out.printf("Deuda pendiente: $%.2f%n", c.cuenta.deuda);
    }

    private void prestamo(Cliente cliente) {
        int plazo = validar.leerEnteroRango("Ingrese plazo en anios (1-6): ", 1, 6);
        double monto = validar.leerDoublePositivo("Ingrese monto del prestamo: ");
        int meses = plazo * 12;

        Prestamo.amortizacion(monto, meses, TASA_ANUAL);

        System.out.print("\nDesea continuar con el prestamo? (s/n): ");
        String confirmar = sc.nextLine().trim();

        if (confirmar.equalsIgnoreCase("s")) {
            double cuota = Prestamo.calcularCuota(monto, meses, TASA_ANUAL);
            double seguro = monto * 0.01;
            double pagoTotalMensual = cuota + seguro;
            double deudaTotal = pagoTotalMensual * meses;

            cliente.cuenta.saldo += monto;
            cliente.cuenta.deuda += deudaTotal;

            System.out.println("Prestamo otorgado.");
            System.out.printf("Nuevo saldo: $%.2f%n", cliente.cuenta.saldo);
            System.out.printf("Deuda pendiente: $%.2f%n", cliente.cuenta.deuda);

            System.out.print("Desea ver la tabla completa de amortizacion? (s/n): ");
            String verTabla = sc.nextLine().trim();
            if (verTabla.equalsIgnoreCase("s")) {
                Prestamo.amortizacionTabla(monto, meses, TASA_ANUAL);
            }
            ArchivoCSV.guardarCSV(clientes);
        } else {
            System.out.println("Prestamo cancelado.");
        }
        Historial.registrar(cliente.cuenta.numero, Historial.PRESTAMO, monto, cliente.cuenta.saldo, "Plazo: " + meses + " meses");
    }

    private void abonar(Cliente cliente) {
        if (cliente.cuenta.deuda <= 0) {
            System.out.println("No tiene deuda pendiente.");
            return;
        }

        double monto = validar.leerDoublePositivo("Ingrese monto a abonar: ");

        if (monto <= cliente.cuenta.saldo) {
            double tasaMensual = TASA_ANUAL / 12 / 100;
            double interes = cliente.cuenta.deuda * tasaMensual;
            double amortizacion = monto - interes;

            if (amortizacion > 0) {
                cliente.cuenta.saldo -= monto;
                cliente.cuenta.deuda -= amortizacion;
                if (cliente.cuenta.deuda < 0) {
                    cliente.cuenta.deuda = 0;
                }

                System.out.println("Pago realizado.");
                System.out.printf("Interes cubierto: $%.2f%n", interes);
                System.out.printf("Amortizacion aplicada: $%.2f%n", amortizacion);
                System.out.printf("Nuevo saldo disponible: $%.2f%n", cliente.cuenta.saldo);
                System.out.printf("Capital restante: $%.2f%n", cliente.cuenta.deuda);
                ArchivoCSV.guardarCSV(clientes);
                Historial.registrar(cliente.cuenta.numero, Historial.ABONO, monto, cliente.cuenta.saldo, "Interes cubierto: " + String.format("%.2f", interes));
            } else {
                System.out.println("El monto ingresado no cubre ni los intereses. Pago rechazado.");
            }
        } else {
            System.out.println("Saldo insuficiente.");
        }
        
    }

    private void transferir(Cliente origen) {
        int numero = validar.leerEntero("Ingrese numero de cuenta de destino: ");
        Cliente receptor = buscarCliente(numero);

        if (receptor == null || receptor.rol.equalsIgnoreCase("ADMIN")) {
            System.out.println("Cuenta no encontrada.");
            return;
        }

        if (origen == receptor) {
            System.out.println("No puede transferir a la misma cuenta.");
            return;
        }

        double monto = validar.leerDoublePositivo("Ingrese monto a transferir: ");

        if (monto <= origen.cuenta.saldo) {
            origen.cuenta.saldo -= monto;
            receptor.cuenta.saldo += monto;
            System.out.println("Transferencia exitosa.");
            System.out.printf("Nuevo saldo: $%.2f%n", origen.cuenta.saldo);
            ArchivoCSV.guardarCSV(clientes);
        } else {
            System.out.println("Saldo insuficiente.");
        }
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private Cliente buscarCliente(int numero) {
        for (Cliente c : clientes) {
            if (c.cuenta.numero == numero) {
                return c;
            }
        }
        return null;
    }

    private int maxID() {
        int max = 1000;

        for (Cliente c : clientes) {
            if (c.rol.equalsIgnoreCase("CLIENTE") && c.cuenta.numero > max) {
                max = c.cuenta.numero;
            }
        }

        return max + 1;
    }

    private boolean usuarioExiste(String usuario) {
        for (Cliente c : clientes) {
            if (c.usuario.equalsIgnoreCase(usuario)) {
                return true;
            }
        }
        return false;
    }
}
