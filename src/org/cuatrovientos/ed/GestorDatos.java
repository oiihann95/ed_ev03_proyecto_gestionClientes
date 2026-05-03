package org.cuatrovientos.ed;

import org.cuatrovientos.ed.Cliente;
import java.util.List;


public abstract class GestorDatos {
    public abstract boolean insertar(Cliente cliente);

    public abstract boolean borrar(int id);

    public abstract boolean actualizar(Cliente cliente);

    public abstract Cliente buscar(int id);

    public abstract List<Cliente> listarTodos();

    public abstract List<Cliente> buscarPorNombre(String nombre);

    public abstract int contarClientes();
}
