package com.bartolito.rrhh.controller;


import com.bartolito.rrhh.service.CierrePlanillaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/cierre")
public class CierrePlanillaController {

    @Autowired
    private CierrePlanillaService cierrePlanillaService;

    // =========================================
    // GUARDAR / ACTUALIZAR CIERRE DE PLANILLA
    // =========================================
    @PostMapping("/save-or-update")
    public ResponseEntity<?> saveOrUpdate(@RequestBody Map<String, Object> request) {

        Integer cierre_planilla_id = request.get("cierre_planilla_id") != null
                ? Integer.valueOf(request.get("cierre_planilla_id").toString())
                : null;

        String empresaId = request.get("empresaId") != null
                ? request.get("empresaId").toString()
                : null;

        String fecha_cierre = request.get("fecha_cierre") != null
                ? request.get("fecha_cierre").toString()
                : null;

        String usuario = request.get("usuario") != null
                ? request.get("usuario").toString()
                : null;

        return ResponseEntity.ok(
                cierrePlanillaService.saveOrUpdate(
                        cierre_planilla_id,
                        empresaId,
                        fecha_cierre,
                        usuario
                )
        );
    }

    // =========================================
    // ELIMINAR CIERRE DE PLANILLA
    // =========================================
    @PostMapping("/eliminar")
    public ResponseEntity<?> eliminar(@RequestBody Map<String, Object> request) {

        Integer cierre_planilla_id = request.get("cierre_planilla_id") != null
                ? Integer.valueOf(request.get("cierre_planilla_id").toString())
                : null;

        String usuario = request.get("usuario") != null
                ? request.get("usuario").toString()
                : null;

        return ResponseEntity.ok(
                cierrePlanillaService.eliminar(
                        cierre_planilla_id,
                        usuario
                )
        );
    }

    // =========================================
    // LISTAR CIERRES DE PLANILLA
    // =========================================
    @PostMapping("/listar")
    public ResponseEntity<?> listar(@RequestBody Map<String, Object> request) {

        String empresaId = request.get("empresaId") != null
                ? request.get("empresaId").toString()
                : null;

        Integer anio = request.get("anio") != null
                ? Integer.valueOf(request.get("anio").toString())
                : null;

        Integer mes = request.get("mes") != null
                ? Integer.valueOf(request.get("mes").toString())
                : null;

        Boolean estado = request.get("estado") != null
                ? Boolean.valueOf(request.get("estado").toString())
                : null;

        return ResponseEntity.ok(
                cierrePlanillaService.listar(
                        empresaId,
                        anio,
                        mes,
                        estado
                )
        );
    }
}
