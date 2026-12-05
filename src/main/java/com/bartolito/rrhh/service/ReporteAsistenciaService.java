package com.bartolito.rrhh.service;

import com.bartolito.rrhh.repository.ReporteAsistenciaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReporteAsistenciaService {

    @Autowired
    private ReporteAsistenciaRepository repository;

    // =========================================
    // RRHH - REPORTE DE ASISTENCIA
    // =========================================
    public List<Map<String, Object>> listarReporteAsistencia(
            String fechaInicio,
            String fechaFin,
            String empresaId) {

        return repository.listarReporteAsistencia(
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

        return repository.listarMarcaciones(
                fechaInicio,
                fechaFin
        );
    }
}
