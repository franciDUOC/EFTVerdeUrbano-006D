package cl.duoc.verdeurbano.dao;

import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.model.Solicitante;

import java.util.List;

/** Contrato DAO. El Repository depende de esta interfaz, no de MySQL. */
public interface OrdenDAO {
    List<OrdenJardineria> obtenerTodos();
    List<Solicitante> obtenerSolicitantes();

    /** Guarda la solicitud. Si su solicitante es nuevo (ID 0) lo guarda antes, en la misma transacción. */
    void insertar(OrdenJardineria orden);
    void actualizar(OrdenJardineria orden);
    void eliminar(int id);
}

