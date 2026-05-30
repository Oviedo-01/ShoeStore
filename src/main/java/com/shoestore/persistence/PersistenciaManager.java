package com.shoestore.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.shoestore.utils.Constantes;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;

public class PersistenciaManager {

    // volatile: todos los hilos ven el valor actualizado, sin caché local
    private static volatile PersistenciaManager instancia;

    private final Gson gson;

    // Constructor privado: nadie puede hacer new PersistenciaManager()
    private PersistenciaManager() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
        crearCarpetaData();
    }

    // Double-checked locking: evita condición de carrera
    public static PersistenciaManager getInstance() {
        if (instancia == null) {                         // 1er check: sin bloqueo
            synchronized (PersistenciaManager.class) {  // bloquea solo si es null
                if (instancia == null) {                 // 2do check: con bloqueo
                    instancia = new PersistenciaManager();
                }
            }
        }
        return instancia;
    }

    // Guarda cualquier objeto como JSON
    public <T> void guardar(String rutaArchivo, T datos) {
        try {
            Path path = Paths.get(rutaArchivo);
            Files.createDirectories(path.getParent());
            try (Writer writer = new FileWriter(path.toFile())) {
                gson.toJson(datos, writer);
            }
        } catch (IOException e) {
            System.err.println("Error al guardar " + rutaArchivo + ": " + e.getMessage());
        }
    }

    // Carga un JSON y lo convierte al tipo que le indiques
    public <T> T cargar(String rutaArchivo, Type tipo) {
        try {
            Path path = Paths.get(rutaArchivo);
            if (!Files.exists(path)) return null;
            try (Reader reader = new FileReader(path.toFile())) {
                return gson.fromJson(reader, tipo);
            }
        } catch (IOException e) {
            System.err.println("Error al cargar " + rutaArchivo + ": " + e.getMessage());
            return null;
        }
    }

    // Elimina un archivo JSON
    public boolean eliminar(String rutaArchivo) {
        try {
            return Files.deleteIfExists(Paths.get(rutaArchivo));
        } catch (IOException e) {
            System.err.println("Error al eliminar " + rutaArchivo + ": " + e.getMessage());
            return false;
        }
    }

    // Crea la carpeta data/ si no existe
    private void crearCarpetaData() {
        try {
            Files.createDirectories(Paths.get("data"));
        } catch (IOException e) {
            System.err.println("Error al crear carpeta data/: " + e.getMessage());
        }
    }
}
