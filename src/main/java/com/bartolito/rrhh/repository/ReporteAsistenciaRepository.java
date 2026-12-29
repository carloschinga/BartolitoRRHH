package com.bartolito.rrhh.repository;

import com.bartolito.rrhh.util.dto.reporteAsistencia.AsistenciaHorasRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ReporteAsistenciaRepository {

    @Autowired
    @Qualifier("erhJdbcTemplate")
    private JdbcTemplate erhJdbc;

    @Autowired
    @Qualifier("sigoldJdbcTemplate")
    private JdbcTemplate sigolJdbc;

    // =========================================
    // RRHH - REPORTE DE ASISTENCIA
    // =========================================
    public List<Map<String, Object>> listarReporteAsistencia(
            String fechaInicio,
            String fechaFin,
            String empresaId) {

        String sql = "EXEC sp_bart_ins_rrhh_reporte_asistencia ?, ?, ?";

        return erhJdbc.queryForList(
                sql,
                fechaInicio,
                fechaFin,
                empresaId
        );
    }

    // =========================================
    // RRHH - LISTAR MARCACIONES
    // =========================================
    public List<Map<String, Object>> listarMarcaciones(
            String fechaInicio,
            String fechaFin) {

        String sql = "EXEC sp_bart_ins_rrhh_marcaciones ?, ?";

        return sigolJdbc.queryForList(
                sql,
                fechaInicio,
                fechaFin
        );
    }

    // =========================================
    // RRHH - CALCULO DE HORAS TRABAJADAS
    // =========================================
    public List<Map<String, Object>> listarCalculoHorasTrabajadas(
            String fechaInicio,
            String fechaFin) {

        String sql = "EXEC sp_bart_rrhh_calculo_horas_trabajadas_listar ?, ?";

        return sigolJdbc.queryForList(
                sql,
                fechaInicio,
                fechaFin
        );
    }


    // =========================================
    // RRHH - ASISTENCIA HORAS - GUARDAR / ACTUALIZAR
    // =========================================
    public List<Map<String, Object>> saveOrUpdate(AsistenciaHorasRequest request) {

        String sql = "EXEC sp_bart_rrhh_asistencia_horas_save_or_update ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?";

        return sigolJdbc.queryForList(
                sql,
                request.getFecha(),
                request.getCodiPers(),
                request.getDni(),
                request.getPersona(),
                request.getNumero_horas(),
                request.getIngreso(),
                request.getSalida(),
                request.getTiempo_real(),
                request.getHoras_normales(),
                request.getHora_doble_feriado(),
                request.getHora_doble_descanso(),
                request.getHora_nocturno(),
                request.getHora_extra_25(),
                request.getHora_extra_35(),
                request.getObservacion(),
                request.getUsuario()
        );
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - ACTUALIZAR OBSERVACIÓN
    // =========================================
    public List<Map<String, Object>> actualizarObservacion(
            Integer detalleAsistenciaId,
            String observacion,
            String usuario) {

        String sql = "EXEC sp_bart_rrhh_asistencia_horas_observacion_actualizar ?, ?, ?";

        return sigolJdbc.queryForList(
                sql,
                detalleAsistenciaId,
                observacion,
                usuario
        );
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - CERRAR
    // =========================================
    public List<Map<String, Object>> cerrar(
            Integer cabeceraAsistenciaId,
            String usuario) {

        String sql = "EXEC sp_bart_rrhh_asistencia_horas_cerrar ?, ?";

        return sigolJdbc.queryForList(sql, cabeceraAsistenciaId, usuario);
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - VALIDAR CIERRE
    // =========================================
    public List<Map<String, Object>> validarCierre(String fecha) {

        String sql = "EXEC sp_bart_rrhh_asistencia_horas_validar_cierre ?";

        return sigolJdbc.queryForList(sql, fecha);
    }

    // =========================================
    // LISTAR RESUMEN DE ASISTENCIA
    // =========================================
    public List<Map<String, Object>> listarResumen(
            String empresaId,
            String fechaInicio,
            String fechaFin) {

        String sql = "EXEC dbo.sp_bart_rrhh_asistencia_resumen_listar ?, ?, ?";

        return sigolJdbc.queryForList(
                sql,
                empresaId,
                fechaInicio,
                fechaFin
        );
    }

    // =========================================
    // LISTAR CÁLCULO DE HORAS TRABAJADAS (PRUEBA)
    // =========================================
    public List<Map<String, Object>> listarCalculoHorasTrabajadasPrueba(
            String fechaInicio,
            String fechaFin) {

        String sql = "EXEC dbo.sp_bart_rrhh_calculo_horas_trabajadas_listar_prueba ?, ?";

        return sigolJdbc.queryForList(
                sql,
                fechaInicio,
                fechaFin
        );
    }
}
