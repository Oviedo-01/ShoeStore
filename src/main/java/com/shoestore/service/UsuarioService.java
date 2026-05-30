package com.shoestore.service;

import com.google.gson.reflect.TypeToken;
import com.shoestore.interfaces.Gestionable;
import com.shoestore.model.Usuario;
import com.shoestore.persistence.PersistenciaManager;
import com.shoestore.utils.Constantes;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class UsuarioService implements Gestionable {

    private List<Usuario> usuarios;
    private final PersistenciaManager persistencia;
    private int contadorId = 1;

    public UsuarioService() {
        this.persistencia = PersistenciaManager.getInstance();
        this.usuarios = new ArrayList<>();
        cargar();
        crearAdminSiNoExiste();
    }

    // ── Gestionable ──────────────────────────────────
    @Override
    public void agregar() {}

    @Override
    public void eliminar(int id) {
        usuarios.removeIf(u -> u.getId() == id);
        guardar();
    }

    @Override
    public void actualizar() {
        guardar();
    }

    // ── Lógica de negocio ─────────────────────────────
    public boolean registrar(Usuario u) {
        if (existeEmail(u.getEmail())) return false;
        u.setId(contadorId++);
        u.setRol(Constantes.ROL_CLIENTE);
        usuarios.add(u);
        guardar();
        return true;
    }

    public Usuario login(String email, String contrasena) {
        return usuarios.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email)
                        && u.getContrasena().equals(contrasena))
                .findFirst()
                .orElse(null);
    }

    public boolean existeEmail(String email) {
        return usuarios.stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    public List<Usuario> obtenerTodos() {
        return new ArrayList<>(usuarios);
    }

    public Usuario buscarPorId(int id) {
        return usuarios.stream()
                .filter(u -> u.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // Crea un admin por defecto si no hay ninguno
    private void crearAdminSiNoExiste() {
        boolean hayAdmin = usuarios.stream()
                .anyMatch(u -> Constantes.ROL_ADMIN.equalsIgnoreCase(u.getRol()));
        if (!hayAdmin) {
            Usuario admin = new Usuario(
                    contadorId++,
                    "Administrador",
                    "admin@shoestore.com",
                    "admin123",
                    Constantes.ROL_ADMIN
            );
            usuarios.add(admin);
            guardar();
        }
    }

    public void cambiarRol(int id, String nuevoRol) {
        Usuario u = buscarPorId(id);
        if (u != null) {
            u.setRol(nuevoRol);
            guardar();
        }
    }

    // ── Persistencia ──────────────────────────────────
    public void guardar() {
        persistencia.guardar(Constantes.ARCHIVO_USUARIOS, usuarios);
    }

    private void cargar() {
        Type tipo = new TypeToken<List<Usuario>>(){}.getType();
        List<Usuario> cargados = persistencia.cargar(Constantes.ARCHIVO_USUARIOS, tipo);
        if (cargados != null && !cargados.isEmpty()) {
            usuarios = cargados;
            contadorId = usuarios.stream()
                    .mapToInt(Usuario::getId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}