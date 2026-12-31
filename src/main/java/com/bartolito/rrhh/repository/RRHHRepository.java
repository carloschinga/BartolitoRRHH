package com.bartolito.rrhh.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.stereotype.Repository;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class RRHHRepository {

    @Autowired
    @Qualifier("sigoldJdbcTemplate")
    private JdbcTemplate sigoldJdbc;
    private String string;

    @Autowired
    @Qualifier("lolfarJdbcTemplate")
    private JdbcTemplate lolfarJdbc;


    /*====================== SECCIÓN DE LA GESTIÓN TURNOS ======================*/

    public List<Map<String, Object>> obtenerTurnos() {
        String sql = "EXEC sp_bart_rrhh_asis_turno_listar";
        return sigoldJdbc.queryForList(sql);
    }

    public List<Map<String, Object>> seleccionarTurnoPorCodigo(int codiTurn) {
        String sql = "EXEC sp_bart_rrhh_asis_turno_seleccionar ?";

        return sigoldJdbc.queryForList(sql, codiTurn);
    }

    public int agregarTurno(String nombTurn, String ingrTurn, String saldTurn) {
        String sql = "EXEC sp_bart_rrhh_asis_turno_agregar ?, ?, ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, nombTurn, ingrTurn, saldTurn);
    }

    public int editarTurno(int codiTurn, String nombTurn, String ingrTurn, String saldTurn) {
        String sql = "EXEC sp_bart_rrhh_asis_turno_editar ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiTurn, nombTurn, ingrTurn, saldTurn);
    }

    /*====================== SECCIÓN DE LA GESTIÓN HORARIO ======================*/

    public List<Map<String, Object>> obtenerHorarioPorEmpresa(int codiEmpr) {
        String sql = "EXEC sp_bart_rrhh_asis_horario_listar ?";
        return sigoldJdbc.queryForList(sql,codiEmpr);
    }

    public List<Map<String, Object>> obtenerHorarioPorEmpresaTurnos(String EmpresaId) {
        String sql = "EXEC [sp_bart_rrhh_asis_horario_listar_turnos] ?";
        return sigoldJdbc.queryForList(sql, EmpresaId);
    }

    public List<Map<String, Object>> seleccionarHorarioPorCodigo(int codiHora) {
        String sql = "EXEC sp_bart_rrhh_asis_horario_seleccionar ?";

        return sigoldJdbc.queryForList(sql, codiHora);
    }

    public int agregarHorario(String nombHora, String cortHora, Integer usuacrea, Integer codiEmpr) {
        String sql = "EXEC sp_bart_rrhh_asis_horario_agregar ?, ?, ?, ?";
        return sigoldJdbc.queryForObject(sql, Integer.class, nombHora, cortHora, usuacrea, codiEmpr);
    }

    public int editarHorario(Integer codiHora, String nombHora, String cortHora, Integer usuamodi,Integer codiEmpr, Integer anulHora) {
        String sql = "EXEC sp_bart_rrhh_asis_horario_editar ?, ?, ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiHora, nombHora, cortHora, usuamodi, codiEmpr,anulHora   );
    }
    public String obtenerSiguienteCorrelativo(String tipo, Integer codiEmpr) {
        String sql = "EXEC dbo.sp_bart_rrhh_asis_horario_siguiente_correlativo ?, ?";
        return sigoldJdbc.queryForObject(
                sql, String.class, tipo, codiEmpr);
    }


    /*====================== SECCIÓN DE GESTION DETALLE HORARIO ======================*/

    public List<Map<String, Object>> obtenerHorarioDetalle() {
        String sql = "SELECT * FROM view_bart_rrhh_asis_horario_detalle";
        return sigoldJdbc.queryForList(sql);
    }

    public List<Map<String, Object>> seleccionarHorarioDetallePorCodigo(Integer codiHora) {

        // Los turnos se obtienen de SIGOLDHOSPITAL.
        String sql =
                "SELECT v.*, d.usuacrea AS usuarioCreacionAuditoria, " +
                        "d.usuamodi AS usuarioModificacionAuditoria " +
                        "FROM dbo.view_bart_rrhh_asis_horario_detalle v " +
                        "INNER JOIN dbo.bart_rrhh_asis_horario_detalle d " +
                        "ON v.codiHoraDeta = d.codiHoraDeta " +
                        "WHERE v.codiHora = ? AND v.anulTurn = 0";

        List<Map<String, Object>> detalles = sigoldJdbc.queryForList(sql, codiHora);
        if (detalles.isEmpty()) {
            return detalles;
        }

        // Reunir códigos sin duplicados: modificación, o creación si no fue editado.
        java.util.Set<Integer> codigos = new java.util.LinkedHashSet<>();
        for (Map<String, Object> detalle : detalles) {
            Object codigo = detalle.get("usuarioModificacionAuditoria");
            if (codigo == null || codigo.toString().trim().isEmpty()) {
                codigo = detalle.get("usuarioCreacionAuditoria");
            }
            if (codigo != null && !codigo.toString().trim().isEmpty()) {
                try {
                    codigos.add(Integer.valueOf(codigo.toString().trim()));
                } catch (NumberFormatException ex) {
                    // Conservar el identificador original cuando no sea numérico.
                }
            }
        }

        // Una sola consulta a LOLFAR_REDNORTE_PRO para todos los usuarios.
        Map<Integer, String> nombres = new java.util.HashMap<>();
        if (!codigos.isEmpty()) {
            String placeholders = String.join(",",
                    java.util.Collections.nCopies(codigos.size(), "?"));
            String sqlUsuarios = "SELECT usecod, usenam FROM dbo.usuarios " +
                    "WHERE usecod IN (" + placeholders + ")";

            List<Map<String, Object>> usuarios = lolfarJdbc.queryForList(
                    sqlUsuarios, codigos.toArray());

            for (Map<String, Object> usuario : usuarios) {
                Number codigo = (Number) usuario.get("usecod");
                Object nombre = usuario.get("usenam");
                if (codigo != null && nombre != null &&
                        !nombre.toString().trim().isEmpty()) {
                    String nombreCompleto = nombre.toString().trim();
                    // Quitar únicamente el sufijo de sede (ej. " - BARTOLITO").
                    String nombreApellido = nombreCompleto.split("\\s+-\\s+", 2)[0].trim();
                    nombres.put(codigo.intValue(), nombreApellido);
                }
            }
        }

        // El HTML recibe 'ultimoUsuario' con el nombre real por cada turno.
        for (Map<String, Object> detalle : detalles) {
            Object codigo = detalle.get("usuarioModificacionAuditoria");
            if (codigo == null || codigo.toString().trim().isEmpty()) {
                codigo = detalle.get("usuarioCreacionAuditoria");
            }

            String ultimoUsuario = "Sin usuario registrado";
            if (codigo != null && !codigo.toString().trim().isEmpty()) {
                String codigoTexto = codigo.toString().trim();
                ultimoUsuario = codigoTexto;
                try {
                    ultimoUsuario = nombres.getOrDefault(
                            Integer.valueOf(codigoTexto), codigoTexto);
                } catch (NumberFormatException ex) {
                    // No atribuir nombres a códigos que no se pudieron resolver.
                }
            }
            detalle.put("ultimoUsuario", ultimoUsuario);
        }

        return detalles;
    }

    public int agregarHorarioDetalle(Integer codiHora, Integer codiTurn, Integer anulTurn, Integer usuacrea) {
        String sql = "EXEC sp_bart_rrhh_horario_detalle_agregar ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiHora, codiTurn, anulTurn, usuacrea);
    }

    public int editarHorarioDetalle(Integer codiHoraDeta,
                                    Integer codiHora,
                                    Integer codiTurn,
                                    Integer anulTurn,
                                    Integer usuamodi) {
        String sql = "EXEC sp_bart_rrhh_horario_detalle_editar ?, ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiHoraDeta, codiHora, codiTurn, anulTurn, usuamodi);
    }

    /*====================== SECCIÓN DE AJUSTE DE PROGRAMACION  ======================*/

    public int ajusteCancelacion(Integer codiGrup,String fechProg,Integer codiServ,Integer codiPers,Integer usuario, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_ajuste_cancelar_turno ?, ?, ?, ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql,Integer.class,codiGrup,fechProg,codiServ,codiPers,usuario, usecodAUXRH);
        // return 1 cancelo , 0 no cancelo
    }
    public int ajusteIntercambio(Integer codiGrup,String fechProg,Integer codiServA,Integer persA,Integer codiServB, Integer persB,Integer usuario, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_ajuste_intercambio ?, ?, ?, ?, ?, ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql, Integer.class,codiGrup, fechProg, codiServA, persA,  codiServB,persB, usuario, usecodAUXRH);

        // return 1 INTERCAMBIO, -1 NO EXISTE PROGRAMACION, -2 TIENEN EL MISMO TURNO , 0 NO INTERCAMBIO
    }

    public int ajusteReemplazo(Integer codiGrup,String fechProg,Integer codiServ,Integer persSale,Integer persEntra,Integer usuario, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_ajuste_reemplazo ?, ?, ?, ?, ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql,Integer.class,codiGrup,fechProg,codiServ,persSale,persEntra,usuario, usecodAUXRH);

        // return 1 = REEMPLAZO OK,return -1 = TRABAJADOR YA PERTENECE A OTRO GRUPO EN EL MES, return 0 = NO SE PUDO REALIZAR EL REEMPLAZO
    }

    public int ajusteCambioHorario(Integer codiGrup,String fechProg,Integer codiServ,Integer codiPers,Integer codiHoraNueva,Integer usuario, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_ajuste_cambio_horario ?, ?, ?, ?, ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql,Integer.class,codiGrup,fechProg,codiServ,codiPers,codiHoraNueva,usuario, usecodAUXRH);

        // return 1 = CAMBIO DE HORARIO OK
        // return 0 = NO SE REALIZÓ EL CAMBIO (mismo turno o no existe programación)
    }
    public int ajusteCambioServicio(Integer codiGrup,String fechProg,Integer codiServBase,Integer codiPersBase,Integer codiHoraBase,Integer codiServNuevo,Integer usuario, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_ajuste_cambiar_servicio ?, ?, ?, ?, ?, ?, ?, @usecodAUXRH=?";

        return sigoldJdbc.queryForObject(sql,Integer.class,codiGrup,fechProg,codiServBase,codiPersBase,codiHoraBase,codiServNuevo,usuario, usecodAUXRH);

        // return 1 = CAMBIO DE SERVICIO OK
        // return 0 = NO SE REALIZÓ EL CAMBIO
    }

    public List<Map<String, Object>> listarAjustesHorarioPorPersonalYServicio(Integer codiPersBase, Integer codiServ, String fechProg, Integer usecodAUXRH, Integer codiGrup) {

        String sql = "EXEC sp_bart_rrhh_horario_programacion_ajuste_listar ?, ?, ?, @usecodAUXRH=?, @codiGrup=?";

        return sigoldJdbc.queryForList(sql, codiPersBase, codiServ, fechProg, usecodAUXRH, codiGrup);
    }




    /*====================== SECCIÓN PROGRAMACIÓN MENSUAL ======================*/

    public List<Map<String, Object>> listarProgramacionMensual(String fechaInicio, String fechaFin , int codiGrup, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion ?, ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForList(sql, fechaInicio, fechaFin, codiGrup, usecodAUXRH);
    }

    public List<Map<String, Object>> seleccionarProgramacionPorPersona(Integer codiPersona, String fechaInicio, String fechaFin, Integer codiServ, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_seleccionar ?, ?, ?,?, @usecodAUXRH=? ";
        return sigoldJdbc.queryForList(sql, codiPersona, fechaInicio, fechaFin, codiServ, usecodAUXRH);
    }

    public int agregarProgramacion(Integer codiPers,
                                   String periodo,
                                   int codiGrup,
                                   Integer codiServ,
                                   Integer usecodAUXRH) {

        String sql = "EXEC dbo.sp_bart_rrhh_horario_programacion_agregar ?, ?, ?, ?, @usecodAUXRH=?";

        return sigoldJdbc.queryForObject(
                sql,
                Integer.class,
                codiPers,
                periodo,
                codiGrup,
                codiServ,
                usecodAUXRH
        );
    }


    public int eliminarProgramacion(Integer codiPers, String periodo, int codiGrup, int codiServ, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_eliminar ?, ?, ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql, Integer.class, codiPers, periodo, codiGrup, codiServ, usecodAUXRH);
    }

    public int modificarProgramacion(Integer nuevoCodiHora, Integer codiPers, String fechProg, int codiGrup, int codiServ, Integer usecodAUXRH) {
        // Agregamos el cuarto parámetro al SQL
        String sql = "EXEC sp_bart_rrhh_horario_programacion_modificar ?, ?, ?, ?, ?, @usecodAUXRH=?";

        return sigoldJdbc.queryForObject(sql, Integer.class, nuevoCodiHora, codiPers, fechProg, codiGrup, codiServ, usecodAUXRH);
    }

    public List<Map<String, Object>> listarPersonarPorMesYDepartamento(
            Integer codiDepa,
            String codiMes) {

        String sql = "EXEC sp_bart_rrhh_persona_mes_departamento_listar ?, ?";
        return sigoldJdbc.queryForList(sql, codiDepa, codiMes);
    }

    public int eliminarProgramaciondia(Integer codiPers, String fechProg) {
        String sql = "EXEC sp_bart_rrhh_asis_programacion_eliminar_dia ?, ?";
        return sigoldJdbc.update(sql, codiPers, fechProg);
    }

    public int eliminarProgramaciondia(Integer codiPers, String fechProg,
                                       Integer codiGrup, Integer codiServ, Integer usecodAUXRH) {
        if (usecodAUXRH == null) return eliminarProgramaciondia(codiPers, fechProg);
        return sigoldJdbc.queryForObject(
                "EXEC dbo.sp_bart_rrhh_asis_programacion_eliminar_dia ?, ?, @codiGrup=?, @codiServ=?, @usecodAUXRH=?",
                Integer.class, codiPers, fechProg, codiGrup, codiServ, usecodAUXRH);
    }

    public int cerrarProgramacion(Integer codiProg, Integer usuaCerr, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_asis_programacion_cerrar ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql, Integer.class, codiProg, usuaCerr, usecodAUXRH);
    }

    public int aperturarProgramacion(Integer codiProg, Integer usuaCerr, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_asis_programacion_aperturar ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql, Integer.class, codiProg, usuaCerr, usecodAUXRH);
    }

    public int guardar2fa(Integer usuario, String secret) {
        String sql = "EXEC sp_bart_rrhh_2fa_guardar ?, ?";
        return sigoldJdbc.update(sql, usuario, secret);
    }

    public String obtenerSecret(Integer usuario) {

        String sql = "EXEC sp_bart_rrhh_2fa_obtener ?";

        List<String> lista = sigoldJdbc.queryForList(sql, String.class, usuario);

        return lista.isEmpty() ? null : lista.get(0);
    }


    public int validaSolapaProgramacion(Integer codiTrab, String fecha, Integer codiTurno, Integer codiServ, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_validar_solape ?, ?, ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql, Integer.class, codiTrab, fecha, codiTurno, codiServ, usecodAUXRH);
    }

    public List<Map<String, Object>> listarCabecera(String codiMes, Boolean soloActivos, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_asis_programacion_cabecera_listar ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForList(sql, codiMes, soloActivos, usecodAUXRH);
    }

    public List<Map<String, Object>> listarServiciosPorGrupo(Integer codiGrup, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_asis_programacion_servicios_por_grupo ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForList(sql, codiGrup, usecodAUXRH);
    }

    public int agregarCabecera(String codiMes, String listaServ, Integer usuaCrea, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_asis_programacion_cabecera_agregar ?, ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql, Integer.class, codiMes, listaServ, usuaCrea, usecodAUXRH);
    }

    public int eliminarCabecera(Integer codiProg, Integer usuaModi, Integer usecodAUXRH) {
        String sql = "EXEC sp_bart_rrhh_asis_programacion_cabecera_eliminar ?, ?, @usecodAUXRH=?";
        return sigoldJdbc.queryForObject(sql, Integer.class, codiProg, usuaModi, usecodAUXRH);
    }



    /// ==========================================================================

    // 1. LISTAR TODOS: sp_bart_rrhh_horario_personal_listar
    public List<Map<String, Object>> listarPersonal() {
        String sql = "EXEC sp_bart_rrhh_personal_listar";
        return sigoldJdbc.queryForList(sql);
    }


    // 2. SELECCIONAR UNO: sp_bart_rrhh_horario_personal_seleccionar
    public List<Map<String, Object>> seleccionarPersonal(Integer id) {
        String sql = "EXEC sp_bart_rrhh_personal_seleccionar ?";
        return sigoldJdbc.queryForList(sql, id);
    }

    /*====================== SECCIÓN REPORTES DE ASISTENCIA ======================*/
    // 0. MARCACIONES DIARIAS (Puede ser un empleado o todos)

    // HISTORIAL: crea una variable TVP SQL y la llena con parámetros JDBC seguros.
    // Se ejecuta en una única conexión; no necesita OPENJSON ni cambiar compatibilidad 100.
    public Map<String, Object> guardarHistorialValidacion(
            int codiGrup, int codiPers, String fechProg,
            List<Map<String, Object>> filas, Integer usuavalida) {
        if (filas == null || filas.isEmpty())
            throw new IllegalArgumentException("No hay filas para guardar.");
        String columnas = "codiGrup,codiServ,codiPers,nombre,fechProg,nro_turno,codiHora,"
                + "ingr_prog,sald_prog,tipoTurn,total_turnos,total_marcaciones,"
                + "marcaciones_esperadas,diferencia,estado,origenHorario,codiHoraextr";
        String placeholders = String.join(",", java.util.Collections.nCopies(17, "?"));
        StringBuilder sql = new StringBuilder(
                "SET NOCOUNT ON; DECLARE @filas dbo.TVP_RRHH_AsistenciasValidadas; ");
        java.util.List<Object> parametros = new java.util.ArrayList<>();
        for (Map<String, Object> f : filas) {
            sql.append("INSERT INTO @filas (").append(columnas).append(") VALUES (")
                    .append(placeholders).append("); ");
            String[] claves = {"codiGrup","codiServ","codiPers","nombre","fechProg",
                    "nro_turno","codiHora","ingr_prog","sald_prog","tipoTurn",
                    "total_turnos","total_marcaciones","marcaciones_esperadas","diferencia",
                    "estado","origenHorario","codiHoraextr"};
            for (String clave : claves) {
                Object valor = f.get(clave);
                if (valor != null && clave.equals("fechProg"))
                    valor = java.sql.Date.valueOf(valor.toString().substring(0,10));
                if (valor != null && (clave.equals("ingr_prog") || clave.equals("sald_prog")))
                    valor = java.sql.Time.valueOf(valor.toString().substring(0,8));
                parametros.add(valor);
            }
        }
        sql.append("EXEC dbo.sp_bart_rrhh_programacion_validadas_guardar ")
                .append("@codiGrup=?, @codiPers=?, @fechProg=?, @filas=@filas, @usuavalida=?;");
        parametros.add(codiGrup);
        parametros.add(codiPers);
        parametros.add(java.sql.Date.valueOf(fechProg));
        parametros.add(usuavalida);
        return sigoldJdbc.queryForMap(sql.toString(), parametros.toArray());
    }

    public List<Map<String, Object>> validacionMarcacionesVsTurnos(
            int codiGrup,
            String fecha_ini,
            String fecha_fin) {

        String sql = "EXEC dbo.sp_bart_rrhh_validacion_marcaciones_vs_turnos @codiGrup=?, @fecha_ini=?, @fecha_fin=?, @usuario=?";

        return sigoldJdbc.queryForList(sql, codiGrup, fecha_ini, fecha_fin, actorPermisoSesion());
    }

    public List<Map<String, Object>> marcacionesDiarias(
            int codiGrup,
            String fecha_ini,
            String fecha_fin,
            int reprocesar) {

        String sql = "EXEC dbo.sp_bart_rrhh_marcaciones_diaria "
                + "@codiGrup=?, "
                + "@fecha_ini=?, "
                + "@fecha_fin=?, "
                + "@reprocesar=?, "
                + "@usuario=?, "
                + "@incluirPermanenciaReal=1";

        return sigoldJdbc.queryForList(
                sql,
                codiGrup,
                fecha_ini,
                fecha_fin,
                reprocesar,
                actorPermisoSesion()
        );
    }
    public List<Map<String, Object>> marcacionesDiariasXMes( int codiGrup, String fecha_ini, String fecha_fin, int reprocesar) {
        // EXEC sp_bart_rrhh_asis_asistencia_diaria '2025-12-01', 123
        String sql = "EXEC sp_bart_rrhh_marcaciones_diaria_x_mes ?, ?, ?, ?";
        return sigoldJdbc.queryForList(sql, codiGrup, fecha_ini, fecha_fin, reprocesar);
    }
    public int reprocesarMarcacionPorTurno(Integer codiPers,String fechProg,Integer codiTurn) {
        String sql = "EXEC sp_bart_rrhh_marcacion_reproceso_base_x_turno ?, ?, ?";
        return sigoldJdbc.update(sql,codiPers,fechProg,codiTurn);
    }


    // 1. REPORTE MENSUAL (Columnas dinámicas)
    public List<Map<String, Object>> reporteAsistenciaMensual(String fechaInicio, String fechaFin, int codiServ) {
        // EXEC sp_bart_rrhh_asis_asistencia_mensual '2025-12-01','2025-12-31'
        String sql = "EXEC sp_bart_rrhh_asis_asistencia_mensual ?, ?, ?";

        // JdbcTemplate mapeará las columnas de fechas (2025-12-01, etc.) automáticamente al Map
        return sigoldJdbc.queryForList(sql, fechaInicio, fechaFin, codiServ);
    }

    // 2. REPORTE DIARIO (Puede ser un empleado o todos)
    public List<Map<String, Object>> reporteAsistenciaDiaria(String fecha, Integer idEmpleado) {
        // EXEC sp_bart_rrhh_asis_asistencia_diaria '2025-12-01', 123
        String sql = "EXEC sp_bart_rrhh_asis_asistencia_diaria ?, ?";

        return sigoldJdbc.queryForList(sql, fecha, idEmpleado);
    }

    // 3. REPORTE MARCACIONES (Puede ser un empleado o todos)
    public List<Map<String, Object>> reporteMarcacionesDiaria(String fecha, Integer idEmpleado) {
        // EXEC sp_bart_rrhh_asis_asistencia_diaria '2025-12-01', 123
        String sql = "EXEC [sp_bart_rrhh_asis_marcaciones] ?, ?";

        return sigoldJdbc.queryForList(sql,  idEmpleado,fecha);
    }

    //4.

    public List<Map<String, Object>> reporteResumenDiarioServicio(
            String fecha,
            Integer codiServ
    ) {
        // EXEC sp_bart_rrhh_asis_resumen_diario_servicio '2025-12-01','2025-12-31',10
        String sql = "EXEC sp_bart_rrhh_horario_tareo ?, ?,?";

        return sigoldJdbc.queryForList(sql, fecha,fecha,  codiServ);
    }

    public int modificarMarcaciones(Integer codiPers,String fechProg,int codiServ,int codiTurn,
                                    String hora, String tipo, int codiTipoObsv,int codiUsua) {
        String sql = "EXEC sp_bart_rrhh_asistencia_diaria_actualizar_marcacion ?, ?, ?, ?, ?, ?, ?, ?";

        Object horaParam = null;

        if (!"I".equals(tipo) && hora != null && !hora.isBlank()) {
            // Si viene HH:mm, completar segundos
            if (hora.length() == 5) { // ej: 08:30
                hora = hora + ":00";
            }
            horaParam = java.sql.Time.valueOf(hora);
        }


        try {
            return sigoldJdbc.queryForObject(sql, Integer.class, codiPers, java.sql.Date.valueOf(fechProg), codiServ, codiTurn,
                    horaParam, tipo, codiTipoObsv, codiUsua);
        } catch (Exception e) {
            return -1;
        }
    }

    public List<Map<String, Object>> listarProgramacionHorarioFarmacia(Integer siscod) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_farmacia ?";
        return sigoldJdbc.queryForList(sql, siscod);
    }

    public List<Map<String, Object>> listarCabeceraFarmacia(Integer siscod) {
        String sql = "EXEC sp_bart_rrhh_listar_cabecera_farmacia ?";
        return sigoldJdbc.queryForList(sql, siscod);
    }

    /*====================== SECCIÓN PROGRAMACION DE ACTIVIDADES  ======================*/

    public List<Map<String, Object>> listarPersonalActividades(Integer codiGrup, String fecha) {
        String sql = "EXEC dbo.sp_bart_rrhh_horario_programacion_actividad_listar_personal ?, ?";
        return sigoldJdbc.queryForList(sql, codiGrup, fecha);
    }

    public int agregarProgramacionActividad(Integer codiGrup,
                                            String fechProg,
                                            Integer codiPers,
                                            Integer usuaCrea) {

        String sql = "EXEC dbo.sp_bart_rrhh_horario_programacion_actividad_agregar ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(
                sql,
                Integer.class,
                codiGrup,
                java.sql.Date.valueOf(fechProg),
                codiPers,
                usuaCrea
        );
    }

    public int eliminarProgramacionActividad(Integer codiGrup,String fechProg,Integer codiPers) {
        String sql = "EXEC sp_bart_rrhh_horario_programacion_actividad_eliminar ?, ?, ?";
        return sigoldJdbc.queryForObject(sql,Integer.class,codiGrup,fechProg,codiPers);
    }

    public int modificarProgramacionActividad(Integer codiGrup,Integer codiPers,String fechProg,Integer hora,Integer codiServicio,Integer usuaModi) {

        String sql = "EXEC sp_bart_rrhh_horario_programacion_actividad_modificar ?, ?, ?, ?, ?, ?";

        return sigoldJdbc.update(sql,codiGrup,codiPers,fechProg,hora,codiServicio,usuaModi);
    }

    public List<Map<String, Object>> listarProgramacionActividadHoras(Integer codiGrup, String fecha) {

        String sql = "SELECT * " +
                "FROM vw_bart_rrhh_asis_programacion_actividad_horas " +
                "WHERE codiGrup = ? " +
                "AND fechProg = ?";

        return sigoldJdbc.queryForList(sql, codiGrup, fecha);
    }

    /*====================== SECCIÓN AJUSTE DE MARCACION  ======================*/

    public int agregarMarcacionAjuste(Integer idMarcacion,Integer empId,String fecha,String horaAjustada,Integer punchState,String motivo,Integer usuaCrea) {
        String sql = "EXEC dbo.sp_rrhh_marcaciones_ajuste_agregar ?, ?, ?, ?, ?, ?, ?";
        return sigoldJdbc.queryForObject(sql,Integer.class,idMarcacion,empId,java.sql.Date.valueOf(fecha),java.sql.Time.valueOf(horaAjustada),punchState,motivo,usuaCrea);
    }

    // AGREGAR MARCACIÓN
    public int agregarMarcacion(Integer empId, String fecha, String hora, int tipomarc,String usuacrea) {
        String sql = "EXEC sp_bart_rrhh_marcaciones_agregar ?, ?, ?,  ?, ?, ?";
        return sigoldJdbc.queryForObject(sql, Integer.class, empId, fecha, hora, 0, tipomarc, usuacrea);
    }
    public int modificarMarcacion(Integer id,  int tipomarc,String usuacrea) {
        String sql = "EXEC sp_bart_rrhh_marcaciones_modificar ?, ?, ?";
        return sigoldJdbc.queryForObject(sql, Integer.class,id, tipomarc, usuacrea);
    }

    // ELIMINAR MARCACIÓN (ANULAR)
    public int eliminarMarcacion(Integer idMarcacion) {
        String sql = "EXEC sp_bart_rrhh_asis_marcacion_eliminar ?";
        return sigoldJdbc.queryForObject(sql, Integer.class, idMarcacion);
    }

    public int agregarMarcacionFalta(Integer codiGrup,String fechProg,Integer codiServ,Integer codiPers,String codiHora,Integer usuacrea,String tipoFalta,String glosa ) {
        String sql = "EXEC sp_bart_rrhh_marcaciones_falta_registrar ?, ?, ?, ?, ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(sql,Integer.class,codiGrup,fechProg,codiServ,codiPers,codiHora,usuacrea,tipoFalta,glosa);
    }
    public Map<String, Object> registrarOActualizarFalta(
            Integer codiGrup,
            String fechProg,
            Integer codiServ,
            Integer codiPers,
            String codiHora,
            Integer usuacrea,
            String tipoFalta,
            String glosa,
            Integer aux,
            boolean confirmarReemplazo,
            String horaAnteriorEsperada,
            String fechaFaltaEsperada) {

        String sql =
                "EXEC dbo.sp_bart_rrhh_marcaciones_falta_registrar " +
                        "@codiGrup=?, " +
                        "@fechProg=?, " +
                        "@codiServ=?, " +
                        "@codiPers=?, " +
                        "@codiHora=?, " +
                        "@usuacrea=?, " +
                        "@tipoFalta=?, " +
                        "@glosa=?, " +
                        "@usecodAUXRH=?, " +
                        "@confirmarReemplazo=?, " +
                        "@horaAnteriorEsperada=?, " +
                        "@fechaFaltaEsperada=?";

        return sigoldJdbc.queryForMap(
                sql,
                codiGrup,
                java.sql.Date.valueOf(fechProg),
                codiServ,
                codiPers,
                codiHora,
                usuacrea,
                tipoFalta,
                glosa,
                aux,
                confirmarReemplazo ? 1 : 0,
                horaAnteriorEsperada,
                fechaFaltaEsperada
        );
    }

    public int eliminarMarcacionFalta(Integer codiGrup,
                                      String fechProg,
                                      Integer codiServ,
                                      Integer codiPers) {

        String sql = "EXEC sp_bart_rrhh_marcaciones_falta_eliminar ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(
                sql,
                Integer.class,
                codiGrup,
                fechProg,
                codiServ,
                codiPers
        );
    }

    public List<Map<String, Object>> obtenerMarcacionesReporte(String fechaInicio, String fechaFin) {
        String sql = "EXEC sp_bart_rrhh_marcaciones_reporte ?, ?";
        return sigoldJdbc.queryForList(sql, fechaInicio, fechaFin);
    }

    public List<Map<String, Object>> listarPersonalExtraordinario(
            Integer codiDepa) {

        String sql = "EXEC dbo.sp_bart_rrhh_horario_extraordinario_personal_listar ?";

        return sigoldJdbc.queryForList(sql, codiDepa);
    }

    /*====================== HORARIOS EXTRAORDINARIOS ======================*/

    public List<Map<String, Object>> listarHorariosExtraordinarios(
            Integer codiPers, java.time.LocalDate fecha, boolean incluirAnulados) {
        String sql = "EXEC dbo.sp_bar_rrhh_horario_extraordinario_listar ?, ?, ?";
        return sigoldJdbc.queryForList(sql, codiPers,
                fecha == null ? null : java.sql.Date.valueOf(fecha), incluirAnulados);
    }

    public Map<String, Object> guardarHorarioExtraordinario(
            Integer codiDepa, Integer codiServ, Integer codiPers,
            java.time.LocalDate fecha, java.time.LocalTime entrada,
            java.time.LocalTime salida, Integer usuario) {
        String sql = "EXEC dbo.sp_bar_rrhh_horario_extraordinario_guardar ?, ?, ?, ?, ?, ?, ?";
        return sigoldJdbc.queryForMap(sql, codiDepa, codiServ, codiPers,
                java.sql.Date.valueOf(fecha), java.sql.Time.valueOf(entrada),
                java.sql.Time.valueOf(salida), usuario);
    }

    public Map<String, Object> editarHorarioExtraordinario(
            Integer id, Integer codiDepa, Integer codiServ, Integer codiPers,
            java.time.LocalDate fecha, java.time.LocalTime entrada,
            java.time.LocalTime salida, Integer usuario) {
        String sql = "EXEC dbo.sp_bar_rrhh_horario_extraordinario_editar ?, ?, ?, ?, ?, ?, ?, ?";
        return sigoldJdbc.queryForMap(sql, id, codiDepa, codiServ, codiPers,
                java.sql.Date.valueOf(fecha), java.sql.Time.valueOf(entrada),
                java.sql.Time.valueOf(salida), usuario);
    }

    public Map<String, Object> anularHorarioExtraordinario(Integer id, Integer usuario) {
        String sql = "EXEC dbo.sp_bar_rrhh_horario_extraordinario_anular ?, ?";
        return sigoldJdbc.queryForMap(sql, id, usuario);
    }




    public List<Map<String, Object>> listarProgramacionDiaExtraordinario(
            String fecha, Integer codiServ) {

        String sql = "EXEC dbo.sp_bar_rrhh_horario_extraordinario_programacion_dia "
                + "@fecha = ?, @codiServ = ?";

        return sigoldJdbc.queryForList(
                sql,
                java.sql.Date.valueOf(fecha),
                codiServ
        );
    }

    public Map<String, Object> guardarAsistenciaProcesada(
            Map<String, Object> datos) {

        String sql =
                "EXEC dbo.sp_bart_rrhh_asistencia_procesada_guardar " +
                        "@codiGrup = ?, " +
                        "@fechProg = ?, " +
                        "@codiPers = ?, " +
                        "@codiServ = ?, " +
                        "@codiHora = ?, " +
                        "@codiHoraDeta = ?, " +
                        "@codiTurn = ?, " +
                        "@ingrReal = ?, " +
                        "@saldReal = ?, " +
                        "@totalMarcaciones = ?, " +
                        "@esFeriado = ?, " +
                        "@requiereAjuste = ?, " +
                        "@descResultado = ?, " +
                        "@minutosTardanza = ?, " +
                        "@minutosSalidaAntes = ?, " +
                        "@minutosADescontar = ?, " +
                        "@aprobarAntes = ?, " +
                        "@aprobarDespues = ?, " +
                        "@usuaCrea = ?";

        return sigoldJdbc.queryForMap(
                sql,
                datos.get("codiGrup"),
                datos.get("fechProg"),
                datos.get("codiPers"),
                datos.get("codiServ"),
                datos.get("codiHora"),
                datos.get("codiHoraDeta"),
                datos.get("codiTurn"),
                datos.get("ingrReal"),
                datos.get("saldReal"),
                datos.get("totalMarcaciones"),
                datos.get("esFeriado"),
                datos.get("requiereAjuste"),
                datos.get("descResultado"),
                datos.get("minutosTardanza"),
                datos.get("minutosSalidaAntes"),
                datos.get("minutosADescontar"),
                datos.get("aprobarAntes"),
                datos.get("aprobarDespues"),
                datos.get("usuaCrea")
        );
    }


    public Map<String, Object> obtenerDatosComplementariosAsistencia(
            Integer codiPers,
            String fechProg,
            Integer codiHora,
            Integer codiTurn) {

        String sql =
                "SELECT " +
                        "    HD.codiHoraDeta, " +
                        "    (SELECT COUNT(*) " +
                        "     FROM dbo.bart_rrhh_marcaciones M " +
                        "     WHERE M.emp_id = ? " +
                        "       AND M.fecha = ? " +
                        "       AND ISNULL(M.anulmarc, 0) = 0 " +
                        "    ) AS totalMarcaciones " +
                        "FROM dbo.bart_rrhh_asis_horario_detalle HD " +
                        "WHERE HD.codiHora = ? " +
                        "  AND HD.codiTurn = ? " +
                        "  AND HD.anulTurn = 0";

        List<Map<String, Object>> resultados =
                sigoldJdbc.queryForList(
                        sql,
                        codiPers,
                        fechProg,
                        codiHora,
                        codiTurn
                );

        if (resultados.size() != 1) {
            return java.util.Collections.emptyMap();
        }

        return resultados.get(0);
    }

    public Integer obtenerPermisoAUXRH(String username) {
        List<Map<String, Object>> usuarios = lolfarJdbc.queryForList(
                "SELECT usecod, grucod FROM dbo.usuarios WHERE UPPER(LTRIM(RTRIM(useusr))) = UPPER(?) AND estado = 'S'", username);
        if (usuarios.size() != 1 || usuarios.get(0).get("grucod") == null || usuarios.get(0).get("usecod") == null) {
            throw new IllegalStateException("No se pudo identificar el usuario activo y su grupo.");
        }
        Map<String, Object> usuario = usuarios.get(0);
        return "AUXRH".equalsIgnoreCase(usuario.get("grucod").toString().trim())
                ? ((Number) usuario.get("usecod")).intValue() : null;
    }

    public Integer obtenerCodigoUsuarioAutenticado(String username) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El usuario autenticado es obligatorio."
            );
        }

        String sql =
                "SELECT usecod " +
                        "FROM dbo.usuarios " +
                        "WHERE UPPER(LTRIM(RTRIM(useusr))) = UPPER(?) " +
                        "AND estado = 'S'";

        List<Integer> usuarios = lolfarJdbc.queryForList(
                sql,
                Integer.class,
                username.trim()
        );

        if (usuarios.size() != 1) {
            throw new IllegalStateException(
                    "No se encontró un usuario activo y único para: "
                            + username
            );
        }

        return usuarios.get(0);
    }


    /* ========== ASISTENCIA PROCESADA ========== */

    public List<Map<String, Object>> obtenerAsistenciaProcesada(
            int codiGrup, String fechProc) {

        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_asistencia_procesada_obtener ?, ?",
                codiGrup, fechProc
        );
    }

    public Map<String, Object> inicializarAsistenciaProcesada(
            int codiMes, String EmpresaId, int codiDepa,
            int codiGrup, String fechProc, int usuaProc) {

        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_asistencia_procesada_inicializar ?, ?, ?, ?, ?, ?",
                codiMes, EmpresaId, codiDepa, codiGrup, fechProc, usuaProc
        );
    }

    public Map<String, Object> guardarAprobacionAsistencia(
            int codiAsisProcDeta, boolean aproboAntes,
            boolean aproboDespues, int usuaAprob) {

        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_asistencia_procesada_aprobacion_guardar ?, ?, ?, ?",
                codiAsisProcDeta, aproboAntes, aproboDespues, usuaAprob
        );
    }

    public Map<String, Object> finalizarAsistenciaProcesada(
            int codiAsisProc, int usuaProc) {

        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_asistencia_procesada_finalizar ?, ?",
                codiAsisProc, usuaProc
        );
    }


    public List<Map<String, Object>> listarHorariosDepartamento(Integer codiDepa) {
        String sql = "EXEC dbo.sp_bart_rrhh_departamento_horario_listar ?";
        return sigoldJdbc.queryForList(sql, codiDepa);
    }

    public List<Map<String, Object>> listarHorariosPermitidosDepartamento(
            Integer codiDepa) {

        String sql =
                "EXEC dbo.sp_bart_rrhh_departamento_horarios_permitidos ?";

        return sigoldJdbc.queryForList(sql, codiDepa);
    }


    // Lectura exclusiva de un procesamiento cerrado: no altera ningún SP existente.
    public List<Map<String, Object>> exportarDetalleAsistencia(int codiAsisProc) {
        String sql = "SELECT d.* FROM dbo.bart_rrhh_asistencia_procesada_detalle d "
                + "INNER JOIN dbo.bart_rrhh_asistencia_procesada_cabecera c "
                + "ON c.codiAsisProc = d.codiAsisProc "
                + "WHERE c.codiAsisProc = ? AND c.estadoProc = 'C' "
                + "ORDER BY d.codiAsisProcDeta";
        return sigoldJdbc.queryForList(sql, codiAsisProc);
    }


    // Consolida exclusivamente cuando el SP valida el grupo y fecha completos.
    public Map<String, Object> consolidarProgramacion(int codiGrup, String fechProg, Integer usuavalida) {
        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_programacion_validadas_consolidar ?, ?, ?",
                codiGrup, java.sql.Date.valueOf(fechProg), usuavalida);
    }

    // NUEVO: Consultar consolidado individual de asistencia
    public List<Map<String, Object>> listarConsolidadoAsistencia(
            int codiAsisProc) {

        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_asistencia_consolidado_listar ?, ?",
                codiAsisProc,
                1
        );
    }

    public List<Map<String, Object>> exportarProgramacionIntegral(
            int codiAsisProc) {

        String sql =
                "SELECT V.* " +
                        "FROM dbo.bart_rrhh_programacion_validadas V " +
                        "INNER JOIN dbo.bart_rrhh_asistencia_procesada_detalle D " +
                        "ON V.codiAsisVali = D.codiProgVali " +
                        "INNER JOIN dbo.bart_rrhh_asistencia_procesada_cabecera C " +
                        "ON C.codiAsisProc = D.codiAsisProc " +
                        "WHERE C.codiAsisProc = ? " +
                        "AND C.estadoProc = 'C' " +
                        "ORDER BY V.codiAsisVali";

        return sigoldJdbc.queryForList(sql, codiAsisProc);
    }

    // Una llamada JDBC; la transacción completa está en SQL Server.
    // filasConsultadas y decisiones son cadenas XML, no JSON.
    public Map<String, Object> guardarGeneralAtomico(int codiMes, String EmpresaId,
                                                     int codiDepa, int codiGrup, String fechProc, int usuaProc,
                                                     String filasConsultadas, String decisiones) {
        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_asistencia_procesada_guardar_general ?, ?, ?, ?, ?, ?, ?, ?",
                codiMes, EmpresaId, codiDepa, codiGrup, java.sql.Date.valueOf(fechProc),
                usuaProc, filasConsultadas, decisiones);
    }


    // Nuevo modelo: tratamiento individual por turno, en el mismo guardado general.
    public Map<String, Object> guardarGeneralAtomico(int codiMes, String EmpresaId,
                                                     int codiDepa, int codiGrup, String fechProc, int usuaProc,
                                                     String filasConsultadas, String decisiones,
                                                     boolean tratamientoPorTurno, String tratamientosXml) {
        if (!tratamientoPorTurno) {
            return guardarGeneralAtomico(codiMes, EmpresaId, codiDepa, codiGrup,
                    fechProc, usuaProc, filasConsultadas, decisiones);
        }
        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_asistencia_procesada_guardar_general ?, ?, ?, ?, ?, ?, ?, ?, ?, ?",
                codiMes, EmpresaId, codiDepa, codiGrup, java.sql.Date.valueOf(fechProc),
                usuaProc, filasConsultadas, decisiones, tratamientoPorTurno, tratamientosXml);
    }

    public List<Map<String, Object>> obtenerTratamientosAsistencia(int codiAsisProc) {
        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_asistencia_tratamiento_obtener ?", codiAsisProc);
    }

    public Map<String, Object> guardarTratamientosAsistencia(int codiAsisProc,
                                                             int usuaRegi, String capturaXml, String tratamientosXml) {
        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_asistencia_tratamiento_guardar ?, ?, ?, ?",
                codiAsisProc, usuaRegi, capturaXml, tratamientosXml);
    }


    // Consulta del saldo ACTUAL por persona. No inserta ni modifica registros.
    public List<Map<String, Object>> obtenerSaldosBolsaAsistencia(int codiAsisProc) {
        String sql =
                "SELECT p.codiPers AS id, " +
                        "CONVERT(VARCHAR(30), ISNULL(b.saldo, CONVERT(BIGINT, 0))) AS saldoBolsaHoras " +
                        "FROM (SELECT DISTINCT d.codiPers " +
                        "      FROM dbo.bart_rrhh_asistencia_procesada_detalle d " +
                        "      INNER JOIN dbo.bart_rrhh_asistencia_procesada_cabecera c " +
                        "        ON c.codiAsisProc = d.codiAsisProc " +
                        "      WHERE c.codiAsisProc = ? AND c.estadoProc = 'C') p " +
                        "OUTER APPLY (SELECT TOP (1) h.saldo FROM dbo.bart_rrhh_bolsaHoras h " +
                        "             WHERE h.codiPers = p.codiPers ORDER BY h.codiBolsHora DESC) b " +
                        "ORDER BY p.codiPers";
        return sigoldJdbc.queryForList(sql, codiAsisProc);
    }
    public List<Map<String, Object>> listarDepartamentosActivos(
            String empresaId) {

        String sql = "EXEC dbo.sp_bart_rrhh_departamento_activos_listar ?";

        return sigoldJdbc.queryForList(sql, empresaId);
    }



    public Map<String, Object> registrarMovimientoBolsaHoras(
            int codiPers,
            int tipo,
            int cantidad,
            String observacion,
            int usuaRegi) {

        String sql = "EXEC dbo.sp_bart_rrhh_bolsaHoras_manual_registrar "
                + "?, ?, ?, ?, ?";

        return sigoldJdbc.queryForMap(
                sql,
                codiPers,
                tipo,
                cantidad,
                observacion,
                usuaRegi
        );
    }

    public List<Map<String, Object>> listarMovimientosBolsaHoras(int codiPers) {
        String sql = "EXEC dbo.sp_bart_rrhh_bolsaHoras_ultimos_movimientos_listar ?";
        List<Map<String, Object>> movimientos = sigoldJdbc.queryForList(sql, codiPers);
        java.util.Set<Integer> codigos = new java.util.LinkedHashSet<>();
        for (Map<String, Object> movimiento : movimientos) {
            Object codigo = movimiento.get("usuaRegi");
            if (codigo instanceof Number) {
                codigos.add(((Number) codigo).intValue());
            }
        }
        Map<Integer, String> nombres = new java.util.HashMap<>();
        if (!codigos.isEmpty()) {
            String placeholders = String.join(",", java.util.Collections.nCopies(codigos.size(), "?"));
            String sqlUsuarios = "SELECT usecod, usenam FROM dbo.usuarios WHERE usecod IN (" + placeholders + ")";
            for (Map<String, Object> usuario : lolfarJdbc.queryForList(sqlUsuarios, codigos.toArray())) {
                Object codigo = usuario.get("usecod");
                Object nombre = usuario.get("usenam");
                if (codigo instanceof Number && nombre != null && !nombre.toString().trim().isEmpty()) {
                    nombres.put(((Number) codigo).intValue(), nombre.toString().trim().split("\\s+-\\s+", 2)[0].trim());
                }
            }
        }
        for (Map<String, Object> movimiento : movimientos) {
            Object codigo = movimiento.get("usuaRegi");
            String nombre = codigo == null ? "Sin usuario registrado" : codigo.toString();
            if (codigo instanceof Number) {
                nombre = nombres.getOrDefault(((Number) codigo).intValue(), nombre);
            }
            movimiento.put("nombreUsuario", nombre);
        }
        return movimientos;
    }

    public List<Map<String, Object>> listarMarcacionesSinProgramacion(
            Integer codiAsisProc) {

        String sql = "EXEC dbo.sp_bart_rrhh_marcaciones_sin_programacion_listar ?";

        return sigoldJdbc.queryForList(sql, codiAsisProc);
    }

    public List<Map<String, Object>> obtenerAsistenciaProcesadaReporteRango(
            String EmpresaId,
            Integer codiDepa,
            Integer codiGrup,
            Integer codiMes,
            String fechaDesde,
            String fechaHasta) {

        String sql = "EXEC dbo.sp_bart_rrhh_asistencia_procesada_reporte_rango "
                + "@EmpresaId = ?, "
                + "@codiDepa = ?, "
                + "@codiGrup = ?, "
                + "@codiMes = ?, "
                + "@fechaDesde = ?, "
                + "@fechaHasta = ?";

        return sigoldJdbc.queryForList(
                sql,
                EmpresaId,
                codiDepa,
                codiGrup,
                codiMes,
                java.sql.Date.valueOf(fechaDesde),
                java.sql.Date.valueOf(fechaHasta)
        );
    }
    public List<Map<String, Object>> listarMisServiciosProgramacion(Integer permiso) {
        return permiso == null ? java.util.Collections.emptyList() :
                sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_permisos_procesamiento_autorizados ?", permiso);
    }


    // NUEVO: consulta de servicios autorizados para procesamiento.
    public List<Map<String, Object>> listarServiciosProcesamiento(
            Integer codiGrup, String fechProc, Integer usecodAUXRH) {
        List<Map<String,Object>> filas = sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_asistencia_procesada_servicios_listar "
                        + "@codiGrup = ?, @fechProc = ?, @usecodAUXRH = ?",
                codiGrup, java.sql.Date.valueOf(fechProc), usecodAUXRH);
        if (usecodAUXRH == null) return filas;
        java.util.Set<Integer> autorizados = new java.util.HashSet<>(serviciosActivosAUXRH(codiGrup, fechProc, usecodAUXRH));
        filas.removeIf(r -> !(r.get("codiServ") instanceof Number) || !autorizados.contains(((Number) r.get("codiServ")).intValue()));
        return filas;
    }

    // Consulta AUXRH de todos sus servicios autorizados.
    public List<Map<String, Object>> consultarTurnosAutorizados(
            int grupo,
            String fecha,
            Integer usuario) {

        String sql = "EXEC dbo.sp_bart_rrhh_marcaciones_diaria "
                + "@codiGrup=?, "
                + "@fecha_ini=?, "
                + "@fecha_fin=?, "
                + "@reprocesar=0, "
                + "@usecodAUXRH=?, "
                + "@codiServ=NULL, "
                + "@usuario=?, "
                + "@incluirPermanenciaReal=1";

        List<Map<String, Object>> filas =
                sigoldJdbc.queryForList(
                        sql,
                        grupo,
                        fecha,
                        fecha,
                        usuario,
                        actorPermisoSesion()
                );

        agregarIndicadorFaltaRegistrada(
                filas,
                grupo,
                fecha,
                usuario
        );

        return filas;
    }

    // Indicador exclusivamente visual: consulta la falta registrada, no la ausencia calculada.
    // Se enriquece únicamente el conjunto de filas devuelto por los SP protegidos.
    private void agregarIndicadorFaltaRegistrada(List<Map<String, Object>> filas,
                                                 int grupo, String fecha, Integer aux) {
        if (filas.isEmpty()) return;
        java.util.Set<Integer> servicios = new java.util.LinkedHashSet<>();
        for (Map<String, Object> fila : filas) {
            fila.put("faltaRegistrada", false);
            Object servicio = fila.get("codiServ");
            if (servicio instanceof Number && ((Number) servicio).intValue() > 0) {
                servicios.add(((Number) servicio).intValue());
            }
        }
        if (servicios.isEmpty()) return;
        String placeholders = String.join(",", java.util.Collections.nCopies(servicios.size(), "?"));
        String sql = "SELECT DISTINCT f.codiServ, f.codiPers "
                + "FROM dbo.bart_rrhh_marcaciones_falta f "
                + "WHERE f.codiGrup=? AND f.fechProg=? AND f.codiServ IN (" + placeholders + ")";
        List<Object> parametros = new java.util.ArrayList<>();
        parametros.add(grupo);
        parametros.add(java.sql.Date.valueOf(fecha));
        parametros.addAll(servicios);
        if (aux != null) {
            sql += " AND EXISTS (SELECT 1 FROM dbo.bart_rrhh_permisos_procesamiento p "
                    + "WHERE p.usecod=? AND p.grucod='AUXRH' AND p.activo=1 AND p.codiServ=f.codiServ)";
            parametros.add(aux);
        }
        java.util.Set<String> faltas = new java.util.HashSet<>();
        for (Map<String, Object> falta : sigoldJdbc.queryForList(sql, parametros.toArray())) {
            faltas.add(String.valueOf(falta.get("codiServ")) + ":" + String.valueOf(falta.get("codiPers")));
        }
        for (Map<String, Object> fila : filas) {
            String clave = String.valueOf(fila.get("codiServ")) + ":" + String.valueOf(fila.get("codiPers"));
            fila.put("faltaRegistrada", faltas.contains(clave));
        }
    }


    public int agregarMarcacion(Integer empId, String fecha, String hora, int tipomarc, String usuacrea, Integer aux, Integer grupo, Integer servicio) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_marcaciones_agregar ?, ?, ?, ?, ?, ?, ?, ?, ?", Integer.class, empId, fecha, hora, 0, tipomarc, usuacrea, aux, grupo, servicio);
    }

    public int modificarMarcacion(Integer id, int tipomarc, String usuacrea, Integer aux, Integer grupo, Integer servicio) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_marcaciones_modificar ?, ?, ?, ?, ?, ?", Integer.class, id, tipomarc, usuacrea, aux, grupo, servicio);
    }

    public int eliminarMarcacion(Integer idMarcacion, Integer aux, Integer grupo, Integer servicio) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_asis_marcacion_eliminar ?, ?, ?, ?", Integer.class, idMarcacion, aux, grupo, servicio);
    }

    public List<Map<String, Object>> listarClasificacionesAjusteMarcacion() {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_marcaciones_ajuste_clasificacion_listar");
    }

    public int agregarMarcacion(Integer empId, String fecha, String hora, int tipomarc, String usuario, Integer aux, Integer grupo, Integer servicio, Integer clasificacion, String glosa) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_marcaciones_agregar ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?", Integer.class, empId, fecha, hora, 0, tipomarc, usuario, aux, grupo, servicio, clasificacion, glosa);
    }

    public int modificarMarcacion(Integer id, int tipomarc, String usuario, Integer aux, Integer grupo, Integer servicio, Integer clasificacion, String glosa) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_marcaciones_modificar ?, ?, ?, ?, ?, ?, ?, ?", Integer.class, id, tipomarc, usuario, aux, grupo, servicio, clasificacion, glosa);
    }

    public int eliminarMarcacion(Integer idMarcacion, Integer aux, Integer grupo, Integer servicio, int usuario) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_asis_marcacion_eliminar ?, ?, ?, ?, ?", Integer.class, idMarcacion, aux, grupo, servicio, usuario);
    }

    public int agregarMarcacionFalta(Integer codiGrup, String fechProg, Integer codiServ, Integer codiPers, String codiHora, Integer usuacrea, String tipoFalta, String glosa, Integer aux) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_marcaciones_falta_registrar ?, ?, ?, ?, ?, ?, ?, ?, ?", Integer.class, codiGrup, fechProg, codiServ, codiPers, codiHora, usuacrea, tipoFalta, glosa, aux);
    }

    public int eliminarMarcacionFalta(Integer codiGrup, String fechProg, Integer codiServ, Integer codiPers, Integer aux) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_marcaciones_falta_eliminar ?, ?, ?, ?, ?", Integer.class, codiGrup, fechProg, codiServ, codiPers, aux);
    }

    public List<Map<String, Object>> reporteMarcacionesDiaria(String fecha, Integer idEmpleado, Integer aux, Integer grupo, Integer servicio) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_asis_marcaciones ?, ?, ?, ?, ?", idEmpleado, fecha, aux, grupo, servicio);
    }

    // Integración por servicio. El alcance se resuelve en servidor; NULL mantiene el flujo legacy.
    public List<Map<String, Object>> obtenerAsistenciaProcesada(int grupo, String fecha, Integer aux) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_asistencia_procesada_obtener @codiGrup=?, @fechProc=?, @usecodAUXRH=?, @codiServ=NULL", grupo, java.sql.Date.valueOf(fecha), aux);
    }
    public Map<String, Object> guardarGeneralAtomico(int mes, String empresa, int depa, int grupo,
                                                     String fecha, int usuario, String captura, String decisiones, boolean porTurno, String tratamientos, Integer aux) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_asistencia_procesada_guardar_general @codiMes=?, @EmpresaId=?, @codiDepa=?, @codiGrup=?, @fechProc=?, @usuaProc=?, @filasConsultadas=?, @decisiones=?, @tratamientoPorTurno=?, @tratamientos=?, @usecodAUXRH=?, @codiServ=NULL",
                mes, empresa, depa, grupo, java.sql.Date.valueOf(fecha), usuario, captura, decisiones, porTurno, tratamientos, aux);
    }
    public List<Map<String, Object>> listarConsolidadoAsistencia(int proceso, Integer aux) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_asistencia_consolidado_listar @codiAsisProc=?, @incluirMinutos=1, @usecodAUXRH=?, @codiServ=NULL", proceso, aux);
    }
    public List<Map<String, Object>> obtenerTratamientosAsistencia(int proceso, Integer aux) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_asistencia_tratamiento_obtener @codiAsisProc=?, @usecodAUXRH=?", proceso, aux);
    }
    public Map<String, Object> guardarTratamientosAsistencia(int proceso, int usuario, String captura, String tratamientos, Integer aux) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_asistencia_tratamiento_guardar @codiAsisProc=?, @usuaRegi=?, @filasConsultadas=?, @tratamientos=?, @usecodAUXRH=?", proceso, usuario, captura, tratamientos, aux);
    }


    private List<Integer> serviciosActivosAUXRH(int grupo, String fecha, int aux) {
        return sigoldJdbc.queryForList(
                "SELECT DISTINCT s.codiServ FROM dbo.bart_rrhh_asis_programacion_cabecera pc "
                        + "JOIN dbo.bart_rrhh_asis_programacion_cabecera_servicio ps ON ps.codiGrup=pc.codiGrup "
                        + "JOIN dbo.bart_rrhh_servicio s ON s.codiServ=ps.codiServ AND s.codiDepa=pc.codiDepa "
                        + "JOIN dbo.bart_rrhh_departamento d ON d.codiDepa=pc.codiDepa AND d.EmpresaId=pc.EmpresaId "
                        + "JOIN dbo.Empresa e ON e.EmpresaId=pc.EmpresaId "
                        + "JOIN dbo.bart_rrhh_permisos_procesamiento p WITH (HOLDLOCK) ON p.codiServ=s.codiServ "
                        + "WHERE pc.codiGrup=? AND pc.codiMes=YEAR(CONVERT(date,?))*100+MONTH(CONVERT(date,?)) AND pc.anulProg=0 "
                        + "AND s.anulServ=0 AND d.teneActv=1 AND e.HabilitadoParaRRHH=1 AND p.usecod=? AND p.grucod='AUXRH' AND p.activo=1",
                Integer.class, grupo, fecha, fecha, aux);
    }

    // Ambos procedimientos tienen parámetros de ámbito. La comprobación se hace antes de cualquier escritura.
    public void verificarPreparacionPorServicio() {
        Integer n = sigoldJdbc.queryForObject("SELECT COUNT(*) FROM sys.parameters WHERE name IN ('@usecodAUXRH','@codiServ') "
                + "AND object_id IN (OBJECT_ID('dbo.sp_bart_rrhh_validacion_marcaciones_vs_turnos'), OBJECT_ID('dbo.sp_bart_rrhh_programacion_validadas_consolidar'))", Integer.class);
        if (n == null || n != 4) throw new IllegalStateException("Los SP de validación y consolidación no tienen los parámetros protegidos. Ejecute VERIFICAR_SP.sql.");
    }

    // El SP de validación clasifica automáticamente algunas marcaciones; no es una consulta pura.
    // Se ejecuta dentro de una transacción con el mismo bloqueo de jornada utilizado por Guardar general.
    public Map<String,Object> validarPendientesPorServicio(int grupo, String fecha, int usuario, Integer aux) {
        org.springframework.jdbc.datasource.DataSourceTransactionManager gestor =
                new org.springframework.jdbc.datasource.DataSourceTransactionManager(sigoldJdbc.getDataSource());
        org.springframework.transaction.support.TransactionTemplate tx = new org.springframework.transaction.support.TransactionTemplate(gestor);
        tx.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_SERIALIZABLE);
        return tx.execute(status -> {
            verificarPreparacionPorServicio(); // Primera lectura: inicia la transacción JDBC antes de sp_getapplock.
            String recurso = "RRHH.Asistencia." + grupo + "." + fecha.replace("-", "");
            Integer lock = sigoldJdbc.queryForObject("DECLARE @r int; EXEC @r=sys.sp_getapplock @Resource=?, @LockMode='Exclusive', @LockOwner='Transaction', @LockTimeout=10000; SELECT @r;", Integer.class, recurso);
            if (lock == null || lock < 0) throw new IllegalStateException("Otro usuario está trabajando en esta jornada. Vuelva a consultar.");
            List<Map<String,Object>> servicios = listarServiciosProcesamiento(grupo, fecha, aux);
            List<Integer> pendientes = new java.util.ArrayList<>();
            boolean bloqueado = false;
            for (Map<String,Object> r : servicios) {
                String estado = String.valueOf(r.get("EstadoServicio"));
                if ("PENDIENTE".equalsIgnoreCase(estado)) {
                    // TotalTurnos cuenta el historial validado, no la programación pendiente.
                    // Un servicio autorizado sin historial también debe pasar por validación.
                    pendientes.add(((Number) r.get("codiServ")).intValue());
                } else if (!"PROCESADO".equalsIgnoreCase(estado)) bloqueado = true;
            }
            List<Map<String,Object>> validacion = new java.util.ArrayList<>();
            // No clasificar automáticamente jornadas compartidas con servicios ajenos o bloqueados.
            if (!bloqueado && !pendientes.isEmpty()) {
                String marcas = String.join(",", java.util.Collections.nCopies(pendientes.size(), "?"));
                String sql = ";WITH Jornada AS (SELECT pf.codiPers,pf.codiGrup,pf.codiServ FROM dbo.vw_bart_rrhh_asis_personal_horario_final pf WHERE pf.fechProg=? "
                        + "UNION SELECT e.codiPers,pc.codiGrup,e.codiServ FROM dbo.bar_rrhh_horario_extraordinario e JOIN dbo.bart_rrhh_asis_programacion_cabecera pc ON pc.codiDepa=e.codiDepa AND pc.codiMes=YEAR(e.fechHoraextr)*100+MONTH(e.fechHoraextr) AND pc.anulProg=0 WHERE e.fechHoraextr=? AND e.anulExtr=0) "
                        + "SELECT COUNT(*) FROM Jornada j WHERE j.codiGrup=? AND j.codiServ IN ("+marcas+") AND EXISTS (SELECT 1 FROM Jornada k WHERE k.codiPers=j.codiPers AND (k.codiGrup<>? OR k.codiServ NOT IN ("+marcas+")))";
                List<Object> parametros = new java.util.ArrayList<>();
                parametros.add(java.sql.Date.valueOf(fecha)); parametros.add(java.sql.Date.valueOf(fecha)); parametros.add(grupo);
                parametros.addAll(pendientes); parametros.add(grupo); parametros.addAll(pendientes);
                Integer compartidas = sigoldJdbc.queryForObject(sql, Integer.class, parametros.toArray());
                if (compartidas != null && compartidas > 0) throw new IllegalStateException("Hay trabajadores con jornada compartida fuera de los servicios pendientes autorizados.");
                for (Integer serv : pendientes) {
                    List<Map<String,Object>> filas = sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_validacion_marcaciones_vs_turnos @codiGrup=?, @fecha_ini=?, @fecha_fin=?, @usecodAUXRH=?, @codiServ=?, @usuario=?", grupo, java.sql.Date.valueOf(fecha), java.sql.Date.valueOf(fecha), aux, serv, usuario);
                    for (Map<String,Object> fila : filas) {
                        if (!String.valueOf(serv).equals(String.valueOf(fila.get("codiServ"))))
                            throw new IllegalStateException("La validación devolvió un servicio fuera de alcance.");
                        validacion.add(fila);
                    }
                }
            }
            boolean consolidar = !bloqueado && !pendientes.isEmpty() && validacion.isEmpty();
            if (consolidar) {
                Map<String,Object> confirmacion = consolidarProgramacionPorServicio(grupo, fecha, usuario, aux);
                if (!"ok".equalsIgnoreCase(String.valueOf(confirmacion.get("resultado"))))
                    throw new IllegalStateException("No se confirmó la consolidación por servicios.");
            }
            agregarIndicadorFaltaRegistrada(validacion, grupo, fecha, aux);
            Map<String,Object> resultado = new java.util.LinkedHashMap<>();
            resultado.put("validacion", validacion);
            resultado.put("consolidar", consolidar);
            return resultado;
        });
    }
    public Map<String,Object> consolidarProgramacionPorServicio(int grupo, String fecha, int usuario, Integer aux) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_programacion_validadas_consolidar @codiGrup=?, @fechProg=?, @usuavalida=?, @usecodAUXRH=?, @codiServ=NULL", grupo, java.sql.Date.valueOf(fecha), usuario, aux);
    }


    // Saldo actual sólo de personas cuyo servicio procesado sigue autorizado para AUXRH.
    public List<Map<String,Object>> obtenerSaldosBolsaAsistencia(int proceso, Integer aux) {
        if (aux == null) return obtenerSaldosBolsaAsistencia(proceso);
        String sql = "SELECT p.codiPers AS id, CONVERT(varchar(30),ISNULL(b.saldo,CONVERT(bigint,0))) AS saldoBolsaHoras "
                + "FROM (SELECT DISTINCT dt.codiPers FROM dbo.bart_rrhh_asistencia_procesada_detalle dt "
                + "JOIN dbo.bart_rrhh_asistencia_procesada_cabecera c ON c.codiAsisProc=dt.codiAsisProc "
                + "JOIN dbo.bart_rrhh_asistencia_procesada_servicio z ON z.codiAsisProc=c.codiAsisProc AND z.codiServ=dt.codiServ AND z.estadoProc='C' "
                + "JOIN dbo.bart_rrhh_servicio s ON s.codiServ=dt.codiServ AND s.codiDepa=c.codiDepa AND s.anulServ=0 "
                + "JOIN dbo.bart_rrhh_departamento d ON d.codiDepa=c.codiDepa AND d.EmpresaId=c.EmpresaId AND d.teneActv=1 "
                + "JOIN dbo.Empresa e ON e.EmpresaId=c.EmpresaId AND e.HabilitadoParaRRHH=1 "
                + "JOIN dbo.bart_rrhh_permisos_procesamiento a ON a.codiServ=dt.codiServ AND a.grucod='AUXRH' AND a.activo=1 AND a.usecod=? "
                + "WHERE c.codiAsisProc=? AND NOT EXISTS (SELECT 1 FROM dbo.bart_rrhh_asistencia_procesada_detalle otro "
                + "WHERE otro.codiAsisProc=c.codiAsisProc AND otro.codiPers=dt.codiPers AND NOT EXISTS (SELECT 1 FROM dbo.bart_rrhh_permisos_procesamiento ap WHERE ap.codiServ=otro.codiServ AND ap.usecod=? AND ap.grucod='AUXRH' AND ap.activo=1))) p "
                + "OUTER APPLY (SELECT TOP(1) h.saldo FROM dbo.bart_rrhh_bolsaHoras h WHERE h.codiPers=p.codiPers ORDER BY h.codiBolsHora DESC) b ORDER BY p.codiPers";
        return sigoldJdbc.queryForList(sql, aux, proceso, aux);
    }


    // Consolidado para Excel: identidad y grupo recuperados de LOLFAR en el servidor.
    public List<Map<String, Object>> guardarConsolidadoExcel(int proceso, String username) {
        List<Map<String, Object>> usuarios = lolfarJdbc.queryForList(
                "SELECT usecod, grucod FROM dbo.usuarios WHERE UPPER(LTRIM(RTRIM(useusr))) = UPPER(?) AND estado = 'S'", username);
        if (usuarios.size() != 1 || usuarios.get(0).get("usecod") == null || usuarios.get(0).get("grucod") == null)
            throw new IllegalStateException("No se identifico el usuario activo y su grupo.");
        Map<String, Object> usuario = usuarios.get(0);
        int codigo = ((Number) usuario.get("usecod")).intValue();
        Integer aux = "AUXRH".equalsIgnoreCase(usuario.get("grucod").toString().trim()) ? codigo : null;
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_asistencia_consolidado_guardar_excel @codiAsisProc=?, @usuaRegi=?, @usecodAUXRH=?",
                proceso, codigo, aux);
    }

    // Exportaciones AUXRH: identidad tomada del JWT/LOLFAR por el Controller.
    // La lista autorizada se calcula en SIGOLD y nunca se entrega al cliente el resultado sin filtrar.
    private static final String ALCANCE_EXPORTACION =
            " JOIN dbo.bart_rrhh_asistencia_procesada_servicio z ON z.codiAsisProc=c.codiAsisProc AND z.estadoProc='C' "
                    + " JOIN dbo.bart_rrhh_asis_programacion_cabecera pc ON pc.codiGrup=c.codiGrup AND pc.codiMes=c.codiMes AND pc.EmpresaId=c.EmpresaId AND pc.codiDepa=c.codiDepa AND pc.anulProg=0 "
                    + " JOIN dbo.bart_rrhh_asis_programacion_cabecera_servicio ps ON ps.codiGrup=pc.codiGrup AND ps.codiServ=z.codiServ "
                    + " JOIN dbo.bart_rrhh_servicio s ON s.codiServ=z.codiServ AND s.codiDepa=c.codiDepa AND s.anulServ=0 "
                    + " JOIN dbo.bart_rrhh_departamento dp ON dp.codiDepa=c.codiDepa AND dp.EmpresaId=c.EmpresaId AND dp.teneActv=1 "
                    + " JOIN dbo.Empresa e ON e.EmpresaId=c.EmpresaId AND e.HabilitadoParaRRHH=1 "
                    + " JOIN dbo.bart_rrhh_permisos_procesamiento p ON p.codiServ=z.codiServ AND p.usecod=? AND p.grucod='AUXRH' AND p.activo=1 ";

    private org.springframework.transaction.support.TransactionTemplate transaccionReporteAUXRH() {
        org.springframework.jdbc.datasource.DataSourceTransactionManager gestor =
                new org.springframework.jdbc.datasource.DataSourceTransactionManager(sigoldJdbc.getDataSource());
        org.springframework.transaction.support.TransactionTemplate tx = new org.springframework.transaction.support.TransactionTemplate(gestor);
        tx.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_SERIALIZABLE);
        tx.setReadOnly(true);
        return tx;
    }

    // Conserva los SP instalados y sus cálculos. Si admiten ámbito, se envía también al SP.
    // La verificación adicional por identificadores es obligatoria aun cuando el SP acepte ámbito.
    private List<Map<String,Object>> ejecutarReporteAUXRH(String nombre, String argumentos, Integer aux, Object... valores) {
        List<String> parametros = sigoldJdbc.queryForList(
                "SELECT LOWER(name) FROM sys.parameters WHERE object_id=OBJECT_ID(?)", String.class, nombre);
        if (parametros.isEmpty()) throw new IllegalStateException("No se pudo verificar el procedimiento del reporte.");
        List<Object> args = new java.util.ArrayList<>(java.util.Arrays.asList(valores));
        String sql = "EXEC " + nombre + " " + argumentos;
        if (parametros.contains("@usecodauxrh")) {
            sql += ", @usecodAUXRH=?";
            args.add(aux);
            if (parametros.contains("@codiserv")) sql += ", @codiServ=NULL";
        }
        return sigoldJdbc.queryForList(sql, args.toArray());
    }

    private static Integer codigoReporte(Object valor) {
        if (valor == null) return null;
        try { return Integer.valueOf(valor.toString()); }
        catch (NumberFormatException ex) { return null; }
    }

    private static String fechaReporte(Object valor) {
        String fecha = valor == null ? "" : valor.toString();
        return fecha.length() >= 10 ? fecha.substring(0, 10) : fecha;
    }

    private static boolean mismoCodigoReporte(Object a, Object b) {
        Integer x = codigoReporte(a), y = codigoReporte(b);
        return x != null && x.equals(y);
    }

    private static Map<String,Object> camposReporte(Map<String,Object> fila, String... campos) {
        Map<String,Object> salida = new java.util.LinkedHashMap<>();
        for (String campo : campos) salida.put(campo, fila.get(campo));
        return salida;
    }

    public List<Map<String,Object>> obtenerAsistenciaProcesadaReporteRango(String empresa, Integer depa,
                                                                           Integer grupo, Integer mes, String desde, String hasta, Integer aux) {
        if (aux == null) return obtenerAsistenciaProcesadaReporteRango(empresa, depa, grupo, mes, desde, hasta);
        return transaccionReporteAUXRH().execute(status -> {
            String sql = "SELECT DISTINCT d.codiAsisProcDeta,d.codiPers,d.codiServ,c.fechProc "
                    + "FROM dbo.bart_rrhh_asistencia_procesada_cabecera c " + ALCANCE_EXPORTACION
                    + "JOIN dbo.bart_rrhh_asistencia_procesada_detalle d ON d.codiAsisProc=c.codiAsisProc AND d.codiServ=z.codiServ "
                    + "WHERE c.estadoProc IN ('P','C') AND c.EmpresaId=? AND c.codiDepa=? AND c.codiGrup=? AND c.codiMes=? AND c.fechProc BETWEEN ? AND ?";
            java.sql.Date ini = java.sql.Date.valueOf(desde), fin = java.sql.Date.valueOf(hasta);
            Map<Integer,Map<String,Object>> autorizados = new java.util.HashMap<>();
            for (Map<String,Object> fila : sigoldJdbc.queryForList(sql, aux, empresa, depa, grupo, mes, ini, fin)) {
                autorizados.put(codigoReporte(fila.get("codiAsisProcDeta")), fila);
            }
            List<Map<String,Object>> salida = new java.util.ArrayList<>();
            if (autorizados.isEmpty()) return salida;
            List<Map<String,Object>> filas = ejecutarReporteAUXRH("dbo.sp_bart_rrhh_asistencia_procesada_reporte_rango",
                    "@EmpresaId=?, @codiDepa=?, @codiGrup=?, @codiMes=?, @fechaDesde=?, @fechaHasta=?", aux,
                    empresa, depa, grupo, mes, ini, fin);
            for (Map<String,Object> fila : filas) {
                Integer id = codigoReporte(fila.get("codiAsisProcDeta"));
                if (id == null) throw new IllegalStateException("El reporte no identifica el detalle de asistencia.");
                Map<String,Object> autorizado = autorizados.get(id);
                if (autorizado == null || !mismoCodigoReporte(fila.get("codiPers"), autorizado.get("codiPers"))
                        || !mismoCodigoReporte(fila.get("codiServ"), autorizado.get("codiServ"))
                        || !fechaReporte(fila.get("fechProc")).equals(fechaReporte(autorizado.get("fechProc")))) continue;
                salida.add(camposReporte(fila, "codiAsisProcDeta", "codiPers", "nombre", "codiServ", "nombServ",
                        "fechProc", "origenHorario", "minutosIncidencia", "minutosInasistencia", "saldoBolsaHoras"));
            }
            return salida;
        });
    }

    public List<Map<String,Object>> listarMarcacionesSinProgramacion(Integer proceso, Integer aux) {
        if (aux == null) return listarMarcacionesSinProgramacion(proceso);
        return transaccionReporteAUXRH().execute(status -> {
            // Una persona sin turno diario requiere evidencia inequívoca de pertenencia.
            // Se consideran el mes completo y sus días vecinos para excluir traslados y cruces de medianoche.
            String sql = ";WITH Contexto AS (SELECT codiAsisProc, codiGrup, fechProc, "
                    + "DATEADD(day,-1,DATEADD(day,1-DAY(fechProc),fechProc)) AS desde, "
                    + "DATEADD(month,1,DATEADD(day,1-DAY(fechProc),fechProc)) AS hasta "
                    + "FROM dbo.bart_rrhh_asistencia_procesada_cabecera WHERE codiAsisProc=? AND estadoProc IN ('P','C')), "
                    + "Asignaciones AS ( "
                    + "SELECT h.codiPers,ISNULL(h.codiGrup,0) AS g,ISNULL(h.codiServ,0) AS s FROM dbo.bart_rrhh_asis_personal_horario h CROSS JOIN Contexto x WHERE h.fechProg BETWEEN x.desde AND x.hasta "
                    + "UNION SELECT h.codiPers,ISNULL(h.codiGrup,0),ISNULL(h.codiServ,0) FROM dbo.vw_bart_rrhh_asis_personal_horario_final h CROSS JOIN Contexto x WHERE h.fechProg BETWEEN x.desde AND x.hasta "
                    + "UNION SELECT v.codiPers,ISNULL(v.codiGrup,0),ISNULL(v.codiServ,0) FROM dbo.bart_rrhh_programacion_validadas v CROSS JOIN Contexto x WHERE v.fechProg BETWEEN x.desde AND x.hasta "
                    + "UNION SELECT dt.codiPers,ISNULL(ca.codiGrup,0),ISNULL(dt.codiServ,0) FROM dbo.bart_rrhh_asistencia_procesada_detalle dt JOIN dbo.bart_rrhh_asistencia_procesada_cabecera ca ON ca.codiAsisProc=dt.codiAsisProc CROSS JOIN Contexto x WHERE ca.fechProc BETWEEN x.desde AND x.hasta "
                    + "UNION SELECT ex.codiPers,ISNULL(px.codiGrup,0),ISNULL(ex.codiServ,0) FROM dbo.bar_rrhh_horario_extraordinario ex LEFT JOIN dbo.bart_rrhh_asis_programacion_cabecera px ON px.codiDepa=ex.codiDepa AND px.codiMes=YEAR(ex.fechHoraextr)*100+MONTH(ex.fechHoraextr) AND px.anulProg=0 CROSS JOIN Contexto x WHERE ex.anulExtr=0 AND ex.fechHoraextr BETWEEN x.desde AND x.hasta), "
                    + "Unicos AS (SELECT codiPers,MIN(g) AS g,MIN(s) AS s FROM Asignaciones GROUP BY codiPers HAVING COUNT(*)=1 AND MIN(g)>0 AND MIN(s)>0) "
                    + "SELECT DISTINCT u.codiPers,z.codiServ,s.nombServ,c.fechProc FROM dbo.bart_rrhh_asistencia_procesada_cabecera c "
                    + ALCANCE_EXPORTACION + "JOIN Unicos u ON u.g=c.codiGrup AND u.s=z.codiServ "
                    + "WHERE c.codiAsisProc=? AND c.estadoProc IN ('P','C')";
            Map<Integer,Map<String,Object>> autorizados = new java.util.HashMap<>();
            for (Map<String,Object> fila : sigoldJdbc.queryForList(sql, proceso, aux, proceso)) {
                autorizados.put(codigoReporte(fila.get("codiPers")), fila);
            }
            List<Map<String,Object>> salida = new java.util.ArrayList<>();
            if (autorizados.isEmpty()) return salida;
            List<Map<String,Object>> filas = ejecutarReporteAUXRH("dbo.sp_bart_rrhh_marcaciones_sin_programacion_listar", "@codiAsisProc=?", aux, proceso);
            for (Map<String,Object> fila : filas) {
                Map<String,Object> autorizado = autorizados.get(codigoReporte(fila.get("codiPers")));
                if (autorizado == null || !fechaReporte(fila.get("fecha")).equals(fechaReporte(autorizado.get("fechProc")))) continue;
                Object nombre = fila.get("nombServ"), esperado = autorizado.get("nombServ");
                if (nombre == null || esperado == null || !nombre.toString().trim().equalsIgnoreCase(esperado.toString().trim())) continue;
                if (fila.get("codiServ") != null && !mismoCodigoReporte(fila.get("codiServ"), autorizado.get("codiServ"))) continue;
                salida.add(camposReporte(fila, "codiPers", "nombre", "nombServ", "fecha", "ingreso", "salida",
                        "horaSinClasificar", "minutosPermanencia", "tiempoPermanencia", "observacion"));
            }
            return salida;
        });
    }

    private Integer actorPermisoSesion() {
        org.springframework.security.core.Authentication a = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated() || a instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) return null;
        return obtenerCodigoUsuarioAutenticado(a.getName());
    }

    // Identificador del turno ordinario para la interfaz de permisos. No modifica datos.
    // Regularización explícita de permisos cuyo turno ya no está vigente.
    public List<Map<String, Object>> consultarPermisosSinTurno(int grupo, String fecha, int actor, Integer aux) {
        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_permiso_regularizar_sin_turno @modo='L', @codiGrup=?, @fecha=?, @usuario=?, @grupoAutorizado=?, @usecodAUXRH=?",
                grupo, java.sql.Date.valueOf(fecha), actor, aux == null ? "SUPERV" : "AUXRH", aux);
    }

    public Map<String, Object> anularPermisoSinTurno(int grupo, String fecha, int actor, Integer aux,
                                                     int idPermiso, String huella) {
        return sigoldJdbc.execute((org.springframework.jdbc.core.ConnectionCallback<Map<String, Object>>) conexion -> {
            try (java.sql.CallableStatement cs = conexion.prepareCall(
                    "{call dbo.sp_bart_rrhh_permiso_regularizar_sin_turno(?,?,?,?,?,?,?,?)}")) {
                cs.setString(1, "A");
                cs.setInt(2, grupo);
                cs.setDate(3, java.sql.Date.valueOf(fecha));
                cs.setInt(4, actor);
                cs.setString(5, aux == null ? "SUPERV" : "AUXRH");
                if (aux == null) cs.setNull(6, java.sql.Types.INTEGER);
                else cs.setInt(6, aux);
                cs.setInt(7, idPermiso);
                cs.setString(8, huella);

                Map<String, Object> confirmado = null;
                boolean resultado = cs.execute();
                while (true) {
                    if (resultado) {
                        try (java.sql.ResultSet rs = cs.getResultSet()) {
                            java.sql.ResultSetMetaData meta = rs.getMetaData();
                            boolean esFinal = false;
                            for (int i = 1; i <= meta.getColumnCount(); i++) {
                                if ("estadoRegularizacion".equalsIgnoreCase(meta.getColumnLabel(i))) esFinal = true;
                            }
                            while (rs.next()) {
                                if (!esFinal) continue;
                                if (confirmado != null || !"ANULADO_CONFIRMADO".equals(rs.getString("estadoRegularizacion"))
                                        || rs.getInt("IdPermiso") != idPermiso || rs.getBoolean("activo") || rs.wasNull()) {
                                    throw new IllegalStateException("La confirmación no corresponde al permiso solicitado.");
                                }
                                confirmado = new java.util.LinkedHashMap<>();
                                confirmado.put("estadoRegularizacion", "ANULADO_CONFIRMADO");
                                confirmado.put("IdPermiso", idPermiso);
                                confirmado.put("activo", false);
                            }
                        }
                    } else if (cs.getUpdateCount() == -1) {
                        break;
                    }
                    resultado = cs.getMoreResults(java.sql.Statement.CLOSE_CURRENT_RESULT);
                }
                if (confirmado == null) throw new IllegalStateException("No se confirmó la anulación del permiso.");
                return confirmado;
            }
        });
    }


    public Integer detalleHorarioPermiso(int codiHora, String inicio, String fin) {
        List<Integer> ids = sigoldJdbc.queryForList(
                "SELECT hd.codiHoraDeta FROM dbo.bart_rrhh_asis_horario_detalle hd "
                        + "JOIN dbo.bart_rrhh_asis_horario h ON h.codiHora=hd.codiHora AND h.anulHora=0 "
                        + "JOIN dbo.bart_rrhh_asis_turno t ON t.codiTurn=hd.codiTurn "
                        + "WHERE hd.codiHora=? AND hd.anulTurn=0 "
                        + "AND CAST(t.ingrTurn AS time(7))=CAST(? AS time(7)) "
                        + "AND CAST(t.saldTurn AS time(7))=CAST(? AS time(7))",
                Integer.class, codiHora, inicio, fin);
        return ids.size() == 1 ? ids.get(0) : null;
    }

    public List<Map<String,Object>> permisosJornadaPiloto(int grupo, String fecha, Integer aux) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_asignacion_permiso_listar @codiGrup=?, @fecha=?, @usecodAUXRH=?",
                grupo, java.sql.Date.valueOf(fecha), aux);
    }

    public Map<String, Object> operarPermisoPiloto(
            String modo,
            int grupo,
            String fecha,
            int servicio,
            int persona,
            int actor,
            Integer aux,
            Integer id,
            String inicio,
            String fin,
            String tipo,
            String observacion,
            Integer codiTipoPermiso,
            String grupoAutorizado) {

        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_permiso_piloto "
                        + "@modo=?, "
                        + "@codiGrup=?, "
                        + "@fecha=?, "
                        + "@codiServ=?, "
                        + "@codiPers=?, "
                        + "@usuario=?, "
                        + "@usecodAUXRH=?, "
                        + "@IdPermiso=?, "
                        + "@horaInicio=?, "
                        + "@horaFin=?, "
                        + "@tipo=?, "
                        + "@observacion=?, "
                        + "@codiTipoPermiso=?, "
                        + "@grupoAutorizado=?",

                modo,
                grupo,
                java.sql.Date.valueOf(fecha),
                servicio,
                persona,
                actor,
                aux,
                id,
                inicio == null ? null :
                        java.sql.Time.valueOf(
                                java.time.LocalTime.parse(inicio)),
                fin == null ? null :
                        java.sql.Time.valueOf(
                                java.time.LocalTime.parse(fin)),
                tipo,
                observacion,
                codiTipoPermiso,
                grupoAutorizado
        );
    }

    public Map<String, Object> operarPermisoPiloto(
            String modo,
            int grupo,
            String fecha,
            int servicio,
            int persona,
            int actor,
            Integer aux,
            Integer id,
            String inicio,
            String fin,
            String tipo,
            String observacion,
            Integer codiTipoPermiso,
            String grupoAutorizado,
            Integer codiHoraDeta) {

        if (codiHoraDeta == null) {
            return operarPermisoPiloto(modo, grupo, fecha, servicio, persona, actor, aux, id, inicio, fin, tipo, observacion, codiTipoPermiso, grupoAutorizado);
        }
        if (codiHoraDeta <= 0) throw new IllegalArgumentException("Detalle de horario invalido.");

        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_permiso_piloto "
                        + "@modo=?, "
                        + "@codiGrup=?, "
                        + "@fecha=?, "
                        + "@codiServ=?, "
                        + "@codiPers=?, "
                        + "@usuario=?, "
                        + "@usecodAUXRH=?, "
                        + "@IdPermiso=?, "
                        + "@horaInicio=?, "
                        + "@horaFin=?, "
                        + "@tipo=?, "
                        + "@observacion=?, "
                        + "@codiTipoPermiso=?, "
                        + "@grupoAutorizado=?, "
                        + "@codiHoraDeta=?",

                modo,
                grupo,
                java.sql.Date.valueOf(fecha),
                servicio,
                persona,
                actor,
                aux,
                id,
                inicio == null ? null :
                        java.sql.Time.valueOf(
                                java.time.LocalTime.parse(inicio)),
                fin == null ? null :
                        java.sql.Time.valueOf(
                                java.time.LocalTime.parse(fin)),
                tipo,
                observacion,
                codiTipoPermiso,
                grupoAutorizado,
                codiHoraDeta
        );
    }

    public List<Map<String,Object>> tiposPermisoPiloto() {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_tipo_permiso_listar @incluirInactivos=1");
    }
    public boolean esSupervisorActivo(String username, int usecod) {

        if (username == null || username.trim().isEmpty()
                || usecod <= 0) {
            return false;
        }

        String sql =
                "SELECT COUNT(*) FROM dbo.usuarios "
                        + "WHERE UPPER(LTRIM(RTRIM(useusr))) = UPPER(?) "
                        + "AND usecod = ? "
                        + "AND grucod = 'SUPERV' "
                        + "AND estado = 'S'";

        Integer total = lolfarJdbc.queryForObject(
                sql,
                Integer.class,
                username,
                usecod
        );

        return total != null && total == 1;
    }

    public List<Map<String, Object>> listarReporteAjustesMarcaciones(
            int codiAsisProc,
            Integer usecodAUXRH) {

        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_asistencia_reporte_ajustes_marcaciones "
                        + "@codiAsisProc = ?, @usecodAUXRH = ?",
                codiAsisProc,
                usecodAUXRH
        );
    }
    /**
     * Reporte de auditoría: consume los cuatro conjuntos del SP en una
     * única conexión. No recalcula ni escribe marcaciones.
     */
    public Map<String, Object> listarReporteMarcacionesComparativo(
            int codiAsisProc, Integer usecodAUXRH) {

        return sigoldJdbc.execute((ConnectionCallback<Map<String, Object>>) conexion -> {
            String sql = "{call dbo.sp_bart_rrhh_reporte_marcaciones_comparativo(?, ?)}";

            try (CallableStatement cs = conexion.prepareCall(sql)) {
                cs.setInt(1, codiAsisProc);
                if (usecodAUXRH == null) {
                    cs.setNull(2, Types.INTEGER);
                } else {
                    cs.setInt(2, usecodAUXRH);
                }

                List<List<Map<String, Object>>> resultados = new ArrayList<>();
                boolean hayResultado = cs.execute();

                // SQL Server puede intercalar update counts. Las hojas vacías
                // también cuentan como result sets: no se deben saltar.
                while (true) {
                    if (hayResultado) {
                        try (ResultSet rs = cs.getResultSet()) {
                            resultados.add(leerFilasComparativoMarcaciones(rs));
                        }
                    } else if (cs.getUpdateCount() == -1) {
                        break;
                    }
                    hayResultado = cs.getMoreResults(Statement.CLOSE_CURRENT_RESULT);
                }

                if (resultados.size() != 4 || resultados.get(0).size() != 1) {
                    throw new IllegalStateException(
                            "El procedimiento comparativo no devolvió los cuatro resultados esperados.");
                }

                Map<String, Object> resumen = resultados.get(0).get(0);
                Object codigo = resumen.get("codiAsisProc");
                if (!(codigo instanceof Number)
                        || ((Number) codigo).intValue() != codiAsisProc
                        || !resumen.containsKey("Turnos")
                        || !resumen.containsKey("Trabajadores")) {
                    throw new IllegalStateException(
                            "El resumen del comparativo no coincide con el procesamiento solicitado.");
                }

                Map<String, Object> data = new LinkedHashMap<>();
                data.put("resumen", resumen);
                data.put("comparativo", resultados.get(1));
                data.put("ajustes", resultados.get(2));
                data.put("marcaciones", resultados.get(3));
                return data;
            }
        });
    }

    private List<Map<String, Object>> leerFilasComparativoMarcaciones(ResultSet rs)
            throws SQLException {

        List<Map<String, Object>> filas = new ArrayList<>();
        ResultSetMetaData meta = rs.getMetaData();
        int columnas = meta.getColumnCount();

        while (rs.next()) {
            Map<String, Object> fila = new LinkedHashMap<>();
            for (int i = 1; i <= columnas; i++) {
                String nombre = meta.getColumnLabel(i);
                int tipo = meta.getColumnType(i);

                // Conservar la representación SQL de fecha/hora (incluidos
                // segundos y fechas de madrugada), sin convertir a UTC.
                Object valor;
                switch (tipo) {
                    case Types.DATE:
                    case Types.TIME:
                    case Types.TIMESTAMP:
                    case Types.TIME_WITH_TIMEZONE:
                    case Types.TIMESTAMP_WITH_TIMEZONE:
                        valor = rs.getString(i);
                        break;
                    default:
                        valor = rs.getObject(i);
                }
                fila.put(nombre, valor);
            }
            filas.add(fila);
        }
        return filas;
    }

    public List<Map<String, Object>> listarMinutosIncidencia(
            int codiPers,
            java.time.LocalDate fechaInicio,
            java.time.LocalDate fechaFin,
            String tipoTratamiento,
            Integer usecodAUXRH) {

        String sql = "EXEC dbo.sp_bart_rrhh_minutos_incidencia_listar "
                + "@codiPers=?, "
                + "@fechaInicio=?, "
                + "@fechaFin=?, "
                + "@tipoTratamiento=?, "
                + "@usecodAUXRH=?";

        return sigoldJdbc.queryForList(
                sql,
                codiPers,
                fechaInicio == null
                        ? null : java.sql.Date.valueOf(fechaInicio),
                fechaFin == null
                        ? null : java.sql.Date.valueOf(fechaFin),
                tipoTratamiento,
                usecodAUXRH
        );
    }

    public Map<String, Object> listarHistorialBolsaHoras(
            int codiPers,
            java.time.LocalDate fechaInicio,
            java.time.LocalDate fechaFin) {

        String sql = "EXEC dbo.sp_bart_rrhh_bolsaHoras_historial_listar "
                + "@codiPers=?, @fechaInicio=?, @fechaFin=?";

        List<Map<String, Object>> filas = sigoldJdbc.queryForList(
                sql, codiPers,
                new org.springframework.jdbc.core.SqlParameterValue(
                        java.sql.Types.DATE, fechaInicio == null
                        ? null : java.sql.Date.valueOf(fechaInicio)),
                new org.springframework.jdbc.core.SqlParameterValue(
                        java.sql.Types.DATE, fechaFin == null
                        ? null : java.sql.Date.valueOf(fechaFin))
        );

        if (filas.isEmpty() || !(filas.get(0).get("saldoActual") instanceof Number)) {
            throw new IllegalStateException("No fue posible obtener el saldo actual.");
        }

        Number saldoActual = (Number) filas.get(0).get("saldoActual");
        List<Map<String, Object>> movimientos = new java.util.ArrayList<>();
        java.util.Set<Integer> codigos = new java.util.LinkedHashSet<>();

        for (Map<String, Object> fila : filas) {
            // Si el rango no contiene movimientos, el SP entrega una fila de
            // transporte con codiBolsHora NULL y el saldo global.
            if (fila.get("codiBolsHora") == null) continue;
            Map<String, Object> movimiento = new java.util.LinkedHashMap<>(fila);
            movimiento.remove("saldoActual");
            movimientos.add(movimiento);
            Object codigo = movimiento.get("usuaRegi");
            if (codigo instanceof Number) {
                codigos.add(((Number) codigo).intValue());
            }
        }

        // Misma maestra de usuarios que el listado original de Bolsa de Horas.
        Map<Integer, String> nombres = new java.util.HashMap<>();
        List<Integer> ids = new java.util.ArrayList<>(codigos);
        for (int i = 0; i < ids.size(); i += 1000) {
            List<Integer> lote = ids.subList(i, Math.min(i + 1000, ids.size()));
            String placeholders = String.join(",",
                    java.util.Collections.nCopies(lote.size(), "?"));
            String sqlUsuarios = "SELECT usecod, usenam FROM dbo.usuarios "
                    + "WHERE usecod IN (" + placeholders + ")";
            for (Map<String, Object> usuario :
                    lolfarJdbc.queryForList(sqlUsuarios, lote.toArray())) {
                Object codigo = usuario.get("usecod");
                Object nombre = usuario.get("usenam");
                if (codigo instanceof Number && nombre != null
                        && !nombre.toString().trim().isEmpty()) {
                    nombres.put(((Number) codigo).intValue(),
                            nombre.toString().trim().split("\\s+-\\s+", 2)[0].trim());
                }
            }
        }

        for (Map<String, Object> movimiento : movimientos) {
            Object codigo = movimiento.get("usuaRegi");
            if (codigo instanceof Number) {
                int id = ((Number) codigo).intValue();
                movimiento.put("nombreUsuario",
                        nombres.getOrDefault(id, String.valueOf(id)));
            }
        }

        Map<String, Object> data = new java.util.LinkedHashMap<>();
        data.put("movimientos", movimientos);
        data.put("saldoActual", saldoActual);
        data.put("totalRegistros", movimientos.size());
        data.put("rangoCompleto", true);
        return data;
    }

}



