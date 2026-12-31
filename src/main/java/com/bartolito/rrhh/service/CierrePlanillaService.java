package com.bartolito.rrhh.service;

import com.bartolito.rrhh.repository.CierrePlanillaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CierrePlanillaService {

    @Autowired
    private CierrePlanillaRepository cierrePlanillaRepository;

    // =========================================
    // GUARDAR / ACTUALIZAR CIERRE DE PLANILLA
    // =========================================
    public List<Map<String, Object>> saveOrUpdate(
            Integer cierre_planilla_id,
            String empresaId,
            String fecha_cierre,
            String usuario) {

        return cierrePlanillaRepository.saveOrUpdate(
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

        return cierrePlanillaRepository.eliminar(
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

        return cierrePlanillaRepository.listar(
                empresaId,
                anio,
                mes,
                estado
        );
    }
}
