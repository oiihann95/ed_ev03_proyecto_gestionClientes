package org.cuatrovientos.ed;
import java.sql.Connection;

public interface IBD {

    boolean conectar();

    void cerrarConexion();

    Connection getConexion();
}
