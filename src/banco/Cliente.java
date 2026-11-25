public class Cliente {
    String nombre;
    String direccion;
    String numero;
    String RFC;
    Cuenta cuenta;

    public Cliente(String nombre, String direccion, String numero, String RFC, Cuenta cuenta) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.numero = numero;
        this.RFC = RFC;
        this.cuenta = cuenta;
    }
}
