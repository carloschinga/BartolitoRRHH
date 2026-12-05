package com.bartolito.rrhh.repository;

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
}
