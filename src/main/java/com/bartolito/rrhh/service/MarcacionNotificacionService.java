package com.bartolito.rrhh.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.function.IntSupplier;

/** Cola transaccional: ninguna llamada SMTP se realiza durante el ajuste. */
@Service
public class MarcacionNotificacionService {
    private final RRHHService rrhh;
    private final JdbcTemplate db;
    private final TransactionTemplate tx;
    private final boolean capturar;
    private final String ambiente;
    private final String destinatario;

    public MarcacionNotificacionService(RRHHService rrhh,
                                        @Qualifier("sigoldJdbcTemplate") JdbcTemplate db,
                                        @Value("${rrhh.notificaciones.marcaciones.capturar:false}") boolean capturar,
                                        @Value("${rrhh.notificaciones.marcaciones.ambiente:PRUEBA}") String ambiente,
                                        @Value("${rrhh.notificaciones.marcaciones.destinatario-prueba:}") String prueba,
                                        @Value("${rrhh.notificaciones.marcaciones.destinatario:mdiaz@gruposanbartolome.com}") String produccion) {
        this.rrhh = rrhh;
        this.db = db;
        this.tx = new TransactionTemplate(new DataSourceTransactionManager(Objects.requireNonNull(db.getDataSource())));
        this.capturar = capturar;
        this.ambiente = ambiente.trim().toUpperCase(Locale.ROOT);
        if (!"PRUEBA".equals(this.ambiente) && !"PRODUCCION".equals(this.ambiente))
            throw new IllegalArgumentException("Ambiente de notificaciones incorrecto.");
        this.destinatario = ("PRUEBA".equals(this.ambiente) ? prueba : produccion).trim();
        if (capturar && (!destinatario.matches("[^\\s,@;]+@[^\\s,@;]+\\.[^\\s,@;]+")
                || ("PRUEBA".equals(this.ambiente) && destinatario.equalsIgnoreCase(produccion.trim()))))
            throw new IllegalArgumentException("Configure un correo único y diferente del de producción para PRUEBA.");
    }

    private int codigo(Object o) {
        int n = Integer.parseInt(String.valueOf(o));
        if (n <= 0) throw new IllegalArgumentException("Código inválido.");
        return n;
    }

    private int tipo(Object o) {
        int n = Integer.parseInt(String.valueOf(o));
        if (n != 0 && n != 1) throw new IllegalArgumentException("Tipo de marcación inválido.");
        return n;
    }

    private String glosa(Object o) {
        if (!(o instanceof String)) throw new IllegalArgumentException("Ingrese glosa.");
        String s = ((String)o).trim();
        if (s.isEmpty() || s.length() > 500) throw new IllegalArgumentException("Glosa inválida.");
        return s;
    }

    private int personaMarcacion(int id) {
        return Objects.requireNonNull(db.queryForObject(
                "SELECT emp_id FROM dbo.bart_rrhh_marcaciones WHERE id=?", Integer.class, id));
    }

    /** Las rutas existentes mantienen su contrato y su verificación SQL de permisos. */
    public int agregar(int emp, String fecha, String hora, int tipo, int usuario, String login,
                       Integer aux, int grupo, int servicio, int clase, String glosa) {
        return individual("A", null, emp, usuario, login, grupo, servicio,
                () -> rrhh.agregarMarcacion(emp,fecha,hora,tipo,String.valueOf(usuario),aux,grupo,servicio,clase,glosa));
    }

    public int modificar(int id, int tipo, int usuario, String login,
                         Integer aux, int grupo, int servicio, int clase, String glosa) {
        return individual("M",id,null,usuario,login,grupo,servicio,
                () -> rrhh.modificarMarcacion(id,tipo,String.valueOf(usuario),aux,grupo,servicio,clase,glosa));
    }

    public int eliminar(int id, Integer aux, int grupo, int servicio, int usuario, String login) {
        return individual("E",id,null,usuario,login,grupo,servicio,
                () -> rrhh.eliminarMarcacion(id,aux,grupo,servicio,usuario));
    }

    private int individual(String op, Integer id, Integer emp, int usuario, String login,
                           int grupo, int servicio, IntSupplier escribir) {
        if (!capturar) return escribir.getAsInt();
        return tx.execute(status -> {
            int persona = emp != null ? emp : personaMarcacion(id);
            asegurarTransaccion(persona);
            List<Map<String,Object>> eventos = new ArrayList<>();
            int r = ejecutar(op,id,persona,usuario,escribir,eventos);
            if (r > 0) encolar(persona,usuario,login,grupo,servicio,eventos);
            return r;
        });
    }

    /** Un clic en Guardar, una transacción y una notificación; solo ajustes auditados. */
    public List<Integer> guardarLote(int emp, int usuario, String login, Integer aux,
                                     int grupo, int servicio, List<?> operaciones) {
        if (operaciones == null || operaciones.isEmpty() || operaciones.size() > 100)
            throw new IllegalArgumentException("Cantidad de ajustes inválida.");
        return tx.execute(status -> {
            asegurarTransaccion(emp);
            List<Integer> resultados = new ArrayList<>();
            List<Map<String,Object>> eventos = new ArrayList<>();
            Set<Integer> ids = new HashSet<>();
            for (Object objeto : operaciones) {
                if (!(objeto instanceof Map)) throw new IllegalArgumentException("Ajuste inválido.");
                Map<?,?> op = (Map<?,?>) objeto;
                int t = tipo(op.get("tipomarc"));
                int clase = codigo(op.get("codiClasAjuste"));
                String motivo = glosa(op.get("glosaAjuste"));
                int r;
                if ("M".equals(op.get("operacion"))) {
                    int id = codigo(op.get("id"));
                    if (!ids.add(id) || personaMarcacion(id) != emp)
                        throw new IllegalArgumentException("Marcación duplicada o ajena al trabajador.");
                    r = ejecutar("M",id,emp,usuario,
                            () -> rrhh.modificarMarcacion(id,t,String.valueOf(usuario),aux,grupo,servicio,clase,motivo),eventos);
                } else if ("A".equals(op.get("operacion"))) {
                    String fecha = LocalDate.parse(String.valueOf(op.get("fecha"))).toString();
                    String hora = LocalTime.parse(String.valueOf(op.get("hora"))).toString();
                    r = ejecutar("A",null,emp,usuario,
                            () -> rrhh.agregarMarcacion(emp,fecha,hora,t,String.valueOf(usuario),aux,grupo,servicio,clase,motivo),eventos);
                } else {
                    throw new IllegalArgumentException("Operación de Guardar inválida.");
                }
                if (r <= 0) throw new IllegalStateException("No se confirmó uno de los ajustes; no se guardó el lote.");
                resultados.add(r);
            }
            if (capturar) encolar(emp,usuario,login,grupo,servicio,eventos);
            return resultados;
        });
    }

    private void asegurarTransaccion(int emp) {
        // SQL Server puede iniciar la transacción JDBC implícita con la primera lectura de tabla.
        // Comprobar ANTES del SP: de otro modo podría abrir y confirmar su propia transacción.
        db.queryForList("SELECT TOP (1) id FROM dbo.bart_rrhh_marcaciones WHERE emp_id=?",emp);
        Integer abiertas = db.queryForObject("SELECT @@TRANCOUNT",Integer.class);
        if (abiertas == null || abiertas < 1)
            throw new IllegalStateException("No se pudo iniciar la transacción del lote.");
    }

    /** Lee el ID real de la auditoría, no el número de filas afectadas por M/E. */
    private int ejecutar(String op, Integer id, int emp, int usuario,
                         IntSupplier escribir, List<Map<String,Object>> eventos) {
        if (!capturar) return escribir.getAsInt();
        int anterior = id == null ? 0 : Objects.requireNonNull(db.queryForObject(
                "SELECT ISNULL(MAX(id_ajuste),0) FROM dbo.bart_rrhh_marcaciones_ajuste WHERE id_marcacion=?",
                Integer.class, id));
        int resultado = escribir.getAsInt();
        if (resultado <= 0) return resultado;
        int idReal = id == null ? resultado : id;
        List<Map<String,Object>> filas = db.queryForList(
                "SELECT id_ajuste,id_marcacion,emp_id,fecha,hora_ajustada,tipomarc,tipoOperacion,"
                        + "codiClasAjuste,motivo,usuacrea,fechcrea FROM dbo.bart_rrhh_marcaciones_ajuste "
                        + "WHERE id_marcacion=? AND id_ajuste>? ORDER BY id_ajuste", idReal, anterior);
        if (filas.size() != 1) throw new IllegalStateException("No se pudo identificar inequívocamente el historial del ajuste.");
        Map<String,Object> h = filas.get(0);
        if (codigo(h.get("emp_id")) != emp || codigo(h.get("usuacrea")) != usuario
                || !op.equals(String.valueOf(h.get("tipoOperacion")).trim()))
            throw new IllegalStateException("El historial no corresponde a la operación actual.");
        eventos.add(h);
        return resultado;
    }

    private void encolar(int emp, int usuario, String login, int grupo, int servicio,
                         List<Map<String,Object>> eventos) {
        if (eventos.isEmpty()) throw new IllegalStateException("No hay ajustes auditados.");
        String nombre = "ID " + emp;
        try {
            Object n = rrhh.seleccionarPersonal(emp).get("nombre");
            if (n != null && !n.toString().trim().isEmpty()) nombre = n.toString();
        } catch (NoSuchElementException e) {
            // Si no existe el registro maestro se conserva el ID verificado por el ajuste.
        }
        String servicioTexto = String.valueOf(servicio);
        List<Map<String,Object>> servicios = db.queryForList(
                "SELECT nombServ,codiDepa FROM dbo.bart_rrhh_servicio WHERE codiServ=?", servicio);
        String departamento = "No determinado";
        if (servicios.size()==1) {
            Object n = servicios.get(0).get("nombServ");
            if (n != null) servicioTexto += " - " + n;
            Object d = servicios.get(0).get("codiDepa");
            if (d != null) departamento = String.valueOf(d);
        }
        String empresa = "No determinada";
        List<Map<String,Object>> empresas = db.queryForList(
                "SELECT DISTINCT EmpresaId,codiDepa FROM dbo.bart_rrhh_asis_programacion_cabecera "
                        + "WHERE codiGrup=? AND anulProg=0", grupo);
        if (empresas.size()==1) {
            Map<String,Object> contexto = empresas.get(0);
            Object idEmpresa = contexto.get("EmpresaId");
            Object idDepa = contexto.get("codiDepa");
            if (idEmpresa != null) {
                String codigoEmpresa = idEmpresa.toString().trim();
                empresa = codigoEmpresa;
                // Los nombres se leen de maestros existentes. Si no están visibles,
                // se conserva el código; no se inventan nombres.
                String nombreEmpresa = nombreMaestro("dbo.Empresa", "EmpresaDescripcion",
                        "EmpresaId=?", idEmpresa);
                if (nombreEmpresa == null)
                    nombreEmpresa = nombreMaestro("dbo.Empresa", "nombEmpr", "EmpresaId=?", idEmpresa);
                if (nombreEmpresa != null) empresa = codigoEmpresa + " - " + nombreEmpresa;
                if (idDepa != null) {
                    departamento = idDepa.toString();
                    String nombreDepa = nombreMaestro("dbo.bart_rrhh_departamento", "nombDepa",
                            "EmpresaId=? AND codiDepa=?", idEmpresa, idDepa);
                    if (nombreDepa != null) departamento += " - " + nombreDepa;
                }
            }
        }
        UUID lote = UUID.randomUUID();
        String asunto = MarcacionCorreoFormato.asunto(ambiente,nombre,eventos);
        String cuerpo = MarcacionCorreoFormato.cuerpo(ambiente,lote,nombre,emp,empresa,
                departamento,grupo,servicioTexto,login + " (" + usuario + ")",eventos);
        Long cola = db.queryForObject(
                "INSERT INTO dbo.bart_rrhh_marcaciones_notificacion(lote,emp_id,codiGrup,codiServ,usuario,ambiente,destinatario,asunto,cuerpo) "
                        + "OUTPUT INSERTED.id_notificacion VALUES(CONVERT(uniqueidentifier,?),?,?,?,?,?,?,?,?)",
                Long.class,lote.toString(),emp,grupo,servicio,usuario,ambiente,destinatario,asunto,cuerpo);
        for (Map<String,Object> h : eventos)
            db.update("INSERT INTO dbo.bart_rrhh_marcaciones_notificacion_detalle(id_ajuste,id_notificacion) VALUES(?,?)",
                    h.get("id_ajuste"),cola);
    }
    /** Sólo para etiquetas de correo; todos los identificadores son constantes internas. */
    private String nombreMaestro(String tabla, String columna, String filtro, Object... parametros) {
        Integer disponible = db.queryForObject(
                "SELECT CASE WHEN COL_LENGTH(?,?) IS NOT NULL "
                        + "AND HAS_PERMS_BY_NAME(?,'OBJECT','SELECT')=1 THEN 1 ELSE 0 END",
                Integer.class, tabla, columna, tabla);
        if (!Integer.valueOf(1).equals(disponible)) return null;
        List<String> nombres = db.queryForList(
                "SELECT DISTINCT CONVERT(nvarchar(300),"+columna+") FROM "+tabla+" WHERE "+filtro,
                String.class,parametros);
        if (nombres.size()!=1 || nombres.get(0)==null || nombres.get(0).trim().isEmpty()) return null;
        return nombres.get(0).trim();
    }

}
