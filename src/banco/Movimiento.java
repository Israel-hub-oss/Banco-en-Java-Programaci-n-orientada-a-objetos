package banco;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Movimiento {

    static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    final int idRegistro;        // consecutivo dentro de la cuenta: 1, 2, 3...
    final int cuenta;            // numero de cuenta (ID de usuario) dueno del movimiento
    final LocalDateTime fechaHora;
    final String tipo;
    final double monto;
    final double saldoResultante;
    final String detalle;

    public Movimiento(int idRegistro, int cuenta, LocalDateTime fechaHora, String tipo,
                      double monto, double saldoResultante, String detalle) {
        this.idRegistro = idRegistro;
        this.cuenta = cuenta;
        this.fechaHora = fechaHora;
        this.tipo = tipo;
        this.monto = monto;
        this.saldoResultante = saldoResultante;
        this.detalle = detalle;
    }
}
