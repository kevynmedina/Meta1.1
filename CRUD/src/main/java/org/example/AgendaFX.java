package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.*;

public class AgendaFX extends Application {

    private ListView<String> listaPersonas = new ListView<>();
    private Map<String, Integer> personaIdMap = new HashMap<>();

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        TextField nombreField = new TextField();
        nombreField.setPromptText("Nombre");

        TextField direccionField = new TextField();
        direccionField.setPromptText("Dirección");

        TextField telefonosField = new TextField();
        telefonosField.setPromptText("Teléfonos (separados por coma)");

        Button agregarBtn = new Button("Agregar Persona");
        Button actualizarBtn = new Button("Modificar Persona");
        Button eliminarBtn = new Button("Eliminar Persona");

        actualizarLista();

        // Botón Agregar
        agregarBtn.setOnAction(e -> {
            try {
                String nombre = nombreField.getText();
                String direccion = direccionField.getText();
                List<String> telefonos = Arrays.asList(telefonosField.getText().split(","));

                PersonaDAO.insertarPersona(nombre, direccion, telefonos);

                actualizarLista();
                limpiarCampos(nombreField, direccionField, telefonosField);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        // Botón Actualizar
        actualizarBtn.setOnAction(e -> {
            try {
                String selected = listaPersonas.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    int id = personaIdMap.get(selected.split(" - ")[0]);
                    String nombre = nombreField.getText();
                    String direccion = direccionField.getText();
                    List<String> telefonos = Arrays.asList(telefonosField.getText().split(","));

                    PersonaDAO.actualizarPersona(id, nombre, direccion, telefonos);
                    actualizarLista();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        // Botón Eliminar
        eliminarBtn.setOnAction(e -> {
            try {
                String selected = listaPersonas.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    int id = personaIdMap.get(selected.split(" - ")[0]);
                    PersonaDAO.eliminarPersona(id);
                    actualizarLista();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        root.getChildren().addAll(
                nombreField,
                direccionField,
                telefonosField,
                agregarBtn,
                actualizarBtn,
                eliminarBtn,
                listaPersonas
        );

        Scene scene = new Scene(root, 400, 500);
        primaryStage.setTitle("Agenda");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void actualizarLista() {
        try {
            List<Persona> personas = PersonaDAO.obtenerPersonas();
            listaPersonas.getItems().clear();
            personaIdMap.clear();

            for (Persona p : personas) {
                String info = p.getNombre() + " - " + p.getDireccion() + " - " + String.join(", ", p.getTelefonos());
                listaPersonas.getItems().add(info);
                personaIdMap.put(p.getNombre(), p.getId());
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void limpiarCampos(TextField nombre, TextField direccion, TextField telefonos) {
        nombre.clear();
        direccion.clear();
        telefonos.clear();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
