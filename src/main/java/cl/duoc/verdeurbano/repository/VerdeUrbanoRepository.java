package cl.duoc.verdeurbano.repository;

import cl.duoc.verdeurbano.dao.OrdenDAO;
import cl.duoc.verdeurbano.dao.PersistenciaException;
import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.model.Solicitante;

import java.util.ArrayList;
import java.util.List;

/**
 * Centraliza las operaciones y aplica las reglas (duplicados y R1) antes de llamar al DAO.
 * Los controladores solo hablan con esta clase. El DAO llega por constructor, como interfaz.
 */
public class VerdeUrbanoRepository {

    private final OrdenDAO dao;

    public VerdeUrbanoRepository(OrdenDAO dao) {
        this.dao = dao;
    }

    public List<OrdenJardineria> obtenerOrdenes() { return dao.obtenerTodos(); }

    public List<Solicitante> obtenerSolicitantes() { return dao.obtenerSolicitantes(); }

    // ---------- búsqueda (sobrecarga: por texto o por solicitante) ----------
    public List<OrdenJardineria> buscar(String texto) {
        List<OrdenJardineria> resultado = new ArrayList<>();
        for (OrdenJardineria o : dao.obtenerTodos()) {
            if (o.coincideCon(texto)) resultado.add(o);
        }
        return resultado;
    }

    public List<OrdenJardineria> buscar(Solicitante solicitante) {
        List<OrdenJardineria> resultado = new ArrayList<>();
        for (OrdenJardineria o : dao.obtenerTodos()) {
            if (o.getSolicitante().equals(solicitante)) resultado.add(o);
        }
        return resultado;
    }

    // ---------- RF1 ----------
    public void registrar(OrdenJardineria orden) {
        for (OrdenJardineria o : dao.obtenerTodos()) {
            if (o.getCodigo().equals(orden.getCodigo())) {
                throw new IllegalArgumentException("El código " + orden.getCodigo() + " ya está registrado.");
            }
        }
        validarSolicitanteNuevo(orden.getSolicitante());
        dao.insertar(orden);
    }

    // ---------- RF4 + R1 ----------
    public void actualizar(OrdenJardineria propuesta) {
        OrdenJardineria actual = buscarPorId(propuesta.getId());
        if (!actual.getTipo().equals(propuesta.getTipo())) {
            throw new IllegalArgumentException("No se puede cambiar el tipo de una solicitud registrada.");
        }
        actual.validarCambioDeEstado(propuesta.getEstado());
        validarSolicitanteNuevo(propuesta.getSolicitante());
        dao.actualizar(propuesta);
    }

    // ---------- R1 ----------
    public void avanzarEstado(int id) {
        OrdenJardineria actual = buscarPorId(id);
        actual.avanzarEstado();
        dao.actualizar(actual);
    }

    // ---------- RF5 + R1 ----------
    public void eliminar(int id) {
        OrdenJardineria actual = buscarPorId(id);
        if (actual.estaFinalizada()) {
            throw new IllegalArgumentException("La solicitud " + actual.getCodigo() + " está Finalizada: no puede eliminarse.");
        }
        dao.eliminar(id);
    }

    // ---------- auxiliares ----------
    /** Lee la solicitud guardada en la base de datos (no se confía en el objeto de la pantalla). */
    private OrdenJardineria buscarPorId(int id) {
        for (OrdenJardineria o : dao.obtenerTodos()) {
            if (o.getId() == id) return o;
        }
        throw new PersistenciaException("La solicitud ya no existe en la base de datos.");
    }

    private void validarSolicitanteNuevo(Solicitante s) {
        if (s.getId() != 0) return;
        for (Solicitante existente : dao.obtenerSolicitantes()) {
            if (existente.getCodigo().equals(s.getCodigo())) {
                throw new IllegalArgumentException("El código de solicitante " + s.getCodigo() + " ya está registrado.");
            }
        }
    }
}

