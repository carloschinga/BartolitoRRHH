package com.bartolito.rrhh.controller;

import com.bartolito.rrhh.service.MaestrasService;
import com.bartolito.rrhh.service.RRHHService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import javax.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MaestrasController {
    private final MaestrasService service;
    private final RRHHService rrhhService;
    private Map<String, Object> response;

    public MaestrasController(MaestrasService service,RRHHService rrhhService) {

        this.service = service;
        this.rrhhService = rrhhService;
    }

    /* ====================== SECCIÓN EMPRESA ====================== */

    @GetMapping("/empresas/origen/listar")
    public ResponseEntity<?> listarEmpresasOrigen() {

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", Map.of(
                        "empresas", service.listarEmpresasOrigen()
                )
        ));
    }
    @GetMapping("/empresas/listar")
    public ResponseEntity<Map<String, Object>> obtenerEmpresa() {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result = service.listarEmpresasDeDestaque();

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("empresas", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar empresas");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }


    @GetMapping("/empresas/seleccionar/{codiEmpr}")
    public ResponseEntity<Map<String, Object>> seleccionarEmpresaPorCodigo(
            @PathVariable Integer codiEmpr) {

        Map<String, Object> empresaData = service.seleccionarEmpresaPorCodigo(codiEmpr);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("empresa", empresaData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/empresas/maestro/listar")
    public ResponseEntity<Map<String, Object>> listarEmpresasMaestras() {
        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", Map.of("empresas", service.listarEmpresasMaestras())
        ));
    }

    @PostMapping("/empresas/agregar")
    public ResponseEntity<Map<String, Object>> agregar(@RequestBody Map<String, Object> r) {
        String empresaId = (String) r.get("empresaId");
        if (empresaId == null || !empresaId.matches("[0-9]{2}")) {
            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", "Seleccione un EmpresaId válido de dos dígitos"
            ));
        }
        int id = service.agregarEmpresa(
                (String) r.get("empresaId"),
                (String) r.get("rangEntrPrev"),
                (String) r.get("rangEntrPost"),
                (String) r.get("rangSaliPrev"),
                (String) r.get("rangSaliPost"),
                (String) r.get("toleEntrPrev"),
                (String) r.get("toleEntrPost"),
                (String) r.get("toleSaliPrev"),
                (String) r.get("toleSaliPost")
        );

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "nuevoId", id
        ));
    }


    @PostMapping("/empresas/modificar")
    public ResponseEntity<?> modificar(@RequestBody Map<String, String> r) {

        String empresaId = r.get("empresaId");

        if (empresaId == null || empresaId.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", "Debe seleccionar una empresa"
            ));
        }

        Integer codiEmpr = null;

        String codigo = r.get("codiEmpr");

        if (codigo != null && !codigo.trim().isEmpty()) {
            codiEmpr = Integer.parseInt(codigo.trim());
        }

        Map<String, Object> resultado = service.modificarEmpresa(
                codiEmpr,
                r.get("nombEmpr"),
                r.get("rangEntrPrev"),
                r.get("rangEntrPost"),
                r.get("rangSaliPrev"),
                r.get("rangSaliPost"),
                r.get("toleEntrPrev"),
                r.get("toleEntrPost"),
                r.get("toleSaliPrev"),
                r.get("toleSaliPost"),
                empresaId.trim()
        );

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "mensaje", "Configuración guardada correctamente",
                "data", resultado
        ));
    }



    @GetMapping("/empresa-service/listar")
    public ResponseEntity<Map<String, Object>> listarEmpresaService() {
        return ResponseEntity.ok(Map.of("resultado", "ok",
                "data", Map.of("empresasService", service.listarEmpresaService())));
    }

    @PostMapping("/empresa-service/agregar")
    public ResponseEntity<Map<String, Object>> agregarEmpresaService(@RequestBody Map<String, Object> body) {
        try {
            Object valor = body.get("nombEmprServ");
            Map<String, Object> r = service.agregarEmpresaService(valor == null ? null : valor.toString());
            int resultado = ((Number) r.get("resultado")).intValue();
            if (resultado != 1) {
                return ResponseEntity.badRequest().body(Map.of("resultado", "error",
                        "mensaje", String.valueOf(r.getOrDefault("mensaje", "No se pudo registrar la empresa Service"))));
            }
            return ResponseEntity.ok(Map.of("resultado", "ok", "mensaje", "Empresa Service registrada correctamente"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("resultado", "error", "mensaje", "Error al registrar la empresa Service"));
        }
    }

    @PutMapping("/empresa-service/modificar")
    public ResponseEntity<Map<String, Object>> modificarEmpresaService(@RequestBody Map<String, Object> body) {
        try {
            Object codigo = body.get("codiEmprServ");
            Integer id = codigo == null ? null : Integer.valueOf(codigo.toString());
            Object valor = body.get("nombEmprServ");
            Map<String, Object> r = service.modificarEmpresaService(id, valor == null ? null : valor.toString());
            int resultado = ((Number) r.get("resultado")).intValue();
            if (resultado != 1) {
                return ResponseEntity.badRequest().body(Map.of("resultado", "error",
                        "mensaje", String.valueOf(r.getOrDefault("mensaje", "No se pudo modificar la empresa Service"))));
            }
            return ResponseEntity.ok(Map.of("resultado", "ok", "mensaje", "Empresa Service modificada correctamente"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("resultado", "error", "mensaje", "Error al modificar la empresa Service"));
        }
    }

    private Integer codigoOpcional(Map<String, Object> body, String campo) {
        Object valor = body.get(campo);
        if (valor == null || valor.toString().trim().isEmpty()) return null;
        return Integer.valueOf(valor.toString());
    }

    /* ====================== SECCIÓN DEPARTAMENTO ====================== */
    @GetMapping("/departamentos/listar/{codiEmpr}")
    public ResponseEntity<Map<String, Object>> obtenerDepartamento(@PathVariable Integer codiEmpr) {

        try {
            List<Map<String, Object>> result = service.obtenerDepartamentoPorEmpresa(codiEmpr);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("departamentos", result);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 2. SI FALLA: Imprimimos el error completo en la consola (Importante para ti)
            e.printStackTrace();

            // 3. Devolvemos el mensaje de error a Postman
            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar empresas");
            // Aquí enviamos el error técnico real:
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/departamentos/seleccionar/{codiDepa}")
    public ResponseEntity<Map<String, Object>> seleccionarDepartamentosPorCodigo(@PathVariable Integer codiDepa) {

        Map<String, Object> horarioData = service.seleccionarDepartamentoPorCodigo(codiDepa);

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("departamentos", horarioData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/departamentos/agregar")
    public ResponseEntity<Map<String, Object>> agregarDepartamentos(@RequestBody Map<String, String> requestBody) {

        String nombDepa = requestBody.get("nombDepa").toString();
        int codiEmpr = Integer.parseInt(requestBody.get("codiEmpr"));

        int nuevoId = service.agregarDepartamento(nombDepa, codiEmpr);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Departamento guardado exitosamente.");
        response.put("nuevoId", nuevoId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/departamentos/modificar")
    public ResponseEntity<Map<String, Object>> modificarDepartamentos(@RequestBody Map<String, String> requestBody) {

        int codiDepa = Integer.parseInt(requestBody.get("codiDepa"));
        String nombDepa = requestBody.get("nombDepa").toString();
        int codiEmpr = Integer.parseInt(requestBody.get("codiEmpr"));
        Boolean teneActv= Boolean.parseBoolean(requestBody.get("teneActv"));

        service.modificarDepartamento(codiDepa, nombDepa, codiEmpr, teneActv);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Departamento modificado exitosamente.");

        return ResponseEntity.ok(response);
    }

    // NUEVOS endpoints exclusivos del mantenimiento de departamentos con EmpresaId oficial.
    @GetMapping("/departamentos/empresa/listar/{empresaId}")
    public ResponseEntity<Map<String, Object>> listarDepartamentosEmpresa(@PathVariable String empresaId) {
        try {
            return ResponseEntity.ok(Map.of("resultado", "ok",
                    "data", Map.of("departamentos", service.listarDepartamentosEmpresa(empresaId))));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    @GetMapping("/departamentos/empresa/seleccionar/{codiDepa}")
    public ResponseEntity<Map<String, Object>> seleccionarDepartamentoEmpresa(@PathVariable Integer codiDepa) {
        try {
            return ResponseEntity.ok(Map.of("resultado", "ok",
                    "data", Map.of("departamentos", service.seleccionarDepartamentoEmpresa(codiDepa))));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    @PostMapping("/departamentos/empresa/agregar")
    public ResponseEntity<Map<String, Object>> agregarDepartamentoEmpresa(@RequestBody Map<String, Object> body) {
        try {
            Map<String, Object> fila = service.agregarDepartamentoEmpresa(
                    valorTextoDepartamento(body, "nombDepa"), valorTextoDepartamento(body, "empresaId"),
                    valorBooleanoDepartamento(body, "teneActv", false));
            return respuestaDepartamentoEmpresa(fila, "Departamento registrado correctamente");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    @PostMapping("/departamentos/empresa/modificar")
    public ResponseEntity<Map<String, Object>> modificarDepartamentoEmpresa(@RequestBody Map<String, Object> body) {
        try {
            Integer id = Integer.valueOf(valorTextoDepartamento(body, "codiDepa"));
            Map<String, Object> fila = service.modificarDepartamentoEmpresa(id,
                    valorTextoDepartamento(body, "nombDepa"), valorTextoDepartamento(body, "empresaId"),
                    valorBooleanoDepartamento(body, "teneActv", null));
            return respuestaDepartamentoEmpresa(fila, "Departamento modificado correctamente");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    private String valorTextoDepartamento(Map<String, Object> body, String clave) {
        Object valor = body.get(clave);
        return valor == null ? null : valor.toString();
    }

    private Boolean valorBooleanoDepartamento(Map<String, Object> body, String clave, Boolean defecto) {
        Object valor = body.get(clave);
        if (valor == null) return defecto;
        String texto = valor.toString();
        if ("true".equalsIgnoreCase(texto) || "1".equals(texto)) return true;
        if ("false".equalsIgnoreCase(texto) || "0".equals(texto)) return false;
        throw new IllegalArgumentException("Estado del departamento inválido");
    }

    private ResponseEntity<Map<String, Object>> respuestaDepartamentoEmpresa(Map<String, Object> fila, String mensaje) {
        Object valor = fila.get("resultado");
        if (!(valor instanceof Number) || ((Number) valor).intValue() != 1) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error",
                    "mensaje", String.valueOf(fila.getOrDefault("mensaje", "No se pudo guardar el departamento"))));
        }
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("resultado", "ok");
        respuesta.put("mensaje", String.valueOf(fila.getOrDefault("mensaje", mensaje)));
        if (fila.get("nuevoId") != null) respuesta.put("nuevoId", fila.get("nuevoId"));
        return ResponseEntity.ok(respuesta);
    }

    /* ====================== SECCIÓN SERVICIO ====================== */
    @GetMapping("/servicios/listar/{codiDepa}")
    public ResponseEntity<Map<String, Object>> obtenerServicios(@PathVariable Integer codiDepa) {

        try {
            List<Map<String, Object>> result = service.obtenerServiciosPorDepartamento(codiDepa);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("servicios", result);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            e.printStackTrace();

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar servicios");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/servicios/listarIncluidoSinServicio/{codiDepa}")
    public ResponseEntity<Map<String, Object>> obtenerServiciosXDepartamentoIncluidoSinServicio(@PathVariable Integer codiDepa) {

        try {
            List<Map<String, Object>> result = service.obtenerServiciosXDepartamentoIncluidoSinServicio(codiDepa);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("servicios", result);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            e.printStackTrace();

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar servicios");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/servicios/seleccionar/{codiServ}")
    public ResponseEntity<Map<String, Object>> seleccionarServiciosPorCodigo(@PathVariable Integer codiServ) {

        Map<String, Object> servicioData = service.seleccionarServiciosPorCodigo(codiServ);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("servicio", servicioData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/servicios/agregar")
    public ResponseEntity<Map<String, Object>> agregarServicios(@RequestBody Map<String, String> requestBody) {

        String nombServ = requestBody.get("nombServ");
        String cortServ = requestBody.get("cortServ");
        int codiDepa = Integer.parseInt(requestBody.get("codiDepa"));
        int codiUsua = Integer.parseInt(requestBody.get("codiUsua"));

        int nuevoId = service.agregarServicio(nombServ, codiDepa, cortServ, codiUsua);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Servicio guardado exitosamente.");
        response.put("nuevoId", nuevoId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/servicios/modificar")
    public ResponseEntity<Map<String, Object>> modificarServicios(@RequestBody Map<String, String> requestBody) {

        int codiServ = Integer.parseInt(requestBody.get("codiServ"));
        String nombServ = requestBody.get("nombServ");
        String cortServ = requestBody.get("cortServ");
        int codiDepa = Integer.parseInt(requestBody.get("codiDepa"));
        int anulServ = Integer.parseInt(requestBody.get("anulServ"));
        int usuamodi = Integer.parseInt(requestBody.get("usuamodi"));

        service.editarServicio(codiServ, nombServ, codiDepa, cortServ, anulServ, usuamodi);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Servicio modificado exitosamente.");

        return ResponseEntity.ok(response);
    }

    /* ====================== SECCIÓN CARGO ====================== */
    @GetMapping("/cargos/listar/{codiEmpr}")
    public ResponseEntity<Map<String, Object>> obtenerCargos(@PathVariable Integer codiEmpr) {

        try {
            List<Map<String, Object>> result = service.obtenerCargos(codiEmpr);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("cargos", result);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 2. SI FALLA: Imprimimos el error completo en la consola (Importante para ti)
            e.printStackTrace();

            // 3. Devolvemos el mensaje de error a Postman
            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar empresas");
            // Aquí enviamos el error técnico real:
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/cargos/seleccionar/{codiCarg}")
    public ResponseEntity<Map<String, Object>> seleccionarCargoPorCodigo(@PathVariable Integer codiCarg) {

        Map<String, Object> horarioData = service.seleccionarCargosPorCodigo(codiCarg);

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("cargo", horarioData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/cargos/agregar")
    public ResponseEntity<Map<String, Object>> agregarCargo(@RequestBody Map<String, String> requestBody) {

        String nombCarg = requestBody.get("nombCarg").toString();
        Integer codiEmpr=Integer.parseInt(requestBody.get("codiEmpr").toString());

        int nuevoId = service.agregarCargo(nombCarg,codiEmpr);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Cargo guardado exitosamente.");
        response.put("nuevoId", nuevoId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/cargos/modificar")
    public ResponseEntity<Map<String, Object>> modificarCargo(@RequestBody Map<String, String> requestBody) {

        int codiCarg = Integer.parseInt(requestBody.get("codiCarg"));
        String nombCarg = requestBody.get("nombCarg").toString();
        int codiEmpr = Integer.parseInt(requestBody.get("codiEmpr"));

        service.modificarCargo(codiCarg, nombCarg, codiEmpr);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Cargo modificado exitosamente.");

        return ResponseEntity.ok(response);
    }
    // NUEVO: endpoints exclusivos para Cargos con EmpresaId oficial.
    // Se conservan intactos /cargos/listar, /cargos/agregar, /cargos/modificar y /cargos/seleccionar.
    @GetMapping("/cargos/empresa/listar/{empresaId}")
    public ResponseEntity<Map<String, Object>> listarCargosEmpresa(@PathVariable String empresaId) {
        try {
            return ResponseEntity.ok(Map.of("resultado", "ok", "data",
                    Map.of("cargos", service.listarCargosEmpresa(empresaId))));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    @GetMapping("/cargos/empresa/seleccionar/{codiCarg}")
    public ResponseEntity<Map<String, Object>> seleccionarCargoEmpresa(@PathVariable Integer codiCarg) {
        try {
            return ResponseEntity.ok(Map.of("resultado", "ok", "data",
                    Map.of("cargo", service.seleccionarCargoEmpresa(codiCarg))));
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return ResponseEntity.status(404).body(Map.of("resultado", "error", "mensaje", "Cargo no encontrado"));
        }
    }

    @PostMapping("/cargos/empresa/agregar")
    public ResponseEntity<Map<String, Object>> agregarCargoEmpresa(@RequestBody Map<String, String> body) {
        try {
            Map<String, Object> fila = service.agregarCargoEmpresa(body.get("nombCarg"), body.get("empresaId"));
            if (!(fila.get("resultado") instanceof Number) || ((Number) fila.get("resultado")).intValue() != 1)
                return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje",
                        String.valueOf(fila.getOrDefault("mensaje", "No se pudo registrar el cargo"))));
            return ResponseEntity.ok(Map.of("resultado", "ok", "mensaje", "Cargo guardado exitosamente.",
                    "nuevoId", fila.get("nuevoId")));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    @PostMapping("/cargos/empresa/modificar")
    public ResponseEntity<Map<String, Object>> modificarCargoEmpresa(@RequestBody Map<String, String> body) {
        try {
            Integer id = Integer.valueOf(body.get("codiCarg"));
            Map<String, Object> fila = service.modificarCargoEmpresa(id, body.get("nombCarg"), body.get("empresaId"));
            if (!(fila.get("resultado") instanceof Number) || ((Number) fila.get("resultado")).intValue() != 1)
                return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje",
                        String.valueOf(fila.getOrDefault("mensaje", "No se pudo modificar el cargo"))));
            return ResponseEntity.ok(Map.of("resultado", "ok", "mensaje", "Cargo modificado exitosamente."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    /*====================== SECCIÓN PARAMETRO ======================*/

    @GetMapping("/parametros/listar/{codiEmpr}")
    public ResponseEntity<Map<String, Object>> listarParametros(
            @PathVariable Integer codiEmpr) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result = service.listarParametros(codiEmpr);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("parametros", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar parámetros");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/parametros/seleccionar/{codiEmpr}/{codiPara}")
    public ResponseEntity<Map<String, Object>> seleccionarParametro(
            @PathVariable Integer codiEmpr,
            @PathVariable Integer codiPara) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> parametroData =
                    service.seleccionarParametro(codiPara, codiEmpr);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("parametro", parametroData);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar seleccionar el parámetro");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/parametros/modificar")
    public ResponseEntity<Map<String, Object>> modificarParametro(
            @RequestBody Map<String, String> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
        /* =========================
           Extraer datos del body
           ========================= */
            Integer codiPara = Integer.parseInt(requestBody.get("codiPara"));
            Integer codiEmpr = Integer.parseInt(requestBody.get("codiEmpr"));
            String nombPara = requestBody.get("nombPara");
            String valuPara = requestBody.get("valuPara");

        /* =========================
           Llamar al service
           ========================= */
            int filas = service.modificarParametro(
                    codiPara,
                    nombPara,
                    valuPara,
                    codiEmpr
            );

            if (filas == 0) {
                response.put("resultado", "error");
                response.put("mensaje", "No se pudo actualizar el parámetro");
                return ResponseEntity.ok(response);
            }

            response.put("resultado", "ok");
            response.put("mensaje", "Parámetro actualizado correctamente");

            return ResponseEntity.ok(response);

        } catch (NumberFormatException e) {
            response.put("resultado", "error");
            response.put("mensaje", "Datos numéricos inválidos");
            response.put("error_tecnico", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar modificar el parámetro");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }


    @PostMapping("/parametros/toggle")
    public ResponseEntity<Map<String, Object>> toggleParametro(
            @RequestBody Map<String, String> body) {

        Map<String, Object> resp = new LinkedHashMap<>();

        try {
            Integer codiPara = Integer.parseInt(body.get("codiPara"));
            Integer codiEmpr = Integer.parseInt(body.get("codiEmpr"));
            String valuPara = body.get("valuPara");

            service.toggleParametro(codiPara, codiEmpr, valuPara);

            resp.put("resultado", "ok");
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            resp.put("resultado", "error");
            resp.put("mensaje", e.getMessage());
            return ResponseEntity.internalServerError().body(resp);
        }
    }


    /*====================== SECCIÓN ASIGNACION CARGO ======================*/
    @GetMapping("/asigcargo/listar")
    public ResponseEntity<Map<String, Object>> obtenerTrabajadoresconCargo() {

        try {
            List<Map<String, Object>> result = service.obtenerTrabajadoresconCargo();

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("asigcargos", result);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 2. SI FALLA: Imprimimos el error completo en la consola (Importante para ti)
            e.printStackTrace();

            // 3. Devolvemos el mensaje de error a Postman
            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar empresas");
            // Aquí enviamos el error técnico real:
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/asigcargo/seleccionar/{codiPers}")
    public ResponseEntity<Map<String, Object>> asignarTrabajadoresconCargo(@PathVariable Integer codiPers) {

        Map<String, Object> horarioData = service.seleccionarTrabajadoresconCargo(codiPers);

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("asigcargo", horarioData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/asigcargo/asignar")
    public ResponseEntity<Map<String, Object>> asignarTrabajadoresconCargo(@RequestBody Map<String, String> requestBody) {


        int codiPers =Integer.parseInt(requestBody.get("codiPers"));
        int codiCarg;
        try {
            codiCarg = Integer.parseInt(requestBody.get("codiCarg"));
            service.asignarTrabajadoresconCargo(codiPers,  codiCarg);

        }
        catch(Exception ex){
            service.asignarTrabajadoresconCargo(codiPers,null );
        }



        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Cargo asignado correctamente.");

        return ResponseEntity.ok(response);
    }


    /*====================== SECCIÓN CAP ======================*/
    @GetMapping("/caps/listar/{codiServ}")
    public ResponseEntity<Map<String, Object>> obtenerCAPorServicio(@PathVariable Integer codiServ) {

        try {
            List<Map<String, Object>> result = service.obtenerCAPPorServicio(codiServ);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("caps", result);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 2. SI FALLA: Imprimimos el error completo en la consola (Importante para ti)
            e.printStackTrace();

            // 3. Devolvemos el mensaje de error a Postman
            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar empresas");
            // Aquí enviamos el error técnico real:
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/caps/seleccionar/{codiPers}")
    public ResponseEntity<Map<String, Object>> seleccionarCargoPorPersona(@PathVariable Integer codiPers) {

        Map<String, Object> horarioData = service.seleccionarCAPPorPersona(codiPers);

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("cap", horarioData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/cap/agregar")
    public ResponseEntity<Map<String, Object>> agregarCAP(@RequestBody Map<String, String> requestBody) {


        int codiPers =Integer.parseInt(requestBody.get("codiPers"));
        int codiServ =Integer.parseInt(requestBody.get("codiServ"));

        int nuevoId = service.agregarCAP(codiPers, codiServ);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Turno insertado exitosamente.");
        response.put("nuevoId", nuevoId);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/cap/agregarcargo")
    public ResponseEntity<Map<String, Object>> agregarCAPCargo(@RequestBody Map<String, String> requestBody) {


        int codiServ =Integer.parseInt(requestBody.get("codiServ"));
        int codiCarg =Integer.parseInt(requestBody.get("codiCarg"));

        int nuevoId = service.agregarCAPCargo(codiServ, codiCarg);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Turno insertado exitosamente.");
        response.put("nuevoId", nuevoId);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/cap/eliminar/{codiPers}")
    public ResponseEntity<Map<String, Object>> eliminarCAP(@PathVariable Integer codiPers, @RequestBody Map<String, String> requestBody) {


        service.eliminarCAP(codiPers);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Turno actualizado exitosamente.");

        return ResponseEntity.ok(response);
    }

    /* ====================== SECCIÓN PERSONA CONTRATO ====================== */

    @GetMapping("/contrato/listar")
    public ResponseEntity<Map<String, Object>> listarContrato(
            @RequestParam(required = false) String EmpresaId) {
        try {
            return ResponseEntity.ok(Map.of("resultado", "ok",
                    "data", Map.of("contratos", service.listarContrato(EmpresaId))));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("resultado", "error", "mensaje", "Error al listar contratos"));
        }
    }

    @GetMapping("/contrato/departamentos/{empresaIdDest}")
    public ResponseEntity<Map<String, Object>> listarDepartamentosContrato(@PathVariable String empresaIdDest) {
        try {
            return ResponseEntity.ok(Map.of("resultado", "ok",
                    "data", Map.of("departamentos", service.listarDepartamentosContrato(empresaIdDest))));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    @GetMapping("/contrato/cargos/{empresaIdDest}")
    public ResponseEntity<Map<String, Object>> listarCargosContrato(@PathVariable String empresaIdDest) {
        try {
            return ResponseEntity.ok(Map.of("resultado", "ok",
                    "data", Map.of("cargos", service.listarCargosContrato(empresaIdDest))));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }

    @GetMapping("/contrato/seleccionar/{codiCntr}")
    public ResponseEntity<Map<String, Object>> seleccionarContrato(@PathVariable Integer codiCntr) {
        return ResponseEntity.ok(Map.of("resultado", "ok",
                "data", Map.of("contrato", service.seleccionarContrato(codiCntr))));
    }

    private String textoRequerido(Map<String, Object> body, String campo) {
        Object v = body.get(campo);
        if (v == null || v.toString().trim().isEmpty())
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio");
        return v.toString().trim();
    }

    private String textoOpcional(Map<String, Object> body, String campo) {
        Object v = body.get(campo);
        return v == null || v.toString().trim().isEmpty() ? null : v.toString().trim();
    }

    @PostMapping("/contrato/agregar")
    public ResponseEntity<Map<String, Object>> agregarContrato(
            @RequestBody Map<String, Object> body) {

        try {

            int resultado = service.agregarContrato(
                    Integer.valueOf(textoRequerido(body, "codiPers")),

                    body.get("numCntr") == null
                            ? ""
                            : body.get("numCntr").toString(),

                    textoRequerido(body, "tipoCntr"),
                    Integer.valueOf(textoRequerido(body, "codiDepa")),
                    Integer.valueOf(textoRequerido(body, "codiCarg")),
                    Integer.valueOf(textoRequerido(body, "numeHora")),
                    textoRequerido(body, "tipoJorn"),
                    textoRequerido(body, "modalCntr"),
                    textoRequerido(body, "fechInic"),
                    textoOpcional(body, "fechFina"),
                    Integer.valueOf(textoRequerido(body, "usuaCrea")),
                    textoRequerido(body, "EmpresaId"),
                    textoRequerido(body, "EmpresaIdDest")
            );

            return ResponseEntity.ok(Map.of(
                    "resultado", "ok",
                    "mensaje", "Contrato registrado correctamente",
                    "codigo", resultado
            ));

        } catch (IllegalArgumentException | IllegalStateException e) {

            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", e.getMessage()
            ));

        } catch (Exception e) {

            return ResponseEntity.internalServerError().body(Map.of(
                    "resultado", "error",
                    "mensaje", "Error al registrar contrato"
            ));
        }
    }

    @PutMapping("/contrato/modificar")
    public ResponseEntity<Map<String, Object>> modificarContrato(
            @RequestBody Map<String, Object> body) {

        try {

            int resultado = service.modificarContrato(
                    Integer.valueOf(textoRequerido(body, "codiCntr")),
                    textoRequerido(body, "numCntr"),
                    Integer.valueOf(textoRequerido(body, "codiDepa")),
                    Integer.valueOf(textoRequerido(body, "codiCarg")),
                    Integer.valueOf(textoRequerido(body, "numeHora")),
                    textoRequerido(body, "tipoJorn"),
                    textoRequerido(body, "modalCntr"),
                    textoOpcional(body, "fechFina"),
                    Integer.valueOf(textoRequerido(body, "usuaModi")),
                    textoRequerido(body, "EmpresaId"),
                    textoRequerido(body, "EmpresaIdDest")
            );

            return ResponseEntity.ok(Map.of(
                    "resultado", "ok",
                    "mensaje", "Contrato modificado correctamente",
                    "codigo", resultado
            ));

        } catch (IllegalArgumentException | IllegalStateException e) {

            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", e.getMessage()
            ));

        } catch (Exception e) {

            return ResponseEntity.internalServerError().body(Map.of(
                    "resultado", "error",
                    "mensaje", "Error al modificar contrato"
            ));
        }
    }

    @PutMapping("/contrato/finalizar")
    public ResponseEntity<Map<String, Object>> finalizarContrato(@RequestBody Map<String, Object> body) {
        try {
            int resultado = service.finalizarContrato(
                    Integer.valueOf(textoRequerido(body, "codiCntr")),
                    textoRequerido(body, "motivoFin"),
                    Integer.valueOf(textoRequerido(body, "usuaModi")));
            return ResponseEntity.ok(Map.of("resultado", "ok", "mensaje", "Contrato finalizado correctamente", "codigo", resultado));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        }
    }


    /* ====================== SECCIÓN PERSONA MES - DEPARTAMENTO ====================== */

    @GetMapping("/persona-mes/departamento/listar/{codiDepa}/{codiMes}")
    public ResponseEntity<Map<String, Object>> listarPMDepartamento(
            @PathVariable Integer codiDepa,
            @PathVariable String codiMes) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result =null; //service.listarPMDepartamento(codiDepa, codiMes);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("personaMes", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje",
                    "Error al listar personas del departamento "
                            + codiDepa + " para el período " + codiMes);
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    /* ====================== SECCIÓN FERIADO ====================== */

    @GetMapping("/feriados/listar/{codiMes}")
    public ResponseEntity<Map<String, Object>> listarFeriados(
            @PathVariable String codiMes) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result =
                    service.listarFeriados(codiMes);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("feriados", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al listar feriados del período " + codiMes);
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }



    @GetMapping("/feriados/seleccionar/{codiFeri}")
    public ResponseEntity<Map<String, Object>> seleccionarFeriado(
            @PathVariable Integer codiFeri) {

        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, Object> response = new LinkedHashMap<>();

        Map<String, Object> feriado =
                service.seleccionarFeriado(codiFeri);

        data.put("feriado", feriado);

        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/feriados/agregar")
    public ResponseEntity<Map<String, Object>> agregarFeriado(
            @RequestBody Map<String, Object> body) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String fechFeri = body.get("fechFeri").toString();

            int resultado = service.agregarFeriado(fechFeri);

            response.put("resultado", "ok");
            response.put("mensaje", "Feriado registrado correctamente");
            response.put("codigo", resultado);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PutMapping("/feriados/modificar")
    public ResponseEntity<Map<String, Object>> modificarFeriado(
            @RequestBody Map<String, Object> body) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiFeri = Integer.parseInt(body.get("codiFeri").toString());
            String  fechFeri = body.get("fechFeri").toString();

            int resultado = service.modificarFeriado(codiFeri, fechFeri);

            response.put("resultado", "ok");
            response.put("mensaje", "Feriado modificado correctamente");
            response.put("codigo", resultado);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    /* ====================== SECCIÓN VACACIONES  ====================== */
    @GetMapping("/licencias/listar")
    public ResponseEntity<Map<String, Object>> listarLicencia(
            @RequestParam(required = false) String empresaId,
            @RequestParam(required = false) Integer codiPers,
            @RequestParam(required = false) String anio
    ) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result =
                    service.listarLicencia(empresaId, codiPers, anio);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("licencias", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al listar licencias");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/licencias/agregar")
    public ResponseEntity<Map<String, Object>> agregarLicencia(
            @RequestBody Map<String, Object> body
    ) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String empresaId = body.get("empresaId") != null
                    ? body.get("empresaId").toString().trim()
                    : null;

            Integer codiPers = body.get("codiPers") != null
                    ? Integer.valueOf(body.get("codiPers").toString())
                    : null;

            LocalDate fechLiceIni = body.get("fechLiceIni") != null
                    ? LocalDate.parse(body.get("fechLiceIni").toString())
                    : null;

            LocalDate fechLiceFin = body.get("fechLiceFin") != null
                    ? LocalDate.parse(body.get("fechLiceFin").toString())
                    : null;

            String cortLice = body.get("cortLice") != null
                    ? body.get("cortLice").toString()
                    : null;

            int resultado = service.agregarLicencia(
                    empresaId,
                    codiPers,
                    fechLiceIni,
                    fechLiceFin,
                    cortLice
            );

            response.put("resultado", resultado == 1 ? "ok" : "warning");
            response.put("codigo", resultado);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {

            response.put("resultado", "error");
            response.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al agregar licencia");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @DeleteMapping("/licencias/eliminar")
    public ResponseEntity<Map<String, Object>> eliminarLicencia(
            @RequestBody Map<String, Object> body
    ) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String empresaId = body.get("empresaId") != null
                    ? body.get("empresaId").toString().trim()
                    : null;

            Integer codiPers = body.get("codiPers") != null
                    ? Integer.valueOf(body.get("codiPers").toString())
                    : null;

            LocalDate fechLiceIni = body.get("fechLiceIni") != null
                    ? LocalDate.parse(body.get("fechLiceIni").toString())
                    : null;

            LocalDate fechLiceFin = body.get("fechLiceFin") != null
                    ? LocalDate.parse(body.get("fechLiceFin").toString())
                    : null;


            if (codiPers == null || fechLiceIni == null || fechLiceFin == null) {
                throw new IllegalArgumentException("Parámetros obligatorios incompletos");
            }

            int resultado = service.eliminarLicencia(
                    empresaId,
                    codiPers,
                    fechLiceIni,
                    fechLiceFin
            );

            response.put("resultado", resultado == 1 ? "ok" : "warning");
            response.put("mensaje",
                    resultado == 1
                            ? "Licencia eliminada correctamente"
                            : resultado == 0
                            ? "No existen licencias en el rango indicado"
                            : resultado == -2
                            ? "Existen licencias procesadas"
                            : "Rango de fechas inválido");
            response.put("codigo", resultado);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {

            response.put("resultado", "error");
            response.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al eliminar licencia");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }


    /* ====================== SECCIÓN LICENCIAS  ====================== */

    @GetMapping("/tiposlicencias/listar")
    public ResponseEntity<Map<String, Object>> listarTipoLicencia() {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result =
                    service.listarTipoLicencia();

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("tiposLicencia", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al listar tipos de licencia");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }



    /* ====================== SECCIÓN PERSONA AÑO  ====================== */
    @GetMapping("/persona/anio/listar")
    public ResponseEntity<Map<String, Object>> listarPersonaAnio(
            @RequestParam(required = false) String empresaId,
            @RequestParam(required = false) String anio
    ) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result =
                    service.listarPersonaAnio(empresaId, anio);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("personas", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al listar personas por año");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }


    /* ====================== SECCIÓN TIPO OBSERVACION  ====================== */
    @GetMapping("/tipoObservacion/listar")
    public ResponseEntity<Map<String, Object>> listarTipoObservacion(
    ) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result =
                    service.listarTipoObservacion( );

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("TiposObservacion", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error de tipo de observacion");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz",
                    e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }


    /* =========== HORARIOS AUTORIZADOS POR DEPARTAMENTO =========== */

    @GetMapping("/departamentos/horarios/{codiDepa}")
    public ResponseEntity<Map<String, Object>> listarHorariosDepartamento(
            @PathVariable Integer codiDepa) {
        try {
            List<Map<String, Object>> horarios = service.listarHorariosDepartamento(codiDepa);
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("horarios", horarios);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("resultado", "ok");
            resp.put("data", data);
            return ResponseEntity.ok(resp);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("resultado", "error", "mensaje", "Error al listar horarios del departamento"));
        }
    }

    @PostMapping("/departamentos/horarios/guardar")
    public ResponseEntity<Map<String, Object>> guardarHorariosDepartamento(
            @RequestBody Map<String, Object> body,
            java.security.Principal principal,
            HttpServletRequest request) {

        if (principal == null) {
            return ResponseEntity.status(401).body(Map.of(
                    "resultado", "error", "mensaje", "Usuario no autenticado"));
        }

        // La identidad de auditoría se verifica en el servicio de autenticación.
        // No confiar únicamente en el campo usuario enviado por JavaScript.
        final Integer usuario;
        try {
            String authorization = request.getHeader("Authorization");
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of(
                        "resultado", "error", "mensaje", "Token no proporcionado"));
            }
            String token = authorization.substring(7);
            Object usuarioEnviado = body.get("usuario");
            if (usuarioEnviado == null) {
                throw new IllegalArgumentException("Debe enviar usuario");
            }
            Integer idEnviado = Integer.valueOf(usuarioEnviado.toString());
            if (idEnviado <= 0) {
                throw new IllegalArgumentException("ID de usuario inválido");
            }

            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(5000);
            factory.setReadTimeout(5000);
            RestTemplate restTemplate = new RestTemplate(factory);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, String> authBody = Map.of("token", token);
            ResponseEntity<Map> authResponse = restTemplate.exchange(
                    "http://181.224.248.20:8080/bauth/auth/getUser",
                    HttpMethod.POST,
                    new HttpEntity<>(authBody, headers),
                    Map.class);

            Map<?, ?> authData = authResponse.getBody();
            if (!authResponse.getStatusCode().is2xxSuccessful()
                    || authData == null || authData.get("usecod") == null) {
                return ResponseEntity.status(403).body(Map.of(
                        "resultado", "error", "mensaje", "No se pudo verificar el usuario autenticado"));
            }
            Integer idVerificado = Integer.valueOf(authData.get("usecod").toString());
            if (idVerificado <= 0 || !idVerificado.equals(idEnviado)) {
                return ResponseEntity.status(403).body(Map.of(
                        "resultado", "error", "mensaje", "El usuario enviado no corresponde al token autenticado"));
            }
            usuario = idVerificado;
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error", "mensaje", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(503).body(Map.of(
                    "resultado", "error", "mensaje", "No fue posible verificar la identidad con el servicio de autenticación"));
        }

        try {
            Object departamento = body.get("codiDepa");
            Object lista = body.get("horarios");
            if (departamento == null || !(lista instanceof List)) {
                throw new IllegalArgumentException("Debe enviar codiDepa y el arreglo horarios");
            }
            Integer codiDepa = Integer.valueOf(departamento.toString());
            List<Integer> horarios = new java.util.ArrayList<>();
            for (Object item : (List<?>) lista) {
                if (item == null) throw new IllegalArgumentException("Código de horario nulo");
                horarios.add(Integer.valueOf(item.toString()));
            }
            Map<String, Object> resultado = service.guardarHorariosDepartamento(codiDepa, horarios, usuario);
            Map<String, Object> resp = new LinkedHashMap<>();
            resp.put("resultado", "ok");
            resp.put("mensaje", resultado.get("mensaje"));
            return ResponseEntity.ok(resp);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("resultado", "error", "mensaje", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "resultado", "error", "mensaje", "Error al guardar horarios del departamento"));
        }
    }

    @GetMapping("/departamentos/horarios/permitidos/{codiDepa}")
    public ResponseEntity<Map<String, Object>> listarHorariosPermitidos(
            @PathVariable Integer codiDepa) {

        try {
            List<Map<String, Object>> horarios =
                    service.listarHorariosPermitidos(codiDepa);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("horarios", horarios);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "error");
            response.put("mensaje", "Error al listar horarios permitidos");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    /* =====================================================
   MANTENIMIENTO DE EMPRESA MAESTRA
   ===================================================== */

    @GetMapping("/empresa-maestra/listar")
    public ResponseEntity<Map<String, Object>> listarEmpresaMaestra() {

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", Map.of(
                        "empresas", service.listarEmpresaMaestra()
                )
        ));
    }

    @PostMapping("/empresa-maestra/agregar")
    public ResponseEntity<Map<String, Object>> agregarEmpresaMaestra(
            @RequestBody Map<String, Object> body,
            java.security.Principal principal) {

        try {

            body.put("UsrSistema", usuarioEmpresaMaestra(principal));

            return respuestaEmpresaMaestra(
                    service.agregarEmpresaMaestra(body)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", e.getMessage()
            ));

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.internalServerError().body(Map.of(
                    "resultado", "error",
                    "mensaje", "Error al registrar la empresa"
            ));
        }
    }

    @PostMapping("/empresa-maestra/modificar")
    public ResponseEntity<Map<String, Object>> modificarEmpresaMaestra(
            @RequestBody Map<String, Object> body,
            java.security.Principal principal) {

        try {

            body.put("UsrSistema", usuarioEmpresaMaestra(principal));

            return respuestaEmpresaMaestra(
                    service.modificarEmpresaMaestra(body)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", e.getMessage()
            ));

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.internalServerError().body(Map.of(
                    "resultado", "error",
                    "mensaje", "Error al modificar la empresa"
            ));
        }
    }

    @PostMapping("/empresa-maestra/anular")
    public ResponseEntity<Map<String, Object>> anularEmpresaMaestra(
            @RequestBody Map<String, Object> body,
            java.security.Principal principal) {

        try {

            String empresaId = body.get("EmpresaId") == null
                    ? null : body.get("EmpresaId").toString();

            return respuestaEmpresaMaestra(
                    service.anularEmpresaMaestra(
                            empresaId,
                            usuarioEmpresaMaestra(principal)
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", e.getMessage()
            ));

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.internalServerError().body(Map.of(
                    "resultado", "error",
                    "mensaje", "Error al anular la empresa"
            ));
        }
    }

    private String usuarioEmpresaMaestra(
            java.security.Principal principal) {

        if (principal == null
                || principal.getName() == null
                || principal.getName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "No se pudo identificar al usuario autenticado"
            );
        }

        return principal.getName().trim();
    }

    private ResponseEntity<Map<String, Object>> respuestaEmpresaMaestra(
            Map<String, Object> fila) {

        String resultado = String.valueOf(fila.get("resultado"));

        if ("ok".equalsIgnoreCase(resultado)) {
            return ResponseEntity.ok(fila);
        }

        return ResponseEntity.badRequest().body(fila);
    }

/* =====================================================
   UBICACIÓN GEOGRÁFICA
   ===================================================== */

    @GetMapping("/empresa-maestra/geo/departamentos")
    public ResponseEntity<Map<String, Object>> listarDepartamentosGeo() {

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", Map.of(
                        "departamentos",
                        service.listarDepartamentosGeo()
                )
        ));
    }

    @GetMapping("/empresa-maestra/geo/provincias/{dptoGeoId}")
    public ResponseEntity<Map<String, Object>> listarProvinciasGeo(
            @PathVariable String dptoGeoId) {

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", Map.of(
                        "provincias",
                        service.listarProvinciasGeo(dptoGeoId)
                )
        ));
    }

    @GetMapping("/empresa-maestra/geo/distritos/{dptoGeoId}/{provGeoId}")
    public ResponseEntity<Map<String, Object>> listarDistritosGeo(
            @PathVariable String dptoGeoId,
            @PathVariable String provGeoId) {

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", Map.of(
                        "distritos",
                        service.listarDistritosGeo(
                                dptoGeoId, provGeoId
                        )
                )
        ));
    }
    /* ====================== PERMISOS DE PROCESAMIENTO ====================== */

    @GetMapping("/permisos-procesamiento/usuarios")
    public ResponseEntity<?> listarUsuariosPermisosProcesamiento(
            Authentication authentication) {

        try {

            Integer usuario = obtenerUsuarioPermisos(authentication);

            return ResponseEntity.ok(Map.of(
                    "resultado", "ok",
                    "data", Map.of(
                            "usuarios",
                            service.listarUsuariosPermisosProcesamiento(usuario)
                    )
            ));

        } catch (Exception e) {
            return respuestaErrorPermisos(e);
        }
    }


    @GetMapping("/permisos-procesamiento/listar/{usecod}")
    public ResponseEntity<?> listarPermisosProcesamiento(
            @PathVariable Integer usecod,
            Authentication authentication) {

        try {

            Integer usuario = obtenerUsuarioPermisos(authentication);

            return ResponseEntity.ok(Map.of(
                    "resultado", "ok",
                    "data", Map.of(
                            "servicios",
                            service.listarPermisosProcesamiento(usecod, usuario)
                    )
            ));

        } catch (Exception e) {
            return respuestaErrorPermisos(e);
        }
    }


    @PostMapping("/permisos-procesamiento/guardar")
    public ResponseEntity<?> guardarPermisosProcesamiento(
            @RequestBody Map<String, Object> body,
            Authentication authentication) {

        try {

            Integer usuario = obtenerUsuarioPermisos(authentication);

            if (body.get("usecod") == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un usuario.");
            }

            Integer usecod = Integer.valueOf(
                    body.get("usecod").toString());

            Object valorServicios = body.get("servicios");

            if (!(valorServicios instanceof String)) {
                throw new IllegalArgumentException(
                        "Debe enviar la lista de servicios.");
            }

            String servicios = (String) valorServicios;

            Map<String, Object> resultado =
                    service.guardarPermisosProcesamiento(
                            usecod, servicios, usuario);

            if (!"ok".equalsIgnoreCase(
                    String.valueOf(resultado.get("resultado")))) {

                return ResponseEntity.badRequest().body(resultado);
            }

            return ResponseEntity.ok(resultado);

        } catch (Exception e) {
            return respuestaErrorPermisos(e);
        }
    }


    private Integer obtenerUsuarioPermisos(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException(
                    "Usuario no autenticado.");
        }

        try {

            return rrhhService.obtenerCodigoUsuarioAutenticado(
                    authentication.getName());

        } catch (IllegalStateException e) {

            throw new AccessDeniedException(
                    "No se encontró un usuario activo y único.");
        }
    }


    private ResponseEntity<?> respuestaErrorPermisos(Exception e) {

        if (e instanceof AccessDeniedException) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "resultado", "error",
                            "mensaje", e.getMessage()
                    ));
        }

        if (e instanceof IllegalArgumentException) {

            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", e.getMessage()
            ));
        }

        e.printStackTrace();

        return ResponseEntity.internalServerError().body(Map.of(
                "resultado", "error",
                "mensaje", "Error al administrar los permisos de procesamiento."
        ));
    }

    @GetMapping("/permisos-procesamiento/resumen")
    public ResponseEntity<?> listarResumenPermisosProcesamiento(
            Authentication authentication) {

        try {

            Integer usuario =
                    obtenerUsuarioPermisos(authentication);

            return ResponseEntity.ok(Map.of(
                    "resultado", "ok",
                    "data", Map.of(
                            "usuarios",
                            service.listarResumenPermisosProcesamiento(usuario)
                    )
            ));

        } catch (Exception e) {

            return respuestaErrorPermisos(e);
        }
    }
    @GetMapping("/permisos-procesamiento/usuarios-disponibles")
    public ResponseEntity<?> listarUsuariosDisponiblesPermisos(
            Authentication authentication) {

        try {

            Integer usuario =
                    obtenerUsuarioPermisos(authentication);

            return ResponseEntity.ok(Map.of(
                    "resultado", "ok",
                    "data", Map.of(
                            "usuarios",
                            service.listarUsuariosDisponiblesPermisos(usuario)
                    )
            ));

        } catch (Exception e) {

            return respuestaErrorPermisos(e);
        }
    }
}
