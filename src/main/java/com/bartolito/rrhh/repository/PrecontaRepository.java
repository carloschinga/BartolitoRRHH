package com.bartolito.rrhh.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class PrecontaRepository {

    // SIGOLDHOSPITAL: misma conexion que RRHHRepository.
    @Autowired
    @Qualifier("sigoldJdbcTemplate")
    private JdbcTemplate sigoldJdbc;

    // ERH_DES: conexion de planillas.
    @Autowired
    @Qualifier("erhDesJdbcTemplate")
    private JdbcTemplate erhDesJdbc;

    private List<Map<String, Object>> e(String sql, Object... args) {
        return erhDesJdbc.queryForList(sql, args);
    }

    private List<Map<String, Object>> s(String sql, Object... args) {
        return sigoldJdbc.queryForList(sql, args);
    }

    private static final String PERSONA =
            " LEFT JOIN dbo.SGE_Personal p ON p.Cod_empresa=r.Cod_empresa AND p.Cod_personal=r.Cod_personal "+
                    " LEFT JOIN dbo.SGE_Datos_Personales dp ON dp.Cod_tipo_entidad=p.Cod_tipo_entidad AND dp.Cod_entidad=p.Cod_entidad ";
    private static final String NOMBRE = "LTRIM(RTRIM(CONCAT(RTRIM(dp.Apellido_P),' ',RTRIM(dp.Apellido_M),' ',RTRIM(dp.Nombres))))";
    public List<Map<String,Object>> planilla(String empresa,int periodo,String clase) {
        return e("SELECT RTRIM(r.Cod_personal) personal, RTRIM(dp.Numero_docid) dni, "+NOMBRE+" trabajador, "+
                " r.Numero numero,r.Num_periodo numPeriodo,RTRIM(r.cod_afp) afp,RTRIM(r.cod_centro_costo) centroRRHH,"+
                " r.Flg_pago_cuenta pagoCuenta,RTRIM(r.cod_banco_pago) banco,r.cod_moneda_pago moneda,r.Fecha_cese fechaCese,"+
                " CAST(COALESCE(r.montor_mn,r.montor,0) AS decimal(19,2)) remuneraciones,"+
                " CAST(COALESCE(r.montod_mn,r.montod,0)+COALESCE(r.montol_mn,r.montol,0) AS decimal(19,2)) descuentos,"+
                " CAST(COALESCE(r.montoa_mn,r.montoa,0) AS decimal(19,2)) aportes,"+
                " CAST(COALESCE(r.montor_mn,r.montor,0)-COALESCE(r.montod_mn,r.montod,0)-COALESCE(r.montol_mn,r.montol,0) AS decimal(19,2)) neto "+
                " FROM dbo.SGE_Planillas_resumen r "+PERSONA+
                " WHERE r.Cod_empresa=? AND r.Periodo=? AND r.Flg_clase_proceso=? AND r.Flg_proceso='P' AND r.cod_tipo_planilla='01' "+
                " ORDER BY trabajador,r.Numero,r.Num_periodo",empresa,periodo,clase);
    }
    public List<Map<String,Object>> conceptos(String empresa,int periodo) {
        return e("SELECT RTRIM(q.Cod_personal) personal,q.Numero numero,q.Num_periodo numPeriodo,"+
                " RTRIM(q.Concepto) concepto,COALESCE(m.nombre,RTRIM(q.Concepto)) nombre,q.Tipo_concepto tipo,"+
                " CAST(COALESCE(q.monto_mn,q.Monto,0) AS decimal(19,2)) monto,RTRIM(q.Cod_cuenta_cargo) cargo,RTRIM(q.Cod_cuenta_abono) abono,"+
                " q.Flg_imprime_asiento asiento,q.Flg_imprime_boleta boleta "+
                " FROM dbo.SGE_Planillas q OUTER APPLY (SELECT MAX(CAST(Nombre AS nvarchar(250))) nombre FROM dbo.SGE_Conceptos_Master m WHERE m.Concepto=q.Concepto) m"+
                " WHERE q.Cod_empresa=? AND q.Periodo=? AND q.Flg_clase_proceso='B' AND q.Flg_proceso='P' AND q.cod_tipo_planilla='01'"+
                " AND (q.Flg_imprime_boleta='S' OR q.Flg_imprime_asiento='S') ORDER BY q.Cod_personal,q.Numero,q.Num_periodo,q.Concepto",empresa,periodo);
    }
    public List<Map<String,Object>> provisiones(String empresa,int periodo) {
        return e("SELECT RTRIM(q.Cod_personal) personal,RTRIM(dp.Numero_docid) dni,"+NOMBRE+" trabajador,"+
                " q.Numero numero,q.Num_periodo numPeriodo,q.Flg_clase_proceso clase,RTRIM(q.Concepto) concepto,"+
                " CAST(SUM(COALESCE(q.monto_mn,q.Monto,0)) AS decimal(19,2)) monto "+
                " FROM dbo.SGE_Planillas q "+
                " LEFT JOIN dbo.SGE_Personal p ON p.Cod_empresa=q.Cod_empresa AND p.Cod_personal=q.Cod_personal "+
                " LEFT JOIN dbo.SGE_Datos_Personales dp ON dp.Cod_tipo_entidad=p.Cod_tipo_entidad AND dp.Cod_entidad=p.Cod_entidad "+
                " WHERE q.Cod_empresa=? AND q.Periodo=? AND q.cod_tipo_planilla='01' AND ("+
                " (q.Flg_proceso='V' AND ((q.Flg_clase_proceso='N' AND q.Concepto IN('R2005','R2205','R2000','R3032')) OR"+
                " (q.Flg_clase_proceso='T' AND q.Concepto IN('R2100','R2104','R2105')) OR"+
                " (q.Flg_clase_proceso='S' AND q.Concepto IN('R1900','R1904','R1905')))) OR"+
                " (q.Flg_proceso='P' AND q.Flg_clase_proceso='L' AND q.Concepto IN('R3010','R3011','R4011','R4012')))"+
                " GROUP BY q.Cod_personal,dp.Numero_docid,"+NOMBRE+",q.Numero,q.Num_periodo,q.Flg_clase_proceso,q.Concepto"+
                " ORDER BY trabajador,q.Numero,q.Num_periodo,q.Concepto",empresa,periodo);
    }
    public List<Map<String,Object>> catalogo() {
        return s("SELECT RTRIM(a.TipConPllaId) tipo,RTRIM(a.ConPllaId) codigo, "+
                " COUNT(DISTINCT CONCAT(RTRIM(a.CuentaId),RTRIM(a.SubCtaId),RTRIM(a.DivisioId),RTRIM(a.SubDivId))) cantidad,"+
                " MIN(CONCAT(RTRIM(a.CuentaId),RTRIM(a.SubCtaId),RTRIM(a.DivisioId),RTRIM(a.SubDivId))) cuenta "+
                " FROM dbo.SubDivisionariaYConceptoPlanilla a GROUP BY a.TipConPllaId,a.ConPllaId");
    }
    public List<Map<String,Object>> auxiliares() {
        return s("SELECT RTRIM(TrabId) dni,COUNT(DISTINCT CtaCteId) cantidad,MIN(CtaCteId) auxiliar "+
                " FROM dbo.TrabajadorYCuentaCorriente GROUP BY TrabId");
    }
    public List<Map<String,Object>> centros(String empresa,int periodo) {
        return s("WITH H AS (SELECT DISTINCT RTRIM(TrabId) dni,ProcId,ActivId,TareaId,ActivoId,ProdId,CenCostResp "+
                        " FROM dbo.CostoManoObraDetalle WHERE EmpresaId=? AND CostMOCabAno=? AND CostMOCabMes=? "+
                        " AND TipPllaId='01' AND MovConId=31 AND SubMovId=1), "+
                        " X AS (SELECT *, 'HISTORICO' origen FROM H UNION ALL "+
                        " SELECT DISTINCT RTRIM(t.TrabId),t.ProcId,t.ActivId,t.TareaId,t.ActivoId,t.ProdId,t.CenCostResp,'ACTUAL' "+
                        " FROM dbo.CentroCostoPorTrabajador t WHERE NOT EXISTS(SELECT 1 FROM H h WHERE h.dni=RTRIM(t.TrabId))) "+
                        " SELECT x.dni,COUNT(*) cantidad,MIN(RTRIM(x.CenCostResp)) centro,"+
                        " MIN(CONCAT(RTRIM(c.CuentaId),RTRIM(c.SubCtaId),RTRIM(c.DivisioId))) prefijo,MIN(x.origen) origen,"+
                        " COUNT(c.ProcId) encontrados FROM X x LEFT JOIN dbo.CentroCosto c "+
                        " ON c.ProcId=x.ProcId AND c.ActivId=x.ActivId AND c.TareaId=x.TareaId AND c.ActivoId=x.ActivoId"+
                        " AND c.ProdId=x.ProdId AND c.CenCostResp=x.CenCostResp GROUP BY x.dni",
                empresa,String.valueOf(periodo/100),String.format(java.util.Locale.ROOT,"%02d",periodo%100));
    }
    public List<Map<String,Object>> historico(String empresa,int periodo,int sub) {
        return s("SELECT c.DiaCabCompId asiento,CONVERT(varchar(10),c.DiaCabFec,23) fecha,CAST(c.DiaCabGlosa AS nvarchar(500)) glosaAsiento,"+
                        " d.DiaDetItem item,d.CtaCteId auxiliar,RTRIM(d.CenCostResp) centro,"+
                        " CASE WHEN RTRIM(d.CuentaId) IN ('79','92') OR EXISTS(SELECT 1 FROM dbo.DiarioDetalleDestino x WHERE x.DiaCabCompId=d.DiaCabCompId AND x.DiaDetItem=d.DiaDetItem) THEN 'DESTINO' ELSE 'NATURALEZA' END tipo,"+
                        " CONCAT(RTRIM(d.CuentaId),RTRIM(d.SubCtaId),RTRIM(d.DivisioId),RTRIM(d.SubDivId)) cuenta,"+
                        " CAST(d.DiaDetTexOpe AS nvarchar(500)) glosa,d.DiaDetDebe debe,d.DiaDetHaber haber"+
                        " FROM dbo.DiarioCabecera c JOIN dbo.DiarioDetalle d ON d.DiaCabCompId=c.DiaCabCompId"+
                        " WHERE c.EmpresaId=? AND c.DiaCabAno=? AND c.DiaCabMes=? AND c.MovConId=31 AND c.SubMovId=? ORDER BY c.DiaCabCompId,d.DiaDetItem",
                empresa,periodo/100,periodo%100,sub);
    }
    public List<Map<String,Object>> pagos(String empresa,int periodo) {
        // Historial de cancelaciones registradas en Diario. No representa por sí solo un abono confirmado por el banco.
        return s("SELECT c.DiaCabCompId asiento,CONVERT(varchar(10),c.DiaCabFec,23) fecha,CAST(c.DiaCabGlosa AS nvarchar(500)) glosaAsiento,"+
                        " c.MovConId libro,c.SubMovId sublibro,d.DiaDetItem item,d.CtaCteId auxiliar,d.DiaDetMovRefCabId movimiento,"+
                        " CONCAT(RTRIM(d.CuentaId),RTRIM(d.SubCtaId),RTRIM(d.DivisioId),RTRIM(d.SubDivId)) cuenta,"+
                        " CAST(d.DiaDetTexOpe AS nvarchar(500)) glosa,d.DiaDetDebe debe,d.DiaDetHaber haber"+
                        " FROM dbo.DiarioCabecera c JOIN dbo.DiarioDetalle d ON d.DiaCabCompId=c.DiaCabCompId"+
                        " WHERE c.EmpresaId=? AND c.DiaCabAno=? AND c.DiaCabMes=? AND ("+
                        " (c.MovConId=1 AND (CAST(c.DiaCabGlosa AS nvarchar(500)) LIKE '%SUELDO%' OR CAST(c.DiaCabGlosa AS nvarchar(500)) LIKE '%QUINCENA%'"+
                        " OR CAST(c.DiaCabGlosa AS nvarchar(500)) LIKE '%HABERES%' OR CAST(c.DiaCabGlosa AS nvarchar(500)) LIKE '%REMUNERACION%'))"+
                        " OR (c.MovConId=31 AND c.SubMovId IN(5,17))) ORDER BY c.DiaCabFec,c.DiaCabCompId,d.DiaDetItem",
                empresa,periodo/100,periodo%100);
    }
}
