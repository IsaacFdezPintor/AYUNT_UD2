package org.example.ayunt_ud2.Test;


import org.example.ayunt_ud2.model.DAO.InstanciaDAO;
import org.example.ayunt_ud2.model.DAO.UsuarioDAO;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Contiene pruebas manuales de acceso a datos; su ejecución puede modificar la base de datos configurada.
 */
public class DaoInstanciaTest {

    /**
     * Ejecuta el punto de entrada de la aplicación o de la prueba manual del DAO.
     * @param args argumentos de la línea de comandos
     */
    public static void main(String[] args) {
        InstanciaDAO instanciaDAO = new InstanciaDAO();
        Usuario usuario = new Usuario("76","Isaac","o@o.com","1234");
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        Instancia instanciaNueva = new Instancia(LocalDate.now(), "Prueba", "Hola esta es la prueba" ,usuario);

        try {
            /*if (usuarioDAO.save(usuario)){
                System.out.println("Hola Me he registrado");
            }
            if (instanciaDAO.save(instanciaNueva)){
                System.out.println("YA SE HA CREADO LA INSTANCIA");
            }*/

            List<Instancia> instancia = instanciaDAO.getAll();

            for (Instancia instancias : instancia) {
                System.out.println(instancias);
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener los usuarios: " + e.getMessage());
        }
    }
}