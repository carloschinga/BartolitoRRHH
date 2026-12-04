package com.bartolito.rrhh.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class MaestrasRepository {
    @Autowired
    @Qualifier("lolfarJdbcTemplate")
    private JdbcTemplate lolfarJdbc;

    @Autowired
    @Qualifier("sigoldJdbcTemplate")
    private JdbcTemplate sigoldJdbc;
    private String string;


    /* ====================== SECCIÓN EMPRESA ====================== */
    public List<Map<String, Object>> listarEmpresasOrigen() {

        String sql = "EXEC dbo.sp_bart_rrhh_empresa_listar";

        return sigoldJdbc.queryForList(sql);
    }

    public List<Map<String, Object>> listarEmpresasDeDestaque() {
        String sql = "EXEC sp_bart_rrhh_empresa_de_destaque_listar";
        return sigoldJdbc.queryForList(sql);
    }

    // Catálogo oficial de empresas y estado de configuración RRHH
    public List<Map<String, Object>> listarEmpresasMaestras() {
        return sigoldJdbc.queryForList(
                "SELECT RTRIM(e.EmpresaId) AS empresaId, " +
                        "e.EmpresaDescripcion AS empresaDescripcion, " +
                        "CAST(ISNULL(e.EsEmpresaDestaque, 0) AS int) AS esEmpresaDestaque, " +
                        "CASE WHEN r.EmpresaId IS NULL THEN 0 ELSE 1 END AS tieneConfiguracion " +
                        "FROM dbo.Empresa e " +
                        "LEFT JOIN dbo.bart_rrhh_empresa r ON r.EmpresaId = e.EmpresaId " +
                        "WHERE e.EmpresaEst = 1 ORDER BY e.EmpresaId"
        );
    }

    public List<Map<String, Object>> seleccionarEmpresa(int codiEmpr) {
        String sql = "EXEC sp_bart_rrhh_empresa_seleccionar ?";
        return sigoldJdbc.queryForList(sql, codiEmpr);
    }

    public int agregarEmpresa(String empresaId,
                              String rangEntrPrev,String rangEntrPost,String rangSaliPrev,String rangSaliPost,
                              String toleEntrPrev,String toleEntrPost,String toleSaliPrev,String toleSaliPost) {
        String sql = "EXEC sp_bart_rrhh_empresa_agregar ?,?,?,?,?,?,?,?,?";
        return sigoldJdbc.queryForObject(sql,Integer.class,
                empresaId,
                rangEntrPrev,rangEntrPost,rangSaliPrev,rangSaliPost,
                toleEntrPrev,toleEntrPost,toleSaliPrev,toleSaliPost);
    }

    public Map<String, Object> modificarEmpresa(
            Integer codiEmpr,
            String nombEmpr,
            String rangEntrPrev,
            String rangEntrPost,
            String rangSaliPrev,
            String rangSaliPost,
            String toleEntrPrev,
            String toleEntrPost,
            String toleSaliPrev,
            String toleSaliPost,
            String empresaId) {

        String sql = "EXEC dbo.sp_bart_rrhh_empresa_modificar "
                + "@codiEmpr = ?, "
                + "@nombEmpr = ?, "
                + "@rangEntrPrev = ?, "
                + "@rangEntrPost = ?, "
                + "@rangSaliPrev = ?, "
                + "@rangSaliPost = ?, "
                + "@toleEntrPrev = ?, "
                + "@toleEntrPost = ?, "
                + "@toleSaliPrev = ?, "
                + "@toleSaliPost = ?, "
                + "@empresaId = ?";

        return sigoldJdbc.queryForMap(
                sql,
                codiEmpr,
                nombEmpr,
                horaONull(rangEntrPrev),
                horaONull(rangEntrPost),
                horaONull(rangSaliPrev),
                horaONull(rangSaliPost),
                horaONull(toleEntrPrev),
                horaONull(toleEntrPost),
                horaONull(toleSaliPrev),
                horaONull(toleSaliPost),
                empresaId
        );
    }
    private String horaONull(String hora) {

        if (hora == null || hora.trim().isEmpty()) {
            return null;
        }

        return hora.trim();
    }
    /* ====================== EMPRESA SERVICE ====================== */
    public List<Map<String, Object>> listarEmpresaService() {
        return sigoldJdbc.queryForList(
                "SELECT codiEmprServ, nombEmprServ FROM dbo.bart_rrhh_empresa_service ORDER BY nombEmprServ");
    }

    public Map<String, Object> agregarEmpresaService(String nombre) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_empresa_service_agregar ?", nombre);
    }

    public Map<String, Object> modificarEmpresaService(Integer id, String nombre) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_empresa_service_modificar ?, ?", id, nombre);
    }

    /* ====================== SECCIÓN DEPARTAMENTO ====================== */

    public List<Map<String, Object>> obtenerDepartamentoXEmpresa(int codiEmpr) {
        String sql = "EXEC sp_bart_rrhh_departamento_listar ?";
        return sigoldJdbc.queryForList(sql, codiEmpr);
    }

    public List<Map<String, Object>> seleccionarDepartamento(int codiDepa) {
        String sql = "EXEC sp_bart_rrhh_departamento_seleccionar ?";
        return sigoldJdbc.queryForList(sql, codiDepa);
    }

    public int agregarDepartamento(String nombDepa, Integer codiEmpr) {
        String sql = "EXEC sp_bart_rrhh_departamento_agregar ?, ?, ?";
        return sigoldJdbc.queryForObject(sql, Integer.class, nombDepa, codiEmpr, false);
    }

    public int modificarDepartamento(Integer codiDepa,String nombDepa,
                                     Integer codiEmpr,Boolean teneActv) {
        String sql = "EXEC sp_bart_rrhh_departamento_modificar ?, ?, ?, ?";
        return sigoldJdbc.update(sql,codiDepa,nombDepa,codiEmpr,teneActv);
    }

    // NUEVO: departamentos por EmpresaId oficial; los métodos antiguos permanecen intactos.
    public List<Map<String, Object>> listarDepartamentosEmpresa(String empresaId) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_departamento_empresa_listar ?", empresaId);
    }

    public Map<String, Object> seleccionarDepartamentoEmpresa(Integer codiDepa) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_departamento_empresa_seleccionar ?", codiDepa);
    }

    public Map<String, Object> agregarDepartamentoEmpresa(String nombre, String empresaId, Boolean activo) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_departamento_empresa_agregar ?, ?, ?",
                nombre, empresaId, activo);
    }

    public Map<String, Object> modificarDepartamentoEmpresa(Integer codiDepa, String nombre,
                                                            String empresaId, Boolean activo) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_departamento_empresa_modificar ?, ?, ?, ?",
                codiDepa, nombre, empresaId, activo);
    }

    /* ====================== SECCIÓN DE SERVICIOS ====================== */

    public List<Map<String, Object>> obtenerServiciosXDepartamento(int codiDepa) {
        String sql = "SELECT codiDepa,nombDepa,codiServ,nombServ,cortServ,anulServ FROM view_bart_rrhh_servicio WHERE codiDepa = ? AND anulServ<>1 ORDER BY nombServ";
        return sigoldJdbc.queryForList(sql, codiDepa);
    }
    public List<Map<String, Object>> obtenerServiciosXDepartamentoIncluidoSinServicio(int codiDepa) {
        String sql = "SELECT codiDepa,nombDepa,codiServ,cortServ + ' (' + nombServ + ')' as nombServ,cortServ,anulServ FROM view_bart_rrhh_servicio WHERE (codiDepa = ? or codiDepa=0) AND anulServ<>1 ORDER BY codiDepa,nombServ";
        return sigoldJdbc.queryForList(sql, codiDepa);
    }


    public List<Map<String, Object>> seleccionaServicioPorCodigo(Integer codiServ) {
        String sql = "SELECT codiDepa,nombDepa,codiServ,nombServ,cortServ,anulServ FROM view_bart_rrhh_servicio WHERE codiServ = ? ";
        return sigoldJdbc.queryForList(sql, codiServ);
    }

    public int agregarServicio(String nombServ,Integer codiDepa,String cortServ,Integer codiUsua) {
        String sql = "EXEC sp_bart_rrhh_servicio_agregar ?, ?, ?, ?";
        return sigoldJdbc.queryForObject(sql,Integer.class,nombServ,codiDepa,cortServ,codiUsua);
    }

    public int editarServicio(Integer codiServ,String nombServ,Integer codiDepa,String cortServ,Integer anulServ,Integer usuamodi) {
        String sql = "EXEC sp_bart_rrhh_servicio_editar ?, ?, ?, ?, ?, ?";
        return sigoldJdbc.queryForObject(sql,Integer.class,codiServ,nombServ,codiDepa,cortServ,anulServ,usuamodi);
    }

    /*====================== SECCIÓN PARAMETRO ======================*/
    public List<Map<String, Object>> listarParametros(int codiEmpr) {
        String sql = "EXEC [sp_bart_rrhh_parametro_listar] ?";
        return sigoldJdbc.queryForList(sql, codiEmpr);
    }

    public List<Map<String, Object>> seleccionarParametro(int codiPara, int codiEmpr) {
        String sql = "EXEC [sp_bart_rrhh_parametro_seleccionar] ?, ?";
        return sigoldJdbc.queryForList(sql, codiPara, codiEmpr);
    }

    public int modificarParametro(int codiPara, String nombPara, String valuPara, int codiEmpr) {
        String sql = "EXEC [sp_bart_rrhh_parametro_modificar] ?, ?, ?, ?";
        return sigoldJdbc.update(sql, codiPara, nombPara, valuPara, codiEmpr);
    }

    public int toggleParametro(int codiPara, int codiEmpr, String valuPara) {
        return sigoldJdbc.update(
                "EXEC sp_bart_rrhh_parametro_toggle ?, ?, ?",
                codiPara, codiEmpr, valuPara
        );
    }
    /* ====================== SECCIÓN DE CARGOS ====================== */

    public List<Map<String, Object>> obtenerCargos(Integer codiEmpr) {
        String sql = "exec [sp_bart_rrhh_cargo_listar] ?";
        return sigoldJdbc.queryForList(sql, codiEmpr);
    }

    public List<Map<String, Object>> seleccionaCargp(Integer codiCarg) {
        String sql = "exec [sp_bart_rrhh_cargo_seleccionar] ?";

        return sigoldJdbc.queryForList(sql, codiCarg);
    }

    public int agregarCargo(String nombCarg, Integer codiEmpr) {
        String sql = "EXEC sp_bart_rrhh_cargo_agregar ?, ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, nombCarg, codiEmpr);
    }

    public int editarCargo(Integer codiCarg, String nombCarg, Integer codiEmpr) {
        // Agregamos el cuarto parámetro al SQL
        String sql = "EXEC sp_bart_rrhh_cargo_modificar ?, ? , ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiCarg, nombCarg, codiEmpr);
    }

    // NUEVO: cargos por EmpresaId oficial. No modifica métodos antiguos.
    public List<Map<String, Object>> listarCargosEmpresa(String empresaId) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_cargo_empresa_listar ?", empresaId);
    }

    public Map<String, Object> seleccionarCargoEmpresa(Integer codiCarg) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_cargo_empresa_seleccionar ?", codiCarg);
    }

    public Map<String, Object> agregarCargoEmpresa(String nombCarg, String empresaId) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_cargo_empresa_agregar ?, ?", nombCarg, empresaId);
    }

    public Map<String, Object> modificarCargoEmpresa(Integer codiCarg, String nombCarg, String empresaId) {
        return sigoldJdbc.queryForMap("EXEC dbo.sp_bart_rrhh_cargo_empresa_modificar ?, ?, ?", codiCarg, nombCarg, empresaId);
    }

    /*====================== SECCIÓN DE ASIGNACION DE CARGO ======================*/

    public List<Map<String, Object>> obtenerTrabajadoresconCargo() {
        String sql =  "exec [sp_bart_rrhh_personal_cargo_listar] ";
        return sigoldJdbc.queryForList(sql);
    }

    public List<Map<String, Object>> seleccionarTrabajadoresconCargo(Integer codiPers) {
        String sql = "exec [sp_bart_rrhh_personal_cargo_seleccionar] ?";

        return sigoldJdbc.queryForList(sql, codiPers);
    }

    public int asignarTrabajadoresconCargo(Integer codiPers, Integer codiCarg) {
        // Agregamos el cuarto parámetro al SQL
        String sql = "EXEC sp_bart_rrhh_personal_cargo_asignar ?, ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiPers, codiCarg);
    }

    /*====================== SECCIÓN DE CAP ======================*/

    public List<Map<String, Object>> obtenerCAPPorServicio(int codiServ) {
        String sql =  "exec [sp_bart_rrhh_cap_listar] ?";
        return sigoldJdbc.queryForList(sql,codiServ);
    }

    public List<Map<String, Object>> seleccionaCAPPorPersona(Integer codiPers) {
        String sql = "exec [sp_bart_rrhh_cap_seleccionar] ?";

        return sigoldJdbc.queryForList(sql, codiPers);
    }

    public int agregarCAP(int codiPers, int codiServ) {
        String sql = "EXEC [sp_bart_rrhh_cap_agregar] ?, ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiPers, codiServ);
    }

    public int agregarCAPCargo(int  codiServ, int codiCargo) {
        String sql = "EXEC sp_bart_rrhh_cap_agregar_por_cargo ?,?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiServ,codiCargo);
    }

    public int eliminarCAP(int codiPers) {
        String sql = "EXEC [sp_bart_rrhh_cap_eliminar] ?";

        return sigoldJdbc.queryForObject(sql, Integer.class, codiPers);
    }

    /*====================== SECCIÓN DE PERSONA CONTRATO ======================*/

    public List<Map<String, Object>> listarContrato(String empresaId) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_persona_contrato_listar @EmpresaId = ?", empresaId);
    }

    public List<Map<String, Object>> seleccionarContrato(Integer codiCntr) {
        return sigoldJdbc.queryForList("EXEC dbo.sp_bart_rrhh_persona_contrato_seleccionar ?", codiCntr);
    }

    public Map<String, Object> agregarContrato(
            Integer codiPers,
            String numCntr,
            String tipoCntr,
            Integer codiDepa,
            Integer codiCarg,
            Integer numeHora,
            String tipoJorn,
            String modalCntr,
            String fechInic,
            String fechFina,
            Integer usuaCrea,
            String empresaId,
            String empresaIdDest) {

        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_persona_contrato_agregar ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?",
                codiPers,
                numCntr,
                tipoCntr,
                codiDepa,
                codiCarg,
                numeHora,
                tipoJorn,
                modalCntr,
                fechInic,
                fechFina,
                0.00,
                "PEN",
                usuaCrea,
                empresaId,
                empresaIdDest
        );
    }

    public Map<String, Object> modificarContrato(
            Integer codiCntr,
            String numCntr,
            Integer codiDepa,
            Integer codiCarg,
            Integer numeHora,
            String tipoJorn,
            String modalCntr,
            String fechFina,
            Integer usuaModi,
            String empresaId,
            String empresaIdDest) {

        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_persona_contrato_modificar ?,?,?,?,?,?,?,?,?,?,?,?,?",
                codiCntr,
                codiDepa,
                codiCarg,
                numeHora,
                tipoJorn,
                modalCntr,
                fechFina,
                0.00,
                "PEN",
                usuaModi,
                numCntr,
                empresaId,
                empresaIdDest
        );
    }

    public int finalizarContrato(Integer codiCntr, String motivoFin, Integer usuaModi) {
        return sigoldJdbc.queryForObject("EXEC dbo.sp_bart_rrhh_persona_contrato_finalizar ?,?,?",
                Integer.class, codiCntr, motivoFin, usuaModi);
    }

    // Endpoint exclusivo para contratos: no depende del codiEmpr INT legado.
    public List<Map<String, Object>> listarDepartamentosContrato(
            String empresaIdDest) {

        String sql = "EXEC dbo.sp_bart_rrhh_departamento_activos_listar ?";

        return sigoldJdbc.queryForList(sql, empresaIdDest);
    }

    public List<Map<String, Object>> listarCargosContrato(String empresaIdDest) {
        return sigoldJdbc.queryForList(
                "SELECT c.codiCarg, c.nombCarg FROM dbo.bart_rrhh_cargo c " +
                        "INNER JOIN dbo.bart_rrhh_empresa r ON r.codiEmpr = c.codiEmpr " +
                        "WHERE r.EmpresaId = ? ORDER BY c.nombCarg", empresaIdDest);
    }

    public boolean empresaOficialExiste(String empresaId) {
        Integer n = sigoldJdbc.queryForObject(
                "SELECT COUNT(1) FROM dbo.Empresa WHERE EmpresaId = ? AND EmpresaEst = 1",
                Integer.class, empresaId);
        return n != null && n > 0;
    }
    public boolean empresaDestaqueActiva(String empresaId) {
        Integer total = sigoldJdbc.queryForObject(
                "SELECT COUNT(1) FROM dbo.Empresa " +
                        "WHERE EmpresaId = ? AND EmpresaEst = 1 AND EsEmpresaDestaque = 1",
                Integer.class, empresaId
        );
        return total != null && total > 0;
    }

    public boolean departamentoDeEmpresa(Integer codiDepa, String empresaIdDest) {
        Integer n = sigoldJdbc.queryForObject(
                "SELECT COUNT(1) FROM dbo.bart_rrhh_departamento WHERE codiDepa = ? AND EmpresaId = ?",
                Integer.class, codiDepa, empresaIdDest);
        return n != null && n > 0;
    }


    /*====================== SECCIÓN FERIADOS  ======================*/
    public List<Map<String, Object>> listarFeriados(String codiMes) {
        String sql = "EXEC sp_bart_rrhh_asis_feriado_listar ?";
        return sigoldJdbc.queryForList(sql, codiMes);
    }
    public List<Map<String, Object>> seleccionarFeriado(Integer codiFeri) {
        String sql = "EXEC sp_bart_rrhh_asis_feriado_seleccionar ?";
        return sigoldJdbc.queryForList(sql, codiFeri);
    }
    public int agregarFeriado(String fechFeri) {
        String sql = "EXEC sp_bart_rrhh_asis_feriado_agregar ?";
        return sigoldJdbc.queryForObject(
                sql,
                Integer.class,
                fechFeri
        );
    }
    public int modificarFeriado(Integer codiFeri, String fechFeri) {
        String sql = "EXEC sp_bart_rrhh_asis_feriado_modificar ?, ?";
        return sigoldJdbc.queryForObject(
                sql,
                Integer.class,
                codiFeri,
                fechFeri
        );
    }

    /*====================== SECCIÓN VACACIONES  ======================*/

    public List<Map<String, Object>> listarLicencia (
            String empresaId,
            Integer codiPers,
            String anio
    ) {
        String sql = "EXEC sp_bart_rrhh_persona_licencia_listar ?, ?, ?";

        return sigoldJdbc.queryForList(
                sql,
                empresaId,
                codiPers,
                anio
        );
    }

    public int agregarLicencia (
            String empresaId,
            Integer codiPers,
            LocalDate fechLiceIni,
            LocalDate fechLiceFin,
            String cortLice
    ) {
        String sql = "EXEC sp_bart_rrhh_persona_licencia_agregar ?, ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(
                sql,
                Integer.class,
                empresaId,
                codiPers,
                Date.valueOf(fechLiceIni),
                Date.valueOf(fechLiceFin),
                cortLice // ← tipo de licencia
        );
    }



    public int eliminarLicencia (
            String empresaId,
            Integer codiPers,
            LocalDate fechLiceIni,
            LocalDate fechLiceFin
    ) {
        String sql = "EXEC sp_bart_rrhh_persona_licencia_eliminar ?, ?, ?, ?";

        return sigoldJdbc.queryForObject(
                sql,
                Integer.class,
                empresaId,
                codiPers,
                Date.valueOf(fechLiceIni),
                Date.valueOf(fechLiceFin)
        );
    }

    /*====================== SECCIÓN TIPO LICENCIA   ======================*/
    public List<Map<String, Object>> listarTipoLicencia() {

        String sql = "EXEC sp_bart_rrhh_tipo_licencia_listar";

        return sigoldJdbc.queryForList(sql);
    }


    /*====================== SECCIÓN PERSONA AÑO  ======================*/
    public List<Map<String, Object>> listarPersonaAnio(String empresaId, String codiAnio) {
        if (empresaId == null || !empresaId.matches("[0-9]{2}")) {
            throw new IllegalArgumentException("Seleccione un EmpresaId válido de dos dígitos");
        }
        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_persona_anio_listar @EmpresaId = ?, @codiAnio = ?",
                empresaId, codiAnio);
    }


    /*====================== SECCIÓN TIPO DE OBSERVACION ======================*/
    public List<Map<String, Object>> listarTipoObservacion(

    ) {

        String sql = "EXEC dbo.sp_bart_rrhh_observacion_tipo_listar";

        return sigoldJdbc.queryForList(
                sql
        );
    }



    /* =========== HORARIOS AUTORIZADOS POR DEPARTAMENTO =========== */

    public List<Map<String, Object>> listarHorariosDepartamento(Integer codiDepa) {
        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_departamento_horario_listar ?", codiDepa);
    }

    public Map<String, Object> guardarHorariosDepartamento(Integer codiDepa,
                                                           String horariosXml,
                                                           Integer usuario) {
        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_departamento_horario_guardar ?, ?, ?",
                codiDepa, horariosXml, usuario);
    }
    public List<Map<String, Object>> listarHorariosPermitidos(
            Integer codiDepa) {

        String sql =
                "EXEC dbo.sp_bart_rrhh_departamento_horarios_permitidos ?";

        return sigoldJdbc.queryForList(sql, codiDepa);
    }
    /* =====================================================
   MANTENIMIENTO DE EMPRESA MAESTRA - dbo.Empresa
   ===================================================== */

    public List<Map<String, Object>> listarEmpresaMaestra() {
        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_empresa_maestra_listar"
        );
    }

    public Map<String, Object> agregarEmpresaMaestra(
            Map<String, Object> r) {

        String sql = "EXEC dbo.sp_bart_rrhh_empresa_maestra_agregar "
                + "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?";

        return sigoldJdbc.queryForMap(
                sql,
                r.get("EmpresaDescripcion"),
                r.get("EmpresaRazSocial"),
                r.get("EmpresaRUC"),
                r.get("EmpresaDirecc"),
                r.get("EmpresaAbrev"),
                r.get("UsrSistema"),
                r.get("EmpresaTelef01"),
                r.get("EmpresaTelef02"),
                r.get("EmpresaTelef03"),
                r.get("EmpresaFax"),
                r.get("DptoGeoId"),
                r.get("ProvGeoId"),
                r.get("DistGeoId"),
                r.get("EmpresaFicEle"),
                r.get("EmpresaRubro"),
                r.get("EmpresaMail"),
                r.get("EmpFileNameFirma"),
                r.get("EmpRepLegal"),
                r.get("EsEmpresaDestaque"),
                r.get("HabilitadoParaRRHH")
        );
    }

    public Map<String, Object> modificarEmpresaMaestra(
            Map<String, Object> r) {

        String sql = "EXEC dbo.sp_bart_rrhh_empresa_maestra_modificar "
                + "?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?";

        return sigoldJdbc.queryForMap(
                sql,
                r.get("EmpresaId"),
                r.get("EmpresaDescripcion"),
                r.get("EmpresaRazSocial"),
                r.get("EmpresaRUC"),
                r.get("EmpresaDirecc"),
                r.get("EmpresaAbrev"),
                r.get("UsrSistema"),
                r.get("EmpresaTelef01"),
                r.get("EmpresaTelef02"),
                r.get("EmpresaTelef03"),
                r.get("EmpresaFax"),
                r.get("DptoGeoId"),
                r.get("ProvGeoId"),
                r.get("DistGeoId"),
                r.get("EmpresaFicEle"),
                r.get("EmpresaRubro"),
                r.get("EmpresaMail"),
                r.get("EmpFileNameFirma"),
                r.get("EmpRepLegal"),
                r.get("EsEmpresaDestaque"),
                r.get("HabilitadoParaRRHH")
        );
    }
    public Map<String, Object> anularEmpresaMaestra(
            String empresaId, String usuario) {

        return sigoldJdbc.queryForMap(
                "EXEC dbo.sp_bart_rrhh_empresa_maestra_anular ?,?",
                empresaId,
                usuario
        );
    }

/* =====================================================
   UBICACIÓN GEOGRÁFICA
   ===================================================== */

    public List<Map<String, Object>> listarDepartamentosGeo() {

        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_geo_departamentos_listar"
        );
    }

    public List<Map<String, Object>> listarProvinciasGeo(
            String dptoGeoId) {

        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_geo_provincias_listar ?",
                dptoGeoId
        );
    }

    public List<Map<String, Object>> listarDistritosGeo(
            String dptoGeoId, String provGeoId) {

        return sigoldJdbc.queryForList(
                "EXEC dbo.sp_bart_rrhh_geo_distritos_listar ?,?",
                dptoGeoId,
                provGeoId
        );
    }

    /* ====================== PERMISOS DE PROCESAMIENTO ====================== */

    public List<Map<String, Object>> listarUsuariosPermisosProcesamiento() {

        String sql = "EXEC dbo.sp_bart_rrhh_permisos_procesamiento_usuarios";

        return lolfarJdbc.queryForList(sql);
    }

    public List<Map<String, Object>> listarPermisosProcesamiento(
            Integer usecod) {

        String sql = "EXEC dbo.sp_bart_rrhh_permisos_procesamiento_listar ?";

        return sigoldJdbc.queryForList(sql, usecod);
    }

    public Map<String, Object> guardarPermisosProcesamiento(
            Integer usecod,
            String servicios,
            Integer usuario) {

        String sql = "EXEC dbo.sp_bart_rrhh_permisos_procesamiento_guardar ?, ?, ?";

        return sigoldJdbc.queryForMap(
                sql, usecod, servicios, usuario);
    }

    public List<Map<String, Object>> listarServiciosAutorizados(
            Integer usecod) {

        String sql = "EXEC dbo.sp_bart_rrhh_permisos_procesamiento_autorizados ?";

        return sigoldJdbc.queryForList(sql, usecod);
    }

    public boolean esUsuarioAuxRH(Integer usecod) {

        String sql = "SELECT COUNT(*) FROM dbo.usuarios "
                + "WHERE usecod = ? "
                + "AND grucod = 'AUXRH' "
                + "AND estado = 'S'";

        Integer total = lolfarJdbc.queryForObject(
                sql, Integer.class, usecod);

        return total != null && total == 1;
    }

    public boolean esUsuarioSupervisor(Integer usecod) {

        String sql = "SELECT COUNT(*) FROM dbo.usuarios "
                + "WHERE usecod = ? "
                + "AND grucod = 'SUPERV' "
                + "AND estado = 'S'";

        Integer total = lolfarJdbc.queryForObject(
                sql, Integer.class, usecod);

        return total != null && total == 1;
    }
    public boolean esUsuarioAdministradorPermisos(Integer usecod) {

        String sql = "SELECT COUNT(*) FROM dbo.usuarios "
                + "WHERE usecod = ? "
                + "AND grucod IN ('SUPERV', 'JEFRRH') "
                + "AND estado = 'S'";

        Integer total = lolfarJdbc.queryForObject(
                sql, Integer.class, usecod);

        return total != null && total == 1;
    }

    /* Listar usuarios con permisos asignados */
    public List<Map<String, Object>> listarResumenPermisosProcesamiento() {

        String sql = "EXEC dbo.sp_bart_rrhh_permisos_procesamiento_resumen";

        return sigoldJdbc.queryForList(sql);
    }


}
