package banco;

public class Prestamo {

    public static double calcularCuota(double monto, int meses, double tasaAnual) {
        double tasaMensual = tasaAnual / 12 / 100;
        return (monto * tasaMensual) / (1 - Math.pow(1 + tasaMensual, -meses));
    }

    public static void amortizacion(double monto, int meses, double tasaAnual) {
        double cuota = calcularCuota(monto, meses, tasaAnual);
        double tasaMensual = tasaAnual / 12 / 100;
        double interesPrimerMes = monto * tasaMensual;
        double amortPrimerMes = cuota - interesPrimerMes;
        double seguro = monto * 0.01;
        double pagoTotal = cuota + seguro;

        System.out.println("\n--- Resumen del Prestamo ---");
        System.out.printf("Monto solicitado: $%.2f%n", monto);
        System.out.println("Plazo: " + meses + " meses");
        System.out.printf("Tasa anual: %.2f%%%n", tasaAnual);
        System.out.printf("Cuota mensual: $%.2f%n", cuota);
        System.out.printf("Seguro mensual: $%.2f%n", seguro);
        System.out.printf("Pago total mensual: $%.2f%n", pagoTotal);
        System.out.printf("Amortizacion primer mes: $%.2f%n", amortPrimerMes);
        System.out.printf("Interes primer mes: $%.2f%n", interesPrimerMes);
    }

    public static void amortizacionTabla(double monto, int meses, double tasaAnual) {
        double cuota = calcularCuota(monto, meses, tasaAnual);
        double saldo = monto;
        double tasaMensual = tasaAnual / 12 / 100;
        double seguro = monto * 0.01;
        double pagoTotal = cuota + seguro;

        System.out.println("\n--- Tabla de Amortizacion ---");
        System.out.printf("%-5s | %10s | %13s | %8s | %12s | %12s%n",
                "Mes", "Interes", "Amortizacion", "Seguro", "Pago Total", "Saldo");
        System.out.println("--------------------------------------------------------------------------");

        for (int i = 1; i <= meses; i++) {
            double interes = saldo * tasaMensual;
            double amort = cuota - interes;
            saldo -= amort;

            if (saldo < 0) {
                saldo = 0;
            }

            System.out.printf("%-5d | %10.2f | %13.2f | %8.2f | %12.2f | %12.2f%n",
                    i, interes, amort, seguro, pagoTotal, saldo);
        }
    }
}
