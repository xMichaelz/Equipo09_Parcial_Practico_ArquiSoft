package com.equipo9.tickets.config;

/**
 * Constantes del versionamiento por Custom Request Header.
 *
 * <p>Los endpoints declaran la versión que atienden con el atributo {@code headers}
 * de {@code @RequestMapping}, por ejemplo {@code headers = ApiVersion.V1}. Spring enruta
 * la petición al método cuyo valor de header coincide. {@link #ANY} se usa en endpoints
 * que no cambian entre versiones (basta con que el header esté presente; el valor lo
 * valida {@link ApiVersionFilter}).</p>
 */
public final class ApiVersion {

    public static final String HEADER = "X-API-Version";

    /** Endpoint disponible en cualquier versión soportada. */
    public static final String ANY = HEADER;
    public static final String V1 = HEADER + "=1";
    public static final String V2 = HEADER + "=2";

    private ApiVersion() {
    }
}
