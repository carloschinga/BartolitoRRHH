package com.bartolito.rrhh.controller;

import com.bartolito.rrhh.service.ReporteAsistenciaService;
import com.bartolito.rrhh.util.dto.reporteAsistencia.AsistenciaHorasRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/asistencia")
public class ReporteAsistenciaController {

    @Autowired
    private ReporteAsistenciaService service;

    // =========================================
    // RRHH - REPORTE DE ASISTENCIA
    // =========================================
    @PostMapping("/listar-reporte-asistencia")
    public ResponseEntity<?> listarReporteAsistencia(
            @RequestBody Map<String, Object> params) {

        String fechaInicio = params.get("fechaInicio").toString();
        String fechaFin = params.get("fechaFin").toString();
        String empresaId = params.get("empresaId") != null
                ? params.get("empresaId").toString()
                : null;

        return ResponseEntity.ok(
                service.listarReporteAsistencia(
                        fechaInicio,
                        fechaFin,
                        empresaId
                )
        );
    }

    // =========================================
    // RRHH - LISTAR MARCACIONES
    // =========================================
    @PostMapping("/listar-marcaciones")
    public ResponseEntity<?> listarMarcaciones(
            @RequestBody Map<String, Object> params) {

        String fechaInicio = params.get("fechaInicio").toString();
        String fechaFin = params.get("fechaFin").toString();

        return ResponseEntity.ok(
                service.listarMarcaciones(fechaInicio, fechaFin)
        );
    }

    // =========================================
    // RRHH - CALCULO DE HORAS TRABAJADAS
    // =========================================
    @PostMapping("/listar-calculo-horas-trabajadas")
    public ResponseEntity<?> listarCalculoHorasTrabajadas(
            @RequestBody Map<String, Object> params) {

        String fechaInicio = params.get("fechaInicio").toString();
        String fechaFin = params.get("fechaFin").toString();

        return ResponseEntity.ok(
                service.listarCalculoHorasTrabajadas(
                        fechaInicio,
                        fechaFin
                )
        );
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - GUARDAR / ACTUALIZAR
    // =========================================
    @PostMapping("/save-or-update")
    public ResponseEntity<?> saveOrUpdate(@RequestBody AsistenciaHorasRequest request) {

        return ResponseEntity.ok(service.saveOrUpdate(request));
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - ACTUALIZAR OBSERVACIÓN
    // =========================================
    @PostMapping("/actualizar-observacion")
    public ResponseEntity<?> actualizarObservacion(
            @RequestBody Map<String, Object> params) {

        Integer detalleAsistenciaId = Integer.valueOf(
                params.get("detalle_asistencia_id").toString()
        );

        String observacion = params.get("observacion") != null
                ? params.get("observacion").toString() : null;

        String usuario = params.get("usuario").toString();

        return ResponseEntity.ok(
                service.actualizarObservacion(
                        detalleAsistenciaId,
                        observacion,
                        usuario
                )
        );
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - CERRAR
    // =========================================
    @PostMapping("/cerrar")
    public ResponseEntity<?> cerrar(@RequestBody Map<String, Object> params) {

        Integer cabeceraAsistenciaId = Integer.valueOf(
                params.get("cabecera_asistencia_id").toString()
        );

        String usuario = params.get("usuario").toString();

        return ResponseEntity.ok(
                service.cerrar(cabeceraAsistenciaId, usuario)
        );
    }

    // =========================================
    // RRHH - ASISTENCIA HORAS - VALIDAR CIERRE
    // =========================================
    @PostMapping("/validar-cierre")
    public ResponseEntity<?> validarCierre(@RequestBody Map<String, Object> params) {

        String fecha = params.get("fecha").toString();

        return ResponseEntity.ok(service.validarCierre(fecha));
    }

    // =========================================
    // LISTAR RESUMEN DE ASISTENCIA
    // =========================================
    @PostMapping("/listar-asistencia-resumen")
    public ResponseEntity<?> listarResumen(@RequestBody Map<String, Object> request) {

        String empresaId = (String) request.get("empresaId");
        String fechaInicio = (String) request.get("fechaInicio");
        String fechaFin = (String) request.get("fechaFin");

        return ResponseEntity.ok(
                service.listarResumen(
                        empresaId,
                        fechaInicio,
                        fechaFin
                )
        );
    }

    // =========================================
    // LISTAR CÁLCULO DE HORAS TRABAJADAS (PRUEBA)
    // =========================================
    @PostMapping("/listar-calculo-horas-prueba")
    public ResponseEntity<?> listarCalculoHorasTrabajadasPrueba(
            @RequestBody Map<String, Object> request) {

        String fechaInicio = (String) request.get("fechaInicio");
        String fechaFin = (String) request.get("fechaFin");

        return ResponseEntity.ok(
                service.listarCalculoHorasTrabajadasPrueba(
                        fechaInicio,
                        fechaFin
                )
        );
    }

}
