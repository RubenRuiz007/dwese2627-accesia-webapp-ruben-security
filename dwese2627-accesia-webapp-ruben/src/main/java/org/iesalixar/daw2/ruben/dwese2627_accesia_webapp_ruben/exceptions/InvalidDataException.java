package org.iesalixar.daw2.ruben.dwese2627_accesia_webapp_ruben.exceptions;

import lombok.Getter;

/**
 * Excepción que se lanza cuando un dato no cumple una regla propia de la aplicación
 * (por ejemplo, un cupo mayor que el aforo del establecimiento).
 */
@Getter
public class InvalidDataException extends RuntimeException {

    /**
     * Nombre del recurso afectado (por ejemplo "establecimiento" o "tipoEntrada").
     */
    private final String resource;

    /**
     * Campo por el que se ha detectado el problema (por ejemplo "cupo" o "nombre").
     */
    private final String field;

    /**
     * Valor que ha provocado el problema.
     */
    private final Object value;

    /**
     * Crea la excepción con los datos del problema.
     *
     * @param resource nombre del recurso afectado
     * @param field    campo que da el problema
     * @param value    valor que da el problema
     */
    public InvalidDataException(String resource, String field, Object value) {
        super("Dato no válido: " + resource + " (" + field + "=" + value + ")");
        this.resource = resource;
        this.field = field;
        this.value = value;
    }
}
