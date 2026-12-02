package org.example.ayunt_ud2.Test;

import org.example.ayunt_ud2.DAO.UsuarioDAO;
import org.example.ayunt_ud2.entity.Usuario;

import java.sql.SQLException;
import java.util.List;

public class DaoUsuarioTest {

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