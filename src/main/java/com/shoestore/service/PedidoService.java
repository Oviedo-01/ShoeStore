package com.shoestore.service;

import com.google.gson.reflect.TypeToken;
import com.shoestore.model.Pedido;
import com.shoestore.persistence.PersistenciaManager;
import com.shoestore.utils.Constantes;

import java.lang.reflect.Type;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;

public class PedidoService {

    private Queue<Pedido> historial;
    private final PersistenciaManager persistencia;
    private int contadorId = 1;

    public PedidoService() {
        this.persistencia = PersistenciaManager.getInstance();
        this.historial = new ArrayDeque<>();
        cargar();
    }

    public void registrar(Pedido pedido) {
        pedido.setId(contadorId++);
        historial.add(pedido);
        guardar();
    }

    public List<Pedido> obtenerTodos() {
        return new ArrayList<>(historial);
    }

    public List<Pedido> porUsuario(int usuarioId) {
        return historial.stream()
                .filter(p -> p.getUsuario().getId() == usuarioId)
                .collect(Collectors.toList());
    }

    public double totalVentas() {
        return historial.stream()
                .mapToDouble(Pedido::getTotal)
                .sum();
    }

    public void guardar() {
        persistencia.guardar(Constantes.ARCHIVO_PEDIDOS, new ArrayList<>(historial));
    }

    private void cargar() {
        Type tipo = new TypeToken<List<Pedido>>(){}.getType();
        List<Pedido> cargados = persistencia.cargar(Constantes.ARCHIVO_PEDIDOS, tipo);
        if (cargados != null && !cargados.isEmpty()) {
            historial = new ArrayDeque<>(cargados);
            contadorId = cargados.stream()
                    .mapToInt(Pedido::getId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}