package org.example.ayunt_ud2.Test;

import org.example.ayunt_ud2.model.DAO.UsuarioDAO;
import org.example.ayunt_ud2.model.entity.Usuario;

import java.sql.SQLException;

/**
 * Contiene pruebas manuales de acceso a datos; su ejecución puede modificar la base de datos configurada.
 */
public class DaoUsuarioTest {

    /**
     * Ejecuta el punto de entrada de la aplicación o de la prueba manual del DAO.
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        Usuario nuevoUsuario = new Usuario("3102","Isaac","Isaac@","1");

        try {
            //List<Usuario> usuarios = usuarioDAO.getAll();
            if (usuarioDAO.save(nuevoUsuario)){
                System.out.println("Hola Me he registrado");
            }

           /* for (Usuario usuario : usuarios) {
                System.out.println(usuario);
            }*/
        } catch (SQLException e) {
            System.out.println("Error al obtener los usuarios: " + e.getMessage());
        }
    }
}