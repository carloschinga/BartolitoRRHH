package com.bartolito.rrhh.controller;

import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javax.net.ssl.SSLException;
import javax.sql.DataSource;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.NoRouteToHostException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.TimeUnit;

/**
 * Diagnostico temporal y de solo lectura.
 * Deshabilitado por defecto; requiere un usuario autorizado explicito.
 * No acepta hosts, puertos ni SQL proporcionados por el cliente.
 */
@RestController
@RequestMapping("/api/precontabilizacion")
@ConditionalOnProperty(name = "preconta.diagnostico.enabled",
        havingValue = "true", matchIfMissing = false)
public class PrecontaConexionDiagnosticoController {

    private static final Logger log =
            LoggerFactory.getLogger(PrecontaConexionDiagnosticoController.class);
    private static final int PUERTO = 1433;
    private static final int TCP_TIMEOUT_MS = 5000;

    private final JdbcTemplate erh;
    private final JdbcTemplate sigold;
    private final String usuario;
    private final AtomicBoolean ejecutando = new AtomicBoolean(false);
    private volatile long ultimaFinalizacion;
    private volatile boolean pruebaAnterior;

    public PrecontaConexionDiagnosticoController(
            @Qualifier("erhDesJdbcTemplate") JdbcTemplate erh,
            @Qualifier("sigoldJdbcTemplate") JdbcTemplate sigold,
            @Value("${preconta.diagnostico.usuario:}") String usuario) {
        this.erh = erh;
        this.sigold = sigold;
        this.usuario = usuario.trim();
    }

    @GetMapping("/diagnostico-conexion")
    public ResponseEntity<Map<String, Object>> diagnosticar(Authentication auth) {

        if (auth == null || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (usuario.isEmpty() || !usuario.equalsIgnoreCase(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!ejecutando.compareAndSet(false, true)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
        try {
            if (pruebaAnterior && System.nanoTime() - ultimaFinalizacion
                    < TimeUnit.SECONDS.toNanos(30)) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
            }

            String referencia = UUID.randomUUID().toString();
            Map<String, Object> resultado = new LinkedHashMap<>();
            resultado.put("resultado", "ok");
            resultado.put("referencia", referencia);
            resultado.put("erhDes", probar(erh, "172.10.1.21", "ERH_DES", referencia));
            resultado.put("sigold", probar(sigold, "172.10.2.28", "SIGOLDHOSPITAL", referencia));
            ultimaFinalizacion = System.nanoTime();
            pruebaAnterior = true;

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(resultado);
        } finally {
            ejecutando.set(false);
        }
    }

    private Map<String, Object> probar(JdbcTemplate jdbc, String host,
            String baseDatos, String referencia) {

        Map<String, Object> datos = new LinkedHashMap<>();

        // No realizar pruebas contra un destino distinto al esperado.
        DataSource ds = jdbc.getDataSource();
        if (!(ds instanceof HikariDataSource)) {
            datos.put("configuracion", "NO_VERIFICADA");
            datos.put("tcp", "NO_EJECUTADO");
            datos.put("jdbc", "NO_EJECUTADO");
            return datos;
        }
        String url = ((HikariDataSource) ds).getJdbcUrl();
        String esperada = "jdbc:sqlserver://" + host + ":" + PUERTO + ";";
        String bd = ";databasename=" + baseDatos.toLowerCase(Locale.ROOT) + ";";
        if (url == null
                || !url.toLowerCase(Locale.ROOT).startsWith(esperada)
                || !(url.toLowerCase(Locale.ROOT) + ";").contains(bd)) {
            datos.put("configuracion", "DISTINTA_A_LA_ESPERADA");
            datos.put("tcp", "NO_EJECUTADO");
            datos.put("jdbc", "NO_EJECUTADO");
            return datos;
        }

        datos.put("configuracion", "OK");

        long inicioTcp = System.nanoTime();
        String tcp;
        try (Socket socket = new Socket()) {
            // Destino fijo, igual al datasource verificado.
            socket.connect(new InetSocketAddress(host, PUERTO), TCP_TIMEOUT_MS);
            tcp = "TCP_OK";
        } catch (SocketTimeoutException ex) {
            tcp = "TCP_TIMEOUT";
            log.warn("Diagnostico TCP " + baseDatos + " ref=" + referencia, ex);
        } catch (NoRouteToHostException ex) {
            tcp = "TCP_RUTA_NO_DISPONIBLE";
            log.warn("Diagnostico TCP " + baseDatos + " ref=" + referencia, ex);
        } catch (ConnectException ex) {
            String msg = String.valueOf(ex.getMessage()).toLowerCase(Locale.ROOT);
            tcp = msg.contains("refused") ? "TCP_RECHAZADO" : "TCP_ERROR_CONEXION";
            log.warn("Diagnostico TCP " + baseDatos + " ref=" + referencia, ex);
        } catch (Exception ex) {
            tcp = "TCP_ERROR";
            log.warn("Diagnostico TCP " + baseDatos + " ref=" + referencia, ex);
        }

        datos.put("tcp", tcp);
        datos.put("tcpMs", TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicioTcp));

        if (!"TCP_OK".equals(tcp)) {
            datos.put("jdbc", "NO_EJECUTADO");
            return datos;
        }

        long inicioJdbc = System.nanoTime();
        try {
            // Usa exactamente el pool de la aplicacion, sin consultar tablas.
            Integer valor = jdbc.queryForObject("SELECT 1", Integer.class);
            datos.put("jdbc", Integer.valueOf(1).equals(valor)
                    ? "JDBC_OK" : "JDBC_RESPUESTA_INESPERADA");
        } catch (RuntimeException ex) {
            datos.put("jdbc", clasificarJdbc(ex));
            log.warn("Diagnostico JDBC " + baseDatos + " ref=" + referencia, ex);
        }
        datos.put("jdbcMs", TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - inicioJdbc));
        return datos;
    }

    private String clasificarJdbc(Throwable error) {
        String resultado = "JDBC_ERROR_CONEXION";
        Set<Throwable> vistos = Collections.newSetFromMap(new IdentityHashMap<>());
        Throwable causa = error;
        boolean tls = false;
        boolean prelogin = false;
        boolean timeout = false;
        boolean pool = false;

        while (causa != null && vistos.add(causa)) {
            if (causa instanceof SQLException) {
                switch (((SQLException) causa).getErrorCode()) {
                    case 18456: return "JDBC_AUTENTICACION_SQL";
                    case 4060:
                    case 4064: return "JDBC_BASE_NO_DISPONIBLE";
                    case 229:
                    case 916: return "JDBC_PERMISO_DENEGADO";
                    default: break;
                }
            }

            String msg = String.valueOf(causa.getMessage()).toLowerCase(Locale.ROOT);
            if (causa instanceof SSLException || msg.contains("sslhandshake")
                    || msg.contains("secure connection") || msg.contains("pkix")
                    || msg.contains("certificate_unknown")) {
                tls = true;
            }
            if (msg.contains("prelogin") || msg.contains("pre-login")) {
                prelogin = true;
            }
            if (msg.contains("connection is not available")
                    && msg.contains("timed out")) {
                pool = true;
            }
            if (causa instanceof SQLTimeoutException
                    || causa instanceof SocketTimeoutException
                    || msg.contains("timed out") || msg.contains("timeout")) {
                timeout = true;
            }
            causa = causa.getCause();
        }

        if (tls) resultado = "JDBC_TLS";
        else if (prelogin) resultado = "JDBC_PRELOGIN";
        else if (pool) resultado = "JDBC_POOL_TIMEOUT";
        else if (timeout) resultado = "JDBC_TIMEOUT";
        return resultado;
    }
}
