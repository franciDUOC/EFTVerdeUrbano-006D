package cl.duoc.verdeurbano.dao;

/** Error al leer o escribir en la base de datos (conexión, SQL o filas afectadas). */
public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje) { super(mensaje); }
    public PersistenciaException(String mensaje, Throwable causa) { super(mensaje, causa); }
}
