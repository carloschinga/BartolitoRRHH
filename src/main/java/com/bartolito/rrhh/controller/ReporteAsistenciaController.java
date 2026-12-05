package com.bartolito.rrhh.controller;

import com.bartolito.rrhh.service.ReporteAsistenciaService;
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
}
