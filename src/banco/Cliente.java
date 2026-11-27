package banco;
public class Cliente {
    String nombre;
    String direccion;
    String numero;
    String RFC;
    String usuario;
    String contrasena;
    String rol;
    Cuenta cuenta;

    
    public Cliente(String nombre, String direccion, String numero, String RFC,
                   String usuario, String contrasena, String rol, Cuenta cuenta) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.numero = numero;
        this.RFC = RFC;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.rol = rol;
        this.cuenta = cuenta;
    }
}