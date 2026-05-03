package org.cuatrovientos.ed;

import org.cuatrovientos.ed.*;


import java.util.List;
import java.util.Scanner;

public class App {

    private static Scanner scanner = new Scanner(System.in);
    private static GestorDatos gestor;

    public static void main(String[] args) {
        mostrarBienvenida();
        gestor = seleccionarModoAlmacenamiento();
        menuPrincipal();
        cerrarAplicacion();
    }

    private static void mostrarBienvenida() {
        System.out.println("     Gestión de Clientes      ");
    }

    private static GestorDatos seleccionarModoAlmacenamiento() {
        System.out.println("\n¿Dónde quieres guardar los datos?");
        System.out.println("  1. En Memoria  (datos volátiles, se pierden al cerrar)");
        System.out.println("  2. En Base de Datos ");
        System.out.print("\nElige una opción [1/2]: ");

        while (true) {
            String opcion = scanner.nextLine().trim();
            switch (opcion) {
                case "1":
                    System.out.println("Modo seleccionado: MEMORIA (ArrayList)");
                    return new GestorDatosMemory();
                case "2":
                    System.out.println("Modo seleccionado: BASE DE DATOS");

                    return new GestorDatosBD();
                default:
                    System.out.print("Opción no válida. Introduce 1 o 2: ");
            }
        }
    }

    private static void menuPrincipal() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("╔══════════════════════════════════════════════╗");
            System.out.println("║               MENÚ PRINCIPAL                 ║");
            System.out.println("╠══════════════════════════════════════════════╣");
            System.out.println("║  1. Añadir cliente                           ║");
            System.out.println("║  2. Listar todos los clientes                ║");
            System.out.println("║  3. Buscar cliente por ID                    ║");
            System.out.println("║  4. Buscar clientes por nombre               ║");
            System.out.println("║  5. Actualizar cliente                       ║");
            System.out.println("║  6. Eliminar cliente                         ║");
            System.out.println("║  0. Salir                                    ║");
            System.out.println("╚══════════════════════════════════════════════╝");
            System.out.print("Opción: ");

            String opcion = scanner.nextLine().trim();
            System.out.println();

            switch (opcion) {
                case "1": opcionInsertar();         break;
                case "2": opcionListarTodos();      break;
                case "3": opcionBuscarPorId();      break;
                case "4": opcionBuscarPorNombre();  break;
                case "5": opcionActualizar();       break;
                case "6": opcionEliminar();         break;
                case "0": continuar = false;        break;
                default:
                    System.out.println("Opción no reconocida. Inténtalo de nuevo.\n");
            }
        }
    }

    private static void opcionInsertar() {
        System.out.println("── AÑADIR CLIENTE ──────────────────────────");
        System.out.print("Nombre    : ");
        String nombre = scanner.nextLine().trim();

        System.out.print("Dirección : ");
        String direccion = scanner.nextLine().trim();

        if (nombre.isEmpty() || direccion.isEmpty()) {
            System.out.println("⚠ El nombre y la dirección no pueden estar vacíos.\n");
            return;
        }

        Cliente c = new Cliente(nombre, direccion);
        if (gestor.insertar(c)) {
            System.out.println("✔ Cliente añadido correctamente con id=" + c.getId() + "\n");
        } else {
            System.out.println("✘ Error al añadir el cliente.\n");
        }
    }

    /** READ: Lista todos los clientes almacenados. */
    private static void opcionListarTodos() {
        System.out.println("── TODOS LOS CLIENTES ──────────────────────");
        List<Cliente> lista = gestor.listarTodos();
        if (lista.isEmpty()) {
            System.out.println("  (No hay clientes registrados)");
        } else {
            lista.forEach(c -> System.out.println("  " + c));
        }
        System.out.println("  Total: " + lista.size() + " cliente(s)\n");
    }

    private static void opcionBuscarPorId() {
        System.out.println("── BUSCAR POR ID ───────────────────────────");
        System.out.print("ID del cliente: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Cliente c = gestor.buscar(id);
            if (c != null) {
                System.out.println("✔ Encontrado: " + c);
            } else {
                System.out.println("⚠ No existe ningún cliente con id=" + id);
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠ El ID debe ser un número entero.");
        }
        System.out.println();
    }

    private static void opcionBuscarPorNombre() {
        System.out.println("── BUSCAR POR NOMBRE ───────────────────────");
        System.out.print("Nombre (parcial o completo): ");
        String nombre = scanner.nextLine().trim();
        List<Cliente> resultado = gestor.buscarPorNombre(nombre);
        if (resultado.isEmpty()) {
            System.out.println("  (Sin resultados para \"" + nombre + "\")");
        } else {
            resultado.forEach(c -> System.out.println("  " + c));
        }
        System.out.println();
    }

    private static void opcionActualizar() {
        System.out.println("── ACTUALIZAR CLIENTE ──────────────────────");
        System.out.print("ID del cliente a actualizar: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Cliente existente = gestor.buscar(id);
            if (existente == null) {
                System.out.println("⚠ No existe ningún cliente con id=" + id + "\n");
                return;
            }
            System.out.println("  Cliente actual: " + existente);

            System.out.print("Nuevo nombre    [intro = mantener actual]: ");
            String nombre = scanner.nextLine().trim();
            System.out.print("Nueva dirección [intro = mantener actual]: ");
            String direccion = scanner.nextLine().trim();

            if (!nombre.isEmpty())    existente.setNombre(nombre);
            if (!direccion.isEmpty()) existente.setDireccion(direccion);

            if (gestor.actualizar(existente)) {
                System.out.println("✔ Cliente actualizado: " + existente);
            } else {
                System.out.println("✘ Error al actualizar el cliente.");
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠ El ID debe ser un número entero.");
        }
        System.out.println();
    }

    private static void opcionEliminar() {
        System.out.println("── ELIMINAR CLIENTE ────────────────────────");
        System.out.print("ID del cliente a eliminar: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Cliente existente = gestor.buscar(id);
            if (existente == null) {
                System.out.println("⚠ No existe ningún cliente con id=" + id + "\n");
                return;
            }
            System.out.println("  Se va a eliminar: " + existente);
            System.out.print("  ¿Confirmar? [s/n]: ");
            String confirmacion = scanner.nextLine().trim().toLowerCase();
            if (confirmacion.equals("s")) {
                if (gestor.borrar(id)) {
                    System.out.println("✔ Cliente eliminado correctamente.");
                } else {
                    System.out.println("✘ Error al eliminar el cliente.");
                }
            } else {
                System.out.println("  Operación cancelada.");
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠ El ID debe ser un número entero.");
        }
        System.out.println();
    }
    private static void cerrarAplicacion() {

        if (gestor instanceof GestorDatosBD) {
            ((GestorDatosBD) gestor).cerrarConexion();
        }
        scanner.close();
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║       Aplicación cerrada. ¡Hasta pronto!     ║");
        System.out.println("╚══════════════════════════════════════════════╝");
    }
}
