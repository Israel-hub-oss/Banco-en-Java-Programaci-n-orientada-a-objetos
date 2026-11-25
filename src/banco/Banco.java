import java.util.ArrayList;
import java.util.Scanner;

public class Banco {
    private ArrayList<Cliente> clientes;
    private Scanner sc;
    private Validaciones validar;
    private int siguienteID;

    public Banco() {
        clientes = new ArrayList<>();
        sc = new Scanner(System.in);
        validar = new Validaciones(sc);
        ArchivoCSV.cargarCSV(clientes);
        siguienteID = maxID();
    }

    public void iniciar() {
        while (true) {
            System.out.println("\\n*** Menu de Opciones ***");
            System.out.println("1 <- Registro");
            System.out.println("2 <- Movimiento de Dinero");
            System.out.println("3 <- Listado");
            System.out.println("4 <- Salir");
            System.out.print("Seleccione una opcion: ");
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1":
                    Cliente nuevo = registro();
                    clientes.add(nuevo);
                    ArchivoCSV.guardarCSV(clientes);
                    break;
                case "2":
                    prestaAbono();
                    break;
                case "3":
                    if (clientes.isEmpty()) {
                        System.out.println("No hay clientes registrados.");
                    } else {
                        for (Cliente c : clientes) {
                            listado(c);
                        }
                    }
                    break;
                case "4":
                    System.out.println("Gracias, vuelva pronto :)");
                    return;
                default:
                    System.out.println("Ingrese una opcion valida.");
            }
        }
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
        String direccion = sc.nextLine();

        String telefono;
        while (true) {
            telefono = validar.longitud(10, 10, "Telefono (+52): ");
            if (validar.verificarNumero(telefono)) {
                break;
            }
            System.out.println("ERROR. El telefono debe contener solo numeros.");
        }

        String rfc = validar.longitud(13, 18, "RFC o CURP: ");
        Cuenta cuenta = new Cuenta(siguienteID, 0.0, 0.0);

        System.out.println("\\nSu numero de cuenta es: " + siguienteID);
        siguienteID++;
        return new Cliente(nombre, direccion, telefono, rfc, cuenta);
    }

    private void depositar(Cliente c, double monto) {
        if (monto > 0) {
            c.cuenta.saldo += monto;
            System.out.printf("Deposito exitoso. Nuevo saldo: $%.2f%n", c.cuenta.saldo);
        } else {
            System.out.println("Monto invalido.");
        }
    }

    private void listado(Cliente c) {
        System.out.println("\\n--- Datos del Cliente ---");
        System.out.println("Nombre: " + c.nombre);
        System.out.println("Direccion: " + c.direccion);
        System.out.println("Telefono: " + c.numero);
        System.out.println("RFC o CURP: " + c.RFC);
        System.out.println("Cuenta #: " + c.cuenta.numero);
        System.out.printf("Saldo: $%.2f%n", c.cuenta.saldo);
        System.out.printf("Deuda pendiente: $%.2f%n", c.cuenta.deuda);
    }

    private void prestaAbono() {
        while (true) {
            System.out.println("\\n--- Menu Movimiento de Dinero ---");
            System.out.println("1 <- Pedir prestamo");
            System.out.println("2 <- Abonar a prestamo");
            System.out.println("3 <- Depositar a otro usuario (Transferencia)");
            System.out.println("4 <- Depositar a ti mismo (Autodeposito)");
            System.out.println("5 <- Volver al menu principal");
            System.out.print("Seleccione una opcion: ");
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1":
                    prestamo();
                    break;
                case "2":
                    abonar();
                    break;
                case "3":
                    transferir();
                    break;
                case "4":
                    Cliente cliente = seleccionarCliente();
                    if (cliente != null) {
                        double monto = validar.leerDoublePositivo("Ingrese monto a depositarse: ");
                        depositar(cliente, monto);
                        ArchivoCSV.guardarCSV(clientes);
                    }
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Opcion invalida.");
            }
        }
    }

    private void prestamo() {
        Cliente cliente = seleccionarCliente();
        if (cliente == null) return;

        int plazo = validar.leerEnteroRango("Ingrese plazo en anios (1-6): ", 1, 6);
        double monto = validar.leerDoublePositivo("Ingrese monto del prestamo: ");
        int meses = plazo * 12;

        Prestamo.amortizacion(monto, meses, 12.9);

        System.out.print("\\nDesea continuar con el prestamo? (s/n): ");
        String confirmar = sc.nextLine().trim();

        if (confirmar.equalsIgnoreCase("s")) {
            double cuota = Prestamo.calcularCuota(monto, meses, 12.9);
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
                Prestamo.amortizacionTabla(monto, meses, 12.9);
            }
            ArchivoCSV.guardarCSV(clientes);
        } else {
            System.out.println("Prestamo cancelado.");
        }
    }

    private void abonar() {
        Cliente cliente = seleccionarCliente();
        if (cliente == null) return;

        double monto = validar.leerDoublePositivo("Ingrese monto a abonar: ");

        if (monto <= cliente.cuenta.saldo) {
            double tasaMensual = 12.9 / 12 / 100;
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
            } else {
                System.out.println("El monto ingresado no cubre ni los intereses. Pago rechazado.");
            }
        } else {
            System.out.println("Monto invalido o saldo insuficiente.");
        }
    }

    private void transferir() {
        System.out.println("Cuenta de origen:");
        Cliente origen = seleccionarCliente();
        if (origen == null) return;

        System.out.println("Cuenta de destino:");
        Cliente receptor = seleccionarCliente();
        if (receptor == null) return;

        double monto = validar.leerDoublePositivo("Ingrese monto a transferir: ");

        if (origen == receptor) {
            System.out.println("No puede transferir a la misma cuenta.");
        } else if (monto <= origen.cuenta.saldo) {
            origen.cuenta.saldo -= monto;
            receptor.cuenta.saldo += monto;
            System.out.println("Transferencia exitosa.");
            ArchivoCSV.guardarCSV(clientes);
        } else {
            System.out.println("Monto invalido o saldo insuficiente.");
        }
    }

    private Cliente seleccionarCliente() {
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes registrados.");
            return null;
        }

        int numero = validar.leerEntero("Ingrese numero de cuenta: ");
        Cliente cliente = buscarCliente(numero);

        if (cliente == null) {
            System.out.println("Cuenta no encontrada.");
        }
        return cliente;
    }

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
            if (c.cuenta.numero > max) {
                max = c.cuenta.numero;
            }
        }
        return max + 1;
    }
}
