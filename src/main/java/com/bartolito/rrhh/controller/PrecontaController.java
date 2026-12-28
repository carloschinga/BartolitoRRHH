package com.bartolito.rrhh.controller;

import com.bartolito.rrhh.service.PrecontaService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/precontabilizacion")
public class PrecontaController {

    private final PrecontaService service;

    public PrecontaController(PrecontaService service) {
        this.service = service;
    }

    // =====================================================
    // VALIDACION DE ACCESO
    // =====================================================

    private void acceso(Authentication auth) {

        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no autenticado"
            );
        }
    }

    // =====================================================
    // VALIDACION DE EMPRESA Y PERIODO
    // =====================================================

    private int periodo(String empresa, int periodo) {

        // Empresa SIGOLD 03 = Empresa ERH 02.
        // Red Salud Norte.

        if (!"03".equals(empresa)
                || periodo < 200001
                || periodo > 209912
                || periodo % 100 < 1
                || periodo % 100 > 12) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Empresa o período no válido"
            );
        }

        return periodo;
    }

    // =====================================================
    // VALIDACION DEL TRABAJADOR
    // =====================================================

    private String persona(String personal, boolean requerido) {

        if (personal == null || personal.trim().isEmpty()) {

            if (requerido) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Seleccione trabajador"
                );
            }

            return "";
        }

        personal = personal.trim();

        if (!personal.matches("[0-9]{6}")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Código de trabajador inválido"
            );
        }

        return personal;
    }

    // =====================================================
    // RESPUESTA ESTANDAR
    // =====================================================

    private Map<String, Object> respuestaOk(Object data) {

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("resultado", "ok");
        respuesta.put("data", data);

        return respuesta;
    }

    // =====================================================
    // 1. PLANILLA CALCULADA
    // =====================================================

    @GetMapping("/planilla")
    public Map<String, Object> planilla(
            Authentication auth,
            @RequestParam("empresa") String empresa,
            @RequestParam("periodo") int periodo) {

        acceso(auth);

        int periodoValidado = periodo(empresa, periodo);

        return respuestaOk(
                service.planilla("02", periodoValidado)
        );
    }

    // =====================================================
    // 2. DETALLE DE PLANILLA POR TRABAJADOR
    // =====================================================

    @GetMapping("/detalle")
    public Map<String, Object> detalle(
            Authentication auth,
            @RequestParam("empresa") String empresa,
            @RequestParam("periodo") int periodo,
            @RequestParam("personal") String personal) {

        acceso(auth);

        int periodoValidado = periodo(empresa, periodo);
        String trabajador = persona(personal, true);

        return respuestaOk(
                service.detalle(
                        "02",
                        periodoValidado,
                        trabajador
                )
        );
    }

    // =====================================================
    // 3. DEVENGADOS Y PROVISIONES
    // =====================================================

    @GetMapping("/asiento")
    public Map<String, Object> asiento(
            Authentication auth,
            @RequestParam("empresa") String empresa,
            @RequestParam("periodo") int periodo,
            @RequestParam("tipo") String tipo,
            @RequestParam(
                    value = "personal",
                    defaultValue = ""
            ) String personal) {

        acceso(auth);

        int periodoValidado = periodo(empresa, periodo);

        if (!Arrays.asList(
                "normal",
                "grat",
                "vac",
                "cts"
        ).contains(tipo)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de asiento inválido"
            );
        }

        String trabajador = persona(personal, false);

        return respuestaOk(
                service.asiento(
                        "02",
                        empresa,
                        periodoValidado,
                        tipo,
                        trabajador
                )
        );
    }

    // =====================================================
    // 4. CANCELACIONES DE PLANILLA
    // =====================================================

    @GetMapping("/cancelaciones")
    public Map<String, Object> cancelaciones(
            Authentication auth,
            @RequestParam("empresa") String empresa,
            @RequestParam("periodo") int periodo) {

        acceso(auth);

        int periodoValidado = periodo(empresa, periodo);

        return respuestaOk(
                service.cancelaciones(
                        "02",
                        empresa,
                        periodoValidado
                )
        );
    }
}