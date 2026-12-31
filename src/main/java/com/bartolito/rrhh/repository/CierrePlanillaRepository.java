package com.bartolito.rrhh.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class CierrePlanillaRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // =========================================
    // GUARDAR / ACTUALIZAR CIERRE DE PLANILLA
    // =========================================
    public List<Map<String, Object>> saveOrUpdate(
            Integer cierre_planilla_id,
            String empresaId,
            String fecha_cierre,
            String usuario) {

        String sql = "EXEC dbo.sp_bart_rrhh_cierre_planilla_saveOrUpdate ?, ?, ?, ?";

        return jdbcTemplate.queryForList(
                sql,
                cierre_planilla_id,
                empresaId,
                fecha_cierre,
                usuario
        );
    }

    // =========================================
    // ELIMINAR CIERRE DE PLANILLA
    // =========================================
    public List<Map<String, Object>> eliminar(
            Integer cierre_planilla_id,
            String usuario) {

        String sql = "EXEC dbo.sp_bart_rrhh_cierre_planilla_eliminar ?, ?";

        return jdbcTemplate.queryForList(
                sql,
                cierre_planilla_id,
                usuario
        );
    }

    // =========================================
    // LISTAR CIERRES DE PLANILLA
    // =========================================
    public List<Map<String, Object>> listar(
            String empresaId,
            Integer anio,
            Integer mes,
            Boolean estado) {

        String sql = "EXEC dbo.sp_bart_rrhh_cierre_planilla_listar ?, ?, ?, ?";

        return jdbcTemplate.queryForList(
                sql,
                empresaId,
                anio,
                mes,
                estado
        );
    }
}
