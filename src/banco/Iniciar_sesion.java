package banco;

import java.util.ArrayList;
public class Iniciar_sesion {
    
     public Cliente verificarLogin(ArrayList<Cliente> clientes,
                              String usuario, String contrasena) {

    for (Cliente c : clientes) {

        if (c.usuario.equals(usuario) &&
            c.contrasena.equals(contrasena)) {

            return c;
        }
    }

    return null;
}
    
    
   
}

