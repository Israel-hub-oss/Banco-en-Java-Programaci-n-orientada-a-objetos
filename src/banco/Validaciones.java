package banco;

import java.util.Scanner;

public class Validaciones {
    private Scanner sc;

    public Validaciones(Scanner sc) {
        this.sc = sc;
    }

    public int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("ERROR. Debe ingresar un numero entero.");
            }
        }
    }

    public int leerEnteroRango(String mensaje, int minimo, int maximo) {
        while (true) {
            int numero = leerEntero(mensaje);
            if (numero >= minimo && numero <= maximo) {
                return numero;
            }
            System.out.println("ERROR. Debe ingresar un numero entre " + minimo + " y " + maximo + ".");
        }
    }

    public double leerDoublePositivo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                double numero = Double.parseDouble(sc.nextLine().trim());
                if (Double.isFinite(numero) && numero > 0) {
                    return numero;
                }
            } catch (NumberFormatException e) {
                // se muestra el mensaje de error abajo
            }
            System.out.println("ERROR. Debe ingresar un numero valido mayor a 0.");
        }
    }

    public boolean verificarPalabra(String palabra) {
        if (palabra.isEmpty()) {
            return false;
        }

        for (int i = 0; i < palabra.length(); i++) {
            char c = palabra.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {
                return false;
            }
        }
        return true;
    }

    public boolean verificarNumero(String entrada) {
        if (entrada.isEmpty()) {
            return false;
        }

        for (int i = 0; i < entrada.length(); i++) {
            if (!Character.isDigit(entrada.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public String longitud(int limiteMin, int limiteMax, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = sc.nextLine().trim();

            if (entrada.length() >= limiteMin && entrada.length() <= limiteMax) {
                return entrada;
            }
            System.out.println("Error: la entrada debe tener entre " + limiteMin + " y " + limiteMax + " caracteres.");
        }
    }
}
