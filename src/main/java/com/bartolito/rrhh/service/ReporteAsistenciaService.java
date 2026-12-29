package com.bartolito.rrhh.service;

import com.bartolito.rrhh.repository.ReporteAsistenciaRepository;
import com.bartolito.rrhh.util.dto.reporteAsistencia.AsistenciaHorasRequest;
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

    // =========================================
    // RRHH - CALCULO DE HORAS TRABAJADAS
    // =========================================
    public List<Map<String, Object>> listarCalculoHorasTrabajadas(
            String fechaInicio,
            String fechaFin) {

        return repository.listarCalculoHorasTrabajadas(
                fechaInicio,
                fechaFin
        );
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - GUARDAR / ACTUALIZAR
    // =========================================
    public List<Map<String, Object>> saveOrUpdate(AsistenciaHorasRequest request) {
        return repository.saveOrUpdate(request);
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - ACTUALIZAR OBSERVACIÓN
    // =========================================
    public List<Map<String, Object>> actualizarObservacion(
            Integer detalleAsistenciaId,
            String observacion,
            String usuario) {

        return repository.actualizarObservacion(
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

        return repository.cerrar(cabeceraAsistenciaId, usuario);
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - VALIDAR CIERRE
    // =========================================
    public List<Map<String, Object>> validarCierre(String fecha) {
        return repository.validarCierre(fecha);
    }

    // =========================================
    // LISTAR RESUMEN DE ASISTENCIA
    // =========================================
    public List<Map<String, Object>> listarResumen(
            String empresaId,
            String fechaInicio,
            String fechaFin) {

        return repository.listarResumen(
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

        return repository.listarCalculoHorasTrabajadasPrueba(
                fechaInicio,
                fechaFin
        );
    }
}
