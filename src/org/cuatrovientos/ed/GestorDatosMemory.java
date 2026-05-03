package org.cuatrovientos.ed;

import org.cuatrovientos.ed.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GestorDatosMemory extends GestorDatos {

    private final ArrayList<Cliente> clientes;

    private int contadorId;

    public GestorDatosMemory() {
        this.clientes = new ArrayList<>();
        this.contadorId = 1;
    }

    @Override
    public boolean insertar(Cliente cliente) {
        try {

            if (cliente.getId() == 0) {
                cliente.setId(contadorId++);
            } else {

                if (cliente.getId() >= contadorId) {
                    contadorId = cliente.getId() + 1;
                }
            }
            clientes.add(cliente);
            System.out.println("[Memoria] Cliente insertado: " + cliente);
            return true;
        } catch (Exception e) {
            System.err.println("[Memoria] Error al insertar cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean borrar(int id) {
        boolean eliminado = clientes.removeIf(c -> c.getId() == id);
        if (eliminado) {
            System.out.println("[Memoria] Cliente con id=" + id + " eliminado.");
        } else {
            System.out.println("[Memoria] No se encontró cliente con id=" + id + " para eliminar.");
        }
        return eliminado;
    }

    @Override
    public boolean actualizar(Cliente clienteActualizado) {
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getId() == clienteActualizado.getId()) {
                clientes.set(i, clienteActualizado);
                System.out.println("[Memoria] Cliente actualizado: " + clienteActualizado);
                return true;
            }
        }
        System.out.println("[Memoria] No se encontró cliente con id=" + clienteActualizado.getId() + " para actualizar.");
        return false;
    }

    @Override
    public Cliente buscar(int id) {
        return clientes.stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientes);
    }

    @Override
    public List<Cliente> buscarPorNombre(String nombre) {
        String busqueda = nombre.toLowerCase();
        return clientes.stream()
                .filter(c -> c.getNombre().toLowerCase().contains(busqueda))
                .collect(Collectors.toList());
    }

    @Override
    public int contarClientes() {
        return clientes.size();
    }
}
