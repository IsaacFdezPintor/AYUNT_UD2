package org.example.ayunt_ud2.Test;

import org.example.ayunt_ud2.model.DAO.DepartamentoDAO;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.model.entity.Usuario;

import java.sql.SQLException;
import java.util.List;

public class DaoDepartamentoTest {

    public static void main(String[] args) {
        DepartamentoDAO departamentoDAO = new DepartamentoDAO();
        Departamento departamento = new Departamento(1,"Urbanismo","A12345678.");

        try {
           if (departamentoDAO.save(departamento)){
            System.out.println("Hola Me he registrado");
           }

            /*List<Departamento> departamentos = departamentoDAO.getAll();

            for (Departamento Departamentos : departamentos ) {
                System.out.println(Departamentos);
            }*/
        } catch (SQLException e) {
            System.out.println("Error al obtener los usuarios: " + e.getMessage());
        }
    }
}