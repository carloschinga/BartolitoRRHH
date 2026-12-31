package com.bartolito.rrhh.controller;

import com.bartolito.rrhh.service.RRHHService;
import com.bartolito.rrhh.service.MarcacionNotificacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;


import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api")
public class RRHHController {

    private final RRHHService service;
    private Map<String, Object> response;

    private Integer permisoAUXRH() {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no autenticado");
        }
        return service.obtenerPermisoAUXRH(auth.getName());
    }

    private Integer contextoMarcacion(Map<String, Object> body, String campo) {
        Object valor = body.get(campo);
        if (valor == null) throw new IllegalArgumentException("Falta " + campo);
        int codigo = Integer.parseInt(valor.toString());
        if (codigo <= 0) throw new IllegalArgumentException("Contexto inválido: " + campo);
        return codigo;
    }

    private void bloquearRutaLegacyAUXRH() {
        if (permisoAUXRH() != null) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Ruta no habilitada para AUXRH");
    }

    private final MarcacionNotificacionService notificacionesMarcacion;

    public RRHHController(RRHHService service, MarcacionNotificacionService notificacionesMarcacion) {
        this.service = service;
        this.notificacionesMarcacion = notificacionesMarcacion;
    }

    private String loginMarcacionAutenticado() {
        return org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping("/turnos/listar")
    public ResponseEntity<Map<String, Object>> obtenerdTurnos() {

        try {
            List<Map<String, Object>> result = service.obtenerdTurnos();

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("turnos", result);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 2. SI FALLA: Imprimimos el error completo en la consola (Importante para ti)
            e.printStackTrace();

            // 3. Devolvemos el mensaje de error a Postman
            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar listar horarios");
            // Aquí enviamos el error técnico real:
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/turnos/seleccionar/{codiTurn}")
    public ResponseEntity<Map<String, Object>> seleccionarTurnoPorCodigo(@PathVariable Integer codiTurn) {

        Map<String, Object> horarioData = service.seleccionarTurnoPorCodigo(codiTurn);

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("turno", horarioData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/turnos/agregar")
    public ResponseEntity<Map<String, Object>> agregarTurno(@RequestBody Map<String, String> requestBody) {

        String nombTurn = requestBody.get("nombTurn");
        String ingrTurn = requestBody.get("ingrTurn");
        String saldTurn = requestBody.get("saldTurn");

        int nuevoId = service.agregarTurno(nombTurn, ingrTurn, saldTurn);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Turno insertado exitosamente.");
        response.put("nuevoId", nuevoId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/turnos/editar/{codiTurn}")
    public ResponseEntity<Map<String, Object>> editarTurno(@PathVariable Integer codiTurn, @RequestBody Map<String, String> requestBody) {

        String nombTurn = requestBody.get("nombTurn");
        String ingrTurn = requestBody.get("ingrTurn");
        String saldTurn = requestBody.get("saldTurn");

        service.editarTurno(codiTurn, nombTurn, ingrTurn, saldTurn);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Turno actualizado exitosamente.");

        return ResponseEntity.ok(response);
    }



    /*====================== SECCIÓN DE LA GESTIÓN HORARIO ======================*/

    @GetMapping("/horarios/listarturnos/{EmpresaId}")
    public ResponseEntity<Map<String, Object>> obtenerHorarioTurnos(@PathVariable("EmpresaId") String EmpresaId) {

        List<Map<String, Object>> result = service.obtenerHorarioPorEmpresaTurnos(EmpresaId);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("horario", result);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/horarios/listar/{codiEmpr}")
    public ResponseEntity<Map<String, Object>> obtenerHorario(@PathVariable Integer codiEmpr) {

        List<Map<String, Object>> result = service.obtenerHorarioPorEmpresa(codiEmpr);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("horario", result);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/horarios/seleccionar/{codiHora}")
    public ResponseEntity<Map<String, Object>> seleccionarHorarioPorCodigo(@PathVariable Integer codiHora) {

        Map<String, Object> horarioData = service.seleccionarHorarioPorCodigo(codiHora);

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("horario", horarioData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/horarios/agregar")
    public ResponseEntity<Map<String, Object>> agregarHorario(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String tipoHora = requestBody.get("tipoHora").toString()
                    .trim().toUpperCase();

            Integer usuacrea = Integer.parseInt(
                    requestBody.get("usuacrea").toString());

            Integer codiEmpr = Integer.parseInt(
                    requestBody.get("codiEmpr").toString());

            if (!List.of("M", "MT", "T", "N", "D", "F", "R").contains(tipoHora)) {
                response.put("resultado", "error");
                response.put("mensaje", "Tipo de horario inválido.");
                return ResponseEntity.badRequest().body(response);
            }

            int nuevoId = service.agregarHorario(
                    tipoHora, tipoHora, usuacrea, codiEmpr);

            response.put("resultado", "ok");
            response.put("mensaje", "Horario creado exitosamente.");
            response.put("nuevoId", nuevoId);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "No se pudo registrar el horario.");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/horarios/siguiente-correlativo")
    public ResponseEntity<Map<String, Object>> siguienteCorrelativo(
            @RequestParam String tipo,
            @RequestParam Integer codiEmpr) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            tipo = tipo.trim().toUpperCase();

            if (!java.util.Arrays.asList(
                    "M", "MT", "T", "N", "D", "F", "R").contains(tipo)
                    || codiEmpr == null || codiEmpr < 0) {

                response.put("resultado", "error");
                response.put("mensaje", "Tipo o empresa inválidos.");
                return ResponseEntity.badRequest().body(response);
            }

            String siguiente = service.obtenerSiguienteCorrelativo(
                    tipo, codiEmpr);

            response.put("resultado", "ok");
            response.put("cortHora", siguiente);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "No se pudo consultar el correlativo.");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PutMapping("/horarios/editar/{codiHora}")
    public ResponseEntity<Map<String, Object>> editarHorario(
            @PathVariable Integer codiHora,
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String nombHora = requestBody.get("nombHora").toString();
            String cortHora = requestBody.get("cortHora").toString();

            Integer usuamodi = Integer.parseInt(
                    requestBody.get("usuamodi").toString());

            Integer codiEmpr = 0;

            Integer anulHora = Integer.parseInt(
                    requestBody.get("anulHora").toString());

            int codigo = service.editarHorario(
                    codiHora,
                    nombHora,
                    cortHora,
                    usuamodi,
                    codiEmpr,
                    anulHora
            );

            response.put("codigo", codigo);

            if (codigo > 0) {
                response.put("resultado", "ok");
                response.put("mensaje",
                        anulHora == 1
                                ? "Horario anulado correctamente."
                                : "Horario modificado correctamente.");

            } else if (codigo == -1) {
                response.put("resultado", "error");
                response.put("mensaje",
                        "No se puede anular porque el horario tiene trabajadores asignados.");

            } else {
                response.put("resultado", "error");
                response.put("mensaje",
                        "El horario no existe o no pudo actualizarse.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al actualizar el horario.");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }
    /*====================== SECCIÓN DE GESTION DETALLE HORARIO ======================*/

    @GetMapping("/horarios/detalle/listar")
    public ResponseEntity<Map<String, Object>> obtenerHorarioDetalle() {

        List<Map<String, Object>> result = service.obtenerHorarioDetalle();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("detalles", result);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/horarios/detalle/seleccionar/{codiHora}")
    public ResponseEntity<Map<String, Object>> seleccionarHorarioDetallePorCodigo(@PathVariable Integer codiHora) {

        List<Map<String, Object>> listaDetalles = service.seleccionarHorarioDetallePorCodigo(codiHora);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("detalles", listaDetalles);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/horarios/detalle/agregar")
    public ResponseEntity<Map<String, Object>> agregarHorarioDetalle(@RequestBody Map<String, Object> requestBody) {

        Integer codiHora = Integer.parseInt(requestBody.get("codiHora").toString());
        Integer codiTurn = Integer.parseInt(requestBody.get("codiTurn").toString());
        Integer anulTurn = Integer.parseInt(requestBody.get("anulTurn").toString()); // 1 o 0
        Integer usuacrea = Integer.parseInt(requestBody.get("usuacrea").toString());

        int nuevoId = service.agregarHorarioDetalle(codiHora, codiTurn, anulTurn, usuacrea);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Detalle de horario agregado exitosamente.");
        response.put("nuevoId", nuevoId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/horarios/detalle/editar/{codiHoraDeta}")
    public ResponseEntity<Map<String, Object>> editarHorarioDetalle(@PathVariable Integer codiHoraDeta, @RequestBody Map<String, Object> requestBody) {

        Integer codiHora = Integer.parseInt(requestBody.get("codiHora").toString());
        //Integer codiDia = Integer.parseInt(requestBody.get("codiDia"));
        Integer codiTurn = Integer.parseInt(requestBody.get("codiTurn").toString());
        Integer anulTurn = Integer.parseInt(requestBody.get("anulTurn").toString());
        Integer usuamodi = Integer.parseInt(requestBody.get("usuamodi").toString());

        service.editarHorarioDetalle(codiHoraDeta, codiHora, codiTurn, anulTurn, usuamodi);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Detalle de horario actualizado exitosamente.");

        return ResponseEntity.ok(response);
    }

    @PutMapping("/horarios/detalle/eliminar/{codiHoraDeta}")
    public ResponseEntity<Map<String, Object>> eliminarHorarioDetalle(@PathVariable Integer codiHoraDeta, @RequestBody Map<String, Integer> requestBody) {

        Integer codiHora = (requestBody.get("codiHora"));
        Integer codiTurn = (requestBody.get("codiTurn"));
        Integer usuamodi = (requestBody.get("usuamodi"));

        service.eliminarHorarioDetalle(codiHoraDeta, codiHora, codiTurn, usuamodi);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("mensaje", "Detalle de horario eliminado (anulado) exitosamente.");

        return ResponseEntity.ok(response);
    }



    /*====================== SECCIÓN PROGRAMACIÓN MENSUAL ======================*/

    @GetMapping("/programacion/listar")
    public ResponseEntity<Map<String, Object>> listar(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin,
            @RequestParam(required = false) Integer codiGrup) {

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");

        if (inicio == null || fin == null || codiGrup == null) {
            response.put("data", List.of());
            return ResponseEntity.ok(response);
        }

        List<Map<String, Object>> data =
                service.listarProgramacionMensual(inicio, fin, codiGrup, permisoAUXRH());

        response.put("data", data == null ? List.of() : data);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/programacion/seleccionar")
    public ResponseEntity<Map<String, Object>> seleccionarProgramacionPorPersona(@RequestParam Integer codiPersona, @RequestParam String inicio, @RequestParam String fin, @RequestParam Integer codiServ) {

        List<Map<String, Object>> result = service.seleccionarProgramacionPorPersona(codiPersona, inicio, fin, codiServ, permisoAUXRH());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("programacion", result);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/programacion/modificar")
    public ResponseEntity<Map<String, Object>> modificarProgramacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer nuevoCodiHora = Integer.parseInt(requestBody.get("codiHora").toString());
            Integer codiPers = Integer.parseInt(requestBody.get("codiPers").toString());
            String fechProg = requestBody.get("fechProg").toString(); // yyyy-MM-dd
            Integer codiGrup = Integer.parseInt(requestBody.get("codiGrup").toString());
            Integer codiServ = Integer.parseInt(requestBody.get("codiServ").toString());

            int resultado = service.modificarProgramacion(
                    nuevoCodiHora,
                    codiPers,
                    fechProg,
                    codiGrup,
                    codiServ, permisoAUXRH()
            );

            if (resultado > 0) {
                response.put("resultado", "ok");
                response.put("mensaje", "Programación modificada exitosamente");
                return ResponseEntity.ok(response);

            } else if (resultado == 0) {
                response.put("resultado", "error");
                response.put("mensaje", "No se encontró la programación a modificar");

            } else if (resultado == -1) {
                response.put("resultado", "error");
                response.put("mensaje",
                        "No se puede modificar porque el horario ya fue procesado");

            } else if (resultado == -2) {
                response.put("resultado", "error");
                response.put("mensaje",
                        "El horario seleccionado no está autorizado para este departamento");

            } else if (resultado == -3) {
                response.put("resultado", "error");
                response.put("mensaje",
                        "No se pudo identificar un departamento único para el grupo");

            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se pudo modificar la programación");
            }

            return ResponseEntity.ok(response);

        } catch (NumberFormatException e) {
            response.put("resultado", "error");
            response.put("mensaje", "Formato numérico inválido");
            response.put("error_tecnico", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            e.printStackTrace(); // 👈 correcto para debugging

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar modificar la programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


    @PostMapping("/programacion/agregar")
    public ResponseEntity<Map<String, Object>> agregarProgramacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {

            Integer codiPers = Integer.parseInt(
                    requestBody.get("codiPers").toString());

            String periodo = requestBody.get("periodo").toString();

            Integer codiGrup = Integer.parseInt(
                    requestBody.get("codiGrup").toString());

            Integer codiServ = Integer.parseInt(
                    requestBody.get("codiServ").toString());

            int filas = service.agregarProgramacion(
                    codiPers,
                    periodo,
                    codiGrup,
                    codiServ,
                    permisoAUXRH()
            );

            response.put("filas_insertadas", filas);

            if (filas > 0) {

                response.put("resultado", "ok");
                response.put("mensaje",
                        "Programación agregada exitosamente.");

            } else {

                response.put("resultado", "error");
                response.put("mensaje",
                        "No se insertaron nuevos días de programación.");

            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }


    @PutMapping("/programacion/eliminar")
    public ResponseEntity<Map<String, Object>> eliminarProgramacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiPers = Integer.parseInt(requestBody.get("codiPers").toString());
            String periodo = requestBody.get("periodo").toString();
            Integer codiGrup = Integer.parseInt(requestBody.get("codiGrup").toString());
            Integer codiServ = Integer.parseInt(requestBody.get("codiServ").toString());

            int resultado = service.eliminarProgramacion(codiPers, periodo, codiGrup, codiServ, permisoAUXRH());

            if (resultado > 0) {
                response.put("resultado", "ok");
                response.put("mensaje", "Programación eliminada exitosamente.");

            } else if (resultado == 0) {
                response.put("resultado", "error");
                response.put("mensaje", "No existen registros a eliminar.");

            } else { // resultado == -1
                response.put("resultado", "error");
                response.put("mensaje",
                        "No se puede eliminar la programación porque existen días ya procesados.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar eliminar la programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @DeleteMapping("/programacion/eliminardia")
    public ResponseEntity<Map<String, Object>> eliminarProgramacionSemana(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiPers = Integer.parseInt(requestBody.get("codiPers").toString());
            String fechProg = requestBody.get("fechProg").toString();

            Integer permiso = permisoAUXRH();
            Integer codiGrup = requestBody.get("codiGrup") == null ? null : Integer.valueOf(requestBody.get("codiGrup").toString());
            Integer codiServ = requestBody.get("codiServ") == null ? null : Integer.valueOf(requestBody.get("codiServ").toString());
            int filas = service.eliminarProgramaciondia(codiPers, fechProg, codiGrup, codiServ, permiso);

            response.put("resultado", filas > 0 ? "ok" : "sin_cambios");
            response.put("filas_afectadas", filas);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar eliminar la programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/programacion/cerrarProgramacion")
    public ResponseEntity<Map<String, Object>> cerrarProgramacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiProg = Integer.parseInt(requestBody.get("codiProg").toString());
            Integer usuaCerr = Integer.parseInt(requestBody.get("usuaCerr").toString());

            int resultado = service.cerrarProgramacion(codiProg, usuaCerr, permisoAUXRH());

            response.put("resultado", resultado == 1 ? "ok" : "sin_cerrar");

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("resultado", "error");
            response.put("mensaje", "Error al cerrar la programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/programacion/aperturarProgramacion")
    public ResponseEntity<Map<String, Object>> aperturarProgramacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiProg = Integer.parseInt(requestBody.get("codiProg").toString());
            Integer usuaCerr = Integer.parseInt(requestBody.get("usuaCerr").toString());

            int resultado = service.aperturarProgramacion(codiProg, usuaCerr, permisoAUXRH());

            response.put("resultado", resultado == 1 ? "ok" : "sin_aperturar");

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("resultado", "error");
            response.put("mensaje", "Error al aperturar la programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/programacion/validaSolapaProgramacion")
    public ResponseEntity<Map<String, Object>> validaSolapaProgramacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiTrab = Integer.parseInt(requestBody.get("codiTrab").toString());
            String fecha = requestBody.get("fecha").toString();
            Integer codiTurno = Integer.parseInt(requestBody.get("codiTurno").toString());
            Integer codiServ = Integer.parseInt(requestBody.get("codiServ").toString());

            int resultado = service.validaSolapaProgramacion(codiTrab, fecha, codiTurno, codiServ, permisoAUXRH());

            response.put("resultado", resultado < 0 ? "error" : resultado == 1 ? "solapa" : "ok");
            response.put("valor", resultado); // 1 = solapa, 0 = no solapa

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("resultado", "error");
            response.put("mensaje", "Error al validar solape de programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }


    @PostMapping("/programacion/listarCabecera")
    public ResponseEntity<Map<String, Object>> listarCabecera(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String codiMes = requestBody.get("codiMes").toString();
            Boolean soloActivos = Boolean.parseBoolean(requestBody.get("soloActivos").toString());

            List<Map<String, Object>> data = service.listarCabecera(codiMes, soloActivos, permisoAUXRH());

            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar eliminar la programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/programacion/listarServiciosPorGrupo")
    public ResponseEntity<Map<String, Object>> listarServiciosPorGrupo(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiGrup = Integer.parseInt(requestBody.get("codiGrup").toString());

            List<Map<String, Object>> data = service.listarServiciosPorGrupo(codiGrup, permisoAUXRH());

            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/programacion/agregarCabecera")
    public ResponseEntity<Map<String, Object>> agregarCabecera(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String codiMes = requestBody.get("codiMes").toString();
            String listaServ = requestBody.get("listaServ").toString();
            Integer usuaCrea = Integer.parseInt(requestBody.get("usuaCrea").toString());

            int resultado = service.agregarCabecera(codiMes, listaServ, usuaCrea, permisoAUXRH());

            if (resultado > 0) {
                response.put("resultado", "ok");
                response.put("mensaje", "Programación creada exitosamente.");

            } else if (resultado == 0) {
                response.put("resultado", "error");
                response.put("mensaje", "No existen registros a agregar.");

            } else { // resultado == -1
                response.put("resultado", "error");
                response.put("mensaje",
                        "No se puede agregar la programación.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar eliminar la programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }


    @PostMapping("/programacion/eliminarCabecera")
    public ResponseEntity<Map<String, Object>> eliminarCabecera(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiProg = Integer.parseInt(requestBody.get("codiProg").toString());
            Integer usuaModi = Integer.parseInt(requestBody.get("usuaModi").toString());

            int resultado = service.eliminarCabecera(codiProg, usuaModi, permisoAUXRH());

            if (resultado > 0) {
                response.put("resultado", "ok");
                response.put("mensaje", "Programación agregada exitosamente.");

            } else if (resultado == 0) {
                response.put("resultado", "error");
                response.put("mensaje", "La programación no existe o ya fue anulada.");

            } else { // resultado == -1
                response.put("resultado", "error");
                response.put("mensaje",
                        "No se puede eliminar la programación porque ya está asignada a personal.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar eliminar la programación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    // GET: http://localhost:8080/api/personal/listar
    @GetMapping("/personal/listar")
    public ResponseEntity<Map<String, Object>> listarPersonal() {

        List<Map<String, Object>> result = service.listarPersonal();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("personal", result);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }


    // GET: http://localhost:8080/api/personal/seleccionar/123
    @GetMapping("/personal/seleccionar/{id}")
    public ResponseEntity<Map<String, Object>> seleccionarPersonal(@PathVariable Integer id) {

        Map<String, Object> personaData = service.seleccionarPersonal(id);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("persona", personaData);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    /*====================== SECCIÓN DE AJUSTE DE PROGRAMACION  ======================*/

    @PostMapping("/programacion/ajuste/cancelacion")
    public ResponseEntity<Map<String, Object>> ajusteCancelacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiGrup = Integer.parseInt(requestBody.get("codiGrup").toString());
            String fechProg = requestBody.get("fechProg").toString();
            Integer codiServ = Integer.parseInt(requestBody.get("codiServ").toString());
            Integer codiPers = Integer.parseInt(requestBody.get("codiPers").toString());
            Integer usuario = Integer.parseInt(requestBody.get("usuario").toString());

            int resultado = service.ajusteCancelacion(codiGrup, fechProg, codiServ, codiPers, usuario, permisoAUXRH());

            if (resultado == 1) {
                response.put("resultado", "ok");
                response.put("mensaje", "Turno cancelado correctamente.");

            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se pudo cancelar el turno.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("resultado", "error");
            response.put("mensaje", "Error al cancelar el turno");
            response.put("error_tecnico", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/programacion/ajuste/intercambio")
    public ResponseEntity<Map<String, Object>> ajusteIntercambio(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiGrup = Integer.parseInt(requestBody.get("codiGrup").toString());
            String fechProg = requestBody.get("fechProg").toString();
            Integer codiServA = Integer.parseInt(requestBody.get("codiServA").toString());
            Integer persA = Integer.parseInt(requestBody.get("persA").toString());
            Integer codiServB = Integer.parseInt(requestBody.get("codiServB").toString());
            Integer persB = Integer.parseInt(requestBody.get("persB").toString());
            Integer usuario = Integer.parseInt(requestBody.get("usuario").toString());

            int resultado = service.ajusteIntercambio(codiGrup, fechProg, codiServA, persA, codiServB, persB, usuario, permisoAUXRH());

            if (resultado == 1) {
                response.put("resultado", "ok");
                response.put("mensaje", "Intercambio realizado correctamente.");

            } else if (resultado == -1) {
                response.put("resultado", "error");
                response.put("mensaje", "No existe programación para uno de los trabajadores.");

            } else if (resultado == -2) {
                response.put("resultado", "error");
                response.put("mensaje", "Ambos trabajadores ya tienen el mismo turno.");

            } else if (resultado == -3) {
                response.put("resultado", "error");
                response.put("mensaje", "Es la misma persona.");
            } else if (resultado == -4) {
                response.put("resultado", "error");
                response.put("mensaje", "Persona A ya tiene ese turno en otro servicio (cruce).");
            } else if (resultado == -5) {
                response.put("resultado", "error");
                response.put("mensaje", "Persona B ya tiene ese turno en otro servicio (cruce).");
            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se pudo realizar el intercambio.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("resultado", "error");
            response.put("mensaje", "Error al realizar el intercambio");
            response.put("error_tecnico", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/programacion/ajuste/reemplazo")
    public ResponseEntity<Map<String, Object>> ajusteReemplazo(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiGrup = Integer.parseInt(requestBody.get("codiGrup").toString());
            String fechProg = requestBody.get("fechProg").toString();
            Integer codiServ = Integer.parseInt(requestBody.get("codiServ").toString());
            Integer persSale = Integer.parseInt(requestBody.get("persSale").toString());
            Integer persEntra = Integer.parseInt(requestBody.get("persEntra").toString());
            Integer usuario = Integer.parseInt(requestBody.get("usuario").toString());

            int resultado = service.ajusteReemplazo(codiGrup, fechProg, codiServ, persSale, persEntra, usuario, permisoAUXRH());

            if (resultado == 1) {
                response.put("resultado", "ok");
                response.put("mensaje", "Reemplazo realizado correctamente.");

            } else if (resultado == -2) {
                response.put("resultado", "error");
                response.put("mensaje", "El reemplazante está con licencia (L) ese día.");

            } else if (resultado == -3) {
                response.put("resultado", "error");
                response.put("mensaje", "El reemplazante ya tiene turno en otro servicio/grupo a esa misma hora.");

            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se pudo realizar el reemplazo.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("resultado", "error");
            response.put("mensaje", "Error al realizar el reemplazo");
            response.put("error_tecnico", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }


    @PostMapping("/programacion/ajuste/cambioHorario")
    public ResponseEntity<Map<String, Object>> ajusteCambioHorario(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiGrup = Integer.parseInt(
                    requestBody.get("codiGrup").toString());

            String fechProg = requestBody.get("fechProg").toString();

            Integer codiServ = Integer.parseInt(
                    requestBody.get("codiServ").toString());

            Integer codiPers = Integer.parseInt(
                    requestBody.get("codiPers").toString());

            Integer codiHoraNueva = Integer.parseInt(
                    requestBody.get("codiHoraNueva").toString());

            Integer usuario = Integer.parseInt(
                    requestBody.get("usuario").toString());

            // Ejecutar el procedimiento almacenado
            int resultado = service.ajusteCambioHorario(
                    codiGrup,
                    fechProg,
                    codiServ,
                    codiPers,
                    codiHoraNueva,
                    usuario, permisoAUXRH()
            );

            // Interpretar el resultado del SP
            if (resultado == 1) {

                response.put("resultado", "ok");
                response.put("mensaje",
                        "Cambio de horario realizado correctamente.");

            } else if (resultado == 0) {

                response.put("resultado", "error");
                response.put("mensaje",
                        "No existe programación para el trabajador.");

            } else if (resultado == -1) {

                response.put("resultado", "error");
                response.put("mensaje",
                        "El trabajador ya tiene ese mismo horario.");

            } else if (resultado == -2) {

                response.put("resultado", "error");
                response.put("mensaje",
                        "El horario se cruza con otro turno en ese día.");

            } else if (resultado == -3) {

                response.put("resultado", "error");
                response.put("mensaje",
                        "El horario de destino no está permitido para esta operación.");

            } else if (resultado == -4) {

                // NUEVA VALIDACIÓN
                response.put("resultado", "error");
                response.put("mensaje",
                        "El horario seleccionado no está autorizado para este departamento.");

            } else if (resultado == -5) {

                // NUEVA VALIDACIÓN
                response.put("resultado", "error");
                response.put("mensaje",
                        "No se pudo identificar un departamento único para el grupo.");

            } else {

                response.put("resultado", "error");
                response.put("mensaje",
                        "No se pudo realizar el cambio de horario.");
            }

            return ResponseEntity.ok(response);

        } catch (NumberFormatException e) {

            response.put("resultado", "error");
            response.put("mensaje", "Formato numérico inválido.");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {

            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al cambiar el horario.");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }


    @PostMapping("/programacion/ajuste/cambioServicio")
    public ResponseEntity<Map<String, Object>> ajusteCambioServicio(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiGrup = Integer.parseInt(requestBody.get("codiGrup").toString());
            String fechProg = requestBody.get("fechProg").toString();
            Integer codiServBase = Integer.parseInt(requestBody.get("codiServBase").toString());
            Integer codiPersBase = Integer.parseInt(requestBody.get("codiPersBase").toString());
            Integer codiHoraBase = Integer.parseInt(requestBody.get("codiHoraBase").toString());
            Integer codiServNuevo = Integer.parseInt(requestBody.get("codiServNuevo").toString());
            Integer usuario = Integer.parseInt(requestBody.get("usuario").toString());

            int resultado = service.ajusteCambioServicio(
                    codiGrup,
                    fechProg,
                    codiServBase,
                    codiPersBase,
                    codiHoraBase,
                    codiServNuevo,
                    usuario, permisoAUXRH()
            );

            if (resultado == 1) {
                response.put("resultado", "ok");
                response.put("mensaje", "Cambio de servicio realizado correctamente.");

            } else if (resultado == -1) {
                response.put("resultado", "ok");
                response.put("mensaje", "Servicio base sin horario");

            } else if (resultado == -2) {
                response.put("resultado", "ok");
                response.put("mensaje", "Servicio destino ya tiene horario");

            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se realizó el cambio de servicio.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("resultado", "error");
            response.put("mensaje", "Error al cambiar el servicio");
            response.put("error_tecnico", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/programacion/ajuste/listarAjustesHorario")
    public ResponseEntity<Map<String, Object>> listarAjustesHorarioPorPersonalYServicio(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiPersBase = Integer.parseInt(requestBody.get("codiPersBase").toString());
            Integer codiServ = Integer.parseInt(requestBody.get("codiServ").toString());
            String fechProg = requestBody.get("fechProg").toString();

            Integer usecodAUXRH = permisoAUXRH();
            Integer codiGrup = requestBody.get("codiGrup") == null
                    ? null : Integer.valueOf(requestBody.get("codiGrup").toString());
            if ((usecodAUXRH != null && codiGrup == null)
                    || (codiGrup != null && codiGrup <= 0)) {
                response.put("resultado", "error");
                response.put("mensaje", "El grupo de programacion es obligatorio y debe ser valido.");
                return ResponseEntity.badRequest().body(response);
            }

            List<Map<String, Object>> data = service
                    .listarAjustesHorarioPorPersonalYServicio(codiPersBase, codiServ, fechProg, usecodAUXRH, codiGrup);

            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }




    /*====================== SECCIÓN REPORTES DE ASISTENCIA ======================*/
    // GET:
// /api/marcaciones/validacion?codiGrup=2&fecha_ini=2026-01-01&fecha_fin=2026-01-31

    // HISTORIAL: registra las inconsistencias originales solo cuando el día quedó validado.
    @PostMapping("/marcaciones/validacion/guardar-historial")
    public ResponseEntity<Map<String, Object>> guardarHistorialValidacion(
            @RequestBody Map<String, Object> request) {
        bloquearRutaLegacyAUXRH();
        Map<String, Object> respuesta = new LinkedHashMap<>();
        try {
            int grupo = Integer.parseInt(request.get("codiGrup").toString());
            int persona = Integer.parseInt(request.get("codiPers").toString());
            String fecha = request.get("fechProg").toString();
            Integer usuario = request.get("usuavalida") == null ? null
                    : Integer.valueOf(request.get("usuavalida").toString());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> filas = (List<Map<String, Object>>) request.get("filas");
            Map<String, Object> resultado = service.guardarHistorialValidacion(grupo, persona, fecha, filas, usuario);
            respuesta.put("resultado", "ok");
            respuesta.put("data", resultado);
            return ResponseEntity.ok(respuesta);
        } catch (IllegalStateException e) {
            // Aun faltan marcaciones: se guardaron las marcaciones, pero no el historial.
            respuesta.put("resultado", "pendiente");
            respuesta.put("mensaje", e.getMessage());
            return ResponseEntity.ok(respuesta);
        } catch (IllegalArgumentException e) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(respuesta);
        } catch (Exception e) {
            e.printStackTrace();
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "No se pudo guardar el historial de validacion.");
            return ResponseEntity.internalServerError().body(respuesta);
        }
    }

    @GetMapping("/marcaciones/validacion")
    public ResponseEntity<Map<String, Object>> validacionMarcaciones(
            @RequestParam int codiGrup,
            @RequestParam String fecha_ini,
            @RequestParam String fecha_fin,
            @RequestParam(name = "incluirDetallePermiso", defaultValue = "false") boolean incluirDetallePermiso) {
        bloquearRutaLegacyAUXRH();

        List<Map<String, Object>> data =
                service.validacionMarcacionesVsTurnos(codiGrup, fecha_ini, fecha_fin);
        if (incluirDetallePermiso && esSupervisorPermiso(usuarioMarcacionAutenticado())) {
            data = filasConDetallePermiso(data);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    // GET: /api/marcaciones/diarias?codiPers=60&fecha_ini=2026-01-02&fecha_fin=2026-01-02&codiGroup=2
    @GetMapping("/marcaciones/diarias")
    public ResponseEntity<Map<String, Object>> reporteDiario(@RequestParam int codiGrup, @RequestParam String fecha_ini, @RequestParam String fecha_fin, @RequestParam int reprocesar) {
        bloquearRutaLegacyAUXRH();
        List<Map<String, Object>> data = service.marcacionesDiarias(codiGrup, fecha_ini, fecha_fin, reprocesar);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    // GET: /api/marcaciones/diarias?codiPers=60&fecha_ini=2026-01-02&fecha_fin=2026-01-02&codiGroup=2
    @GetMapping("/marcaciones/diariasXMes")
    public ResponseEntity<Map<String, Object>> reporteDiarioXMes(@RequestParam int codiGrup, @RequestParam String fecha_ini, @RequestParam String fecha_fin, @RequestParam int reprocesar) {
        bloquearRutaLegacyAUXRH();
        List<Map<String, Object>> data = service.marcacionesDiariasXMes(codiGrup, fecha_ini, fecha_fin, reprocesar);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/marcacion/reprocesar-por-turno")
    public ResponseEntity<Map<String, Object>> reprocesarMarcacionPorTurno(
            @RequestBody Map<String, Object> requestBody) {
        bloquearRutaLegacyAUXRH();

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer codiPers = Integer.parseInt(requestBody.get("codiPers").toString());
            String fechProg = requestBody.get("fechProg").toString();
            Integer codiTurn = Integer.parseInt(requestBody.get("codiTurn").toString());

            service.reprocesarMarcacionPorTurno(
                    codiPers,
                    fechProg,
                    codiTurn
            );

            // ✅ SI LLEGÓ AQUÍ → OK
            response.put("resultado", "ok");
            response.put("mensaje", "Marcación reprocesada correctamente por turno");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al reprocesar la marcación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }


    // GET: /api/reportes/asistencia/mensual?inicio=2025-12-01&fin=2025-12-31&codiGrup=1
    @GetMapping("/reportes/asistencia/mensual")
    public ResponseEntity<Map<String, Object>> reporteMensual(@RequestParam String inicio, @RequestParam String fin, @RequestParam int codiGrup) {
        bloquearRutaLegacyAUXRH();

        List<Map<String, Object>> data = service.reporteAsistenciaMensual(inicio, fin, codiGrup);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        // El frontend recibirá un JSON donde las llaves son las fechas ("2025-12-01": "A")
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    // GET: /api/reportes/asistencia/diaria?fecha=2025-12-01&idEmpleado=123
    // Si omites idEmpleado, trae a todos
    @GetMapping("/reportes/asistencia/diaria")
    public ResponseEntity<Map<String, Object>> reporteDiario(@RequestParam String fecha, @RequestParam(required = false) Integer idEmpleado) {
        bloquearRutaLegacyAUXRH();

        List<Map<String, Object>> data = service.reporteAsistenciaDiaria(fecha, idEmpleado);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/reportes/marcaciones/diaria")
    public ResponseEntity<Map<String, Object>> reporteMarcacionesDiario(@RequestParam String fecha, @RequestParam Integer idEmpleado, @RequestParam(required=false) Integer codiGrup, @RequestParam(required=false) Integer codiServ) {
        Integer aux = permisoAUXRH();
        if ((aux != null || codiGrup != null || codiServ != null) && (codiGrup == null || codiServ == null)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Grupo y servicio requeridos");
        List<Map<String, Object>> data = aux == null && codiGrup == null && codiServ == null ? service.reporteMarcacionesDiaria(fecha, idEmpleado) : service.reporteMarcacionesDiaria(fecha, idEmpleado, aux, codiGrup, codiServ);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/reportes/resumen/diario/servicio")
    public ResponseEntity<Map<String, Object>> reporteResumenDiarioServicio(
            @RequestParam String fecha,
            @RequestParam Integer codiGrup
    ) {
        bloquearRutaLegacyAUXRH();

        List<Map<String, Object>> data =
                service.reporteResumenDiarioServicio(fecha, codiGrup);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/programacion/modificarMarcaciones")
    public ResponseEntity<Map<String, Object>> modificarMarcaciones(
            @RequestBody Map<String, Object> requestBody) {
        bloquearRutaLegacyAUXRH();

        Map<String, Object> response = new LinkedHashMap<>();

        try {

            Integer codiPers = Integer.parseInt(requestBody.get("codiPers").toString());
            String fechProg = requestBody.get("fechProg").toString(); // yyyy-MM-dd
            Integer codiServ = Integer.parseInt(requestBody.get("codiServ").toString());
            Integer codiTurn = Integer.parseInt(requestBody.get("codiTurn").toString());
            String tipo = requestBody.get("tipo").toString();
            Integer codiTipoObsv = Integer.parseInt(requestBody.get("codiTipoObsv").toString());
            Integer codiUsua = Integer.parseInt(requestBody.get("codiUsua").toString());

            // =============================
            // HORA OPCIONAL (I no la usa)
            // =============================
            String hora = null;
            if (requestBody.containsKey("hora") && requestBody.get("hora") != null) {
                String h = requestBody.get("hora").toString();
                if (!h.isBlank()) {
                    hora = h;
                }
            }

            // =============================
            // VALIDACIÓN BÁSICA CONTROLLER
            // =============================
            if (!tipo.equals("E") && !tipo.equals("S") && !tipo.equals("I")) {
                response.put("resultado", "error");
                response.put("mensaje", "Tipo de marcación inválido (E, S, I)");
                return ResponseEntity.badRequest().body(response);
            }

            if ((tipo.equals("E") || tipo.equals("S")) && hora == null) {
                response.put("resultado", "error");
                response.put("mensaje", "La hora es obligatoria para tipo " + tipo);
                return ResponseEntity.badRequest().body(response);
            }

            // =============================
            // LLAMADA AL SERVICE
            // =============================
            int resultado = service.modificarMarcaciones(
                    codiPers,
                    fechProg,
                    codiServ,
                    codiTurn,
                    hora,
                    tipo,
                    codiTipoObsv,
                    codiUsua
            );

            if (resultado > 0) {
                response.put("resultado", "ok");
                response.put("mensaje", "Marcación modificada exitosamente");
                return ResponseEntity.ok(response);
            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se encontró la marcación a modificar");
                return ResponseEntity.ok(response);
            }

        } catch (NumberFormatException e) {

            response.put("resultado", "error");
            response.put("mensaje", "Formato numérico inválido");
            response.put("error_tecnico", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {
            System.out.println(e.getMessage());

            e.printStackTrace(); // debugging

            response.put("resultado", "error");
            response.put("mensaje", "Error al intentar modificar la marcación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }


    @GetMapping("/programacion/listar/farmacia")
    public ResponseEntity<Map<String, Object>> listarProgramacionHorarioFarmacia(@RequestParam int siscod) {

        List<Map<String, Object>> data = service.listarProgramacionHorarioFarmacia(siscod);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        // El frontend recibirá un JSON donde las llaves son las fechas ("2025-12-01": "A")
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/programacion/cabecera/farmacia")
    public ResponseEntity<Map<String, Object>> listarCabeceraFarmacia(
            @RequestParam int siscod) {

        List<Map<String, Object>> data =
                service.listarCabeceraFarmacia(siscod);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    /*====================== SECCIÓN PROGRAMACION DE ACTIVIDADES  ======================*/

    @GetMapping("/programacion/actividad/listarPersonal")
    public Map<String, Object> listarPersonal(
            @RequestParam Integer codiGrup,
            @RequestParam String fecha) {

        Map<String, Object> response = new HashMap<>();

        try {

            List<Map<String, Object>> lista =
                    service.listarPersonalActividades(codiGrup, fecha);

            response.put("resultado", "ok");
            response.put("data", lista);

        } catch (Exception e) {

            response.put("resultado", "error");
            response.put("mensaje", "Error al listar personal");
            response.put("error_tecnico", e.getMessage());
        }

        return response;
    }

    // ==============================
    // AGREGAR PROGRAMACIÓN ACTIVIDAD
    // ==============================
    @PostMapping("/programacion/actividad/agregar")
    public Map<String, Object> agregarActividad(
            @RequestParam Integer codiGrup,
            @RequestParam String fechProg,
            @RequestParam Integer codiPers,
            @RequestParam Integer usuaCrea) {

        Map<String, Object> response = new HashMap<>();

        try {

            int resultado = service.agregarProgramacionActividad(
                    codiGrup,
                    fechProg,
                    codiPers,
                    usuaCrea
            );

            if (resultado == 1) {
                response.put("resultado", "ok");
                response.put("mensaje", "Programación generada correctamente");
                response.put("filas_afectadas", resultado);
            } else {
                response.put("resultado", "error");
                response.put("mensaje", "Error al generar programación");

            }

        } catch (Exception e) {

            response.put("resultado", "error");
            response.put("mensaje", "Error al generar programación");
            response.put("error_tecnico", e.getMessage());
        }

        return response;
    }

    @GetMapping("/programacion/actividad/listar")
    public Map<String, Object> listarProgramacionActividadHoras(
            @RequestParam Integer codiGrup,
            @RequestParam String fecha) {

        Map<String, Object> response = new HashMap<>();

        try {

            List<Map<String, Object>> lista =
                    service.listarProgramacionActividadHoras(codiGrup, fecha);

            response.put("resultado", "ok");
            response.put("data", lista);

        } catch (Exception e) {

            response.put("resultado", "error");
            response.put("mensaje", "Error al listar personal");
            response.put("error_tecnico", e.getMessage());
        }

        return response;
    }

    @PutMapping("/programacion/actividad/modificar")
    public ResponseEntity<?> modificarProgramacionActividad(
            @RequestParam Integer codiGrup,
            @RequestParam Integer codiPers,
            @RequestParam String fechProg,
            @RequestParam Integer hora,
            @RequestParam Integer codiServicio,
            @RequestParam Integer usuaModi) {

        try {

            service.modificarProgramacionActividad(
                    codiGrup,
                    codiPers,
                    fechProg,
                    hora,
                    codiServicio,
                    usuaModi
            );

            return ResponseEntity.ok().body(
                    Map.of(
                            "codigo", 1,
                            "mensaje", "Programación modificada correctamente."
                    )
            );

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of(
                            "codigo", 0,
                            "mensaje", e.getMessage()
                    )
            );
        }
    }

    // ================================
    // ELIMINAR
    // ================================
    @DeleteMapping("/programacion/actividad/eliminar")
    public ResponseEntity<?> eliminarProgramacionActividad(
            @RequestParam Integer codiGrup,
            @RequestParam String fechProg,
            @RequestParam Integer codiPers) {

        try {

            service.eliminarProgramacionActividad(
                    codiGrup,
                    fechProg,
                    codiPers
            );

            return ResponseEntity.ok().body(
                    Map.of(
                            "codigo", 1,
                            "mensaje", "Programación eliminada correctamente."
                    )
            );

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    Map.of(
                            "codigo", 0,
                            "mensaje", "Error interno del servidor."
                    )
            );
        }
    }

    /*====================== SECCIÓN AJUSTE DE MARCACION  ======================*/

    @GetMapping("/marcacion/clasificaciones")
    public ResponseEntity<Map<String, Object>> listarClasificacionesAjusteMarcacion() {
        permisoAUXRH();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", service.listarClasificacionesAjusteMarcacion());
        return ResponseEntity.ok(response);
    }

    private boolean contieneDatosAjusteMarcacion(Map<String, Object> body) {
        return body.containsKey("codiClasAjuste") || body.containsKey("glosaAjuste");
    }

    private String glosaMarcacion(Map<String, Object> body) {
        Object valor = body.get("glosaAjuste");
        if (!(valor instanceof String)) throw new IllegalArgumentException("Debe indicar la glosa.");
        String glosa = ((String) valor).trim();
        if (glosa.isEmpty() || glosa.length() > 500)
            throw new IllegalArgumentException("La glosa debe contener entre 1 y 500 caracteres.");
        return glosa;
    }

    @PostMapping("/marcacion/guardar-lote")
    public ResponseEntity<Map<String, Object>> guardarLoteMarcaciones(@RequestBody Map<String, Object> body) {
        Map<String,Object> respuesta = new LinkedHashMap<>();
        try {
            Integer aux = permisoAUXRH();
            int usuario = usuarioMarcacionAutenticado();
            Object ops = body.get("operaciones");
            if (!(ops instanceof List)) throw new IllegalArgumentException("Faltan los ajustes.");
            List<Integer> ids = notificacionesMarcacion.guardarLote(
                    contextoMarcacion(body,"emp_id"),usuario,loginMarcacionAutenticado(),aux,
                    contextoMarcacion(body,"codiGrup"),contextoMarcacion(body,"codiServ"),(List<?>)ops);
            java.util.ArrayList<Map<String,Object>> resultados = new java.util.ArrayList<>();
            for (int r : ids) {
                Map<String,Object> item = new LinkedHashMap<>();
                item.put("resultado","ok");
                item.put("id_generado",r);
                resultados.add(item);
            }
            respuesta.put("resultado","ok");
            respuesta.put("resultados",resultados);
            return ResponseEntity.ok(respuesta);
        } catch (org.springframework.web.server.ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            respuesta.put("resultado","error");
            respuesta.put("mensaje", "Revise los datos del ajuste. No se guardó el lote.");
            return ResponseEntity.badRequest().body(respuesta);
        } catch (Exception e) {
            // No retornar glosas, SQL interno ni configuración al navegador.
            respuesta.put("resultado","error");
            respuesta.put("mensaje","No se confirmó el guardado del lote. Vuelva a consultar la jornada.");
            return ResponseEntity.internalServerError().body(respuesta);
        }
    }

    @PostMapping("/marcacion/agregar")
    public ResponseEntity<Map<String, Object>> agregarMarcacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer aux = permisoAUXRH();
            Integer empId = Integer.parseInt(requestBody.get("emp_id").toString());
            String fecha = requestBody.get("fecha").toString();
            String hora = requestBody.get("hora").toString();
            Integer tipomarc = Integer.parseInt(requestBody.get("tipomarc").toString());
            String usuacrea = !contieneDatosAjusteMarcacion(requestBody) && aux == null && !requestBody.containsKey("codiGrup") && !requestBody.containsKey("codiServ") ? requestBody.get("usuacrea").toString() : String.valueOf(usuarioMarcacionAutenticado());

            int resultado;
            if (contieneDatosAjusteMarcacion(requestBody)) {
                int clasificacion = contextoMarcacion(requestBody, "codiClasAjuste");
                String glosa = glosaMarcacion(requestBody);
                resultado = notificacionesMarcacion.agregar(empId, fecha, hora, tipomarc, usuarioMarcacionAutenticado(), loginMarcacionAutenticado(),
                        aux, contextoMarcacion(requestBody, "codiGrup"), contextoMarcacion(requestBody, "codiServ"), clasificacion, glosa);
            } else {
                resultado = aux == null && !requestBody.containsKey("codiGrup") && !requestBody.containsKey("codiServ") ? service.agregarMarcacion(empId, fecha, hora, tipomarc, usuacrea) : service.agregarMarcacion(empId, fecha, hora, tipomarc, usuacrea, aux, contextoMarcacion(requestBody, "codiGrup"), contextoMarcacion(requestBody, "codiServ"));
            }

            if (resultado > 0) {
                response.put("resultado", "ok");
                response.put("mensaje", "Marcación registrada correctamente.");
                response.put("id_generado", resultado);

            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se pudo registrar la marcación.");
            }

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            response.put("resultado", "error");
            response.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al registrar la marcación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/marcacion/modificar")
    public ResponseEntity<Map<String, Object>> modificarMarcacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer aux = permisoAUXRH();
            Integer id = Integer.parseInt(requestBody.get("id").toString());
            Integer tipomarc = Integer.parseInt(requestBody.get("tipomarc").toString());
            String usuacrea = !contieneDatosAjusteMarcacion(requestBody) && aux == null && !requestBody.containsKey("codiGrup") && !requestBody.containsKey("codiServ") ? requestBody.get("usuacrea").toString() : String.valueOf(usuarioMarcacionAutenticado());

            int resultado;
            if (contieneDatosAjusteMarcacion(requestBody)) {
                int clasificacion = contextoMarcacion(requestBody, "codiClasAjuste");
                String glosa = glosaMarcacion(requestBody);
                resultado = notificacionesMarcacion.modificar(id, tipomarc, usuarioMarcacionAutenticado(), loginMarcacionAutenticado(),
                        aux, contextoMarcacion(requestBody, "codiGrup"), contextoMarcacion(requestBody, "codiServ"), clasificacion, glosa);
            } else {
                resultado = aux == null && !requestBody.containsKey("codiGrup") && !requestBody.containsKey("codiServ") ? service.modificarMarcacion(id, tipomarc, usuacrea) : service.modificarMarcacion(id, tipomarc, usuacrea, aux, contextoMarcacion(requestBody, "codiGrup"), contextoMarcacion(requestBody, "codiServ"));
            }

            if (resultado > 0) {
                response.put("resultado", "ok");
                response.put("mensaje", "Marcación modificada correctamente.");
                response.put("id_generado", resultado);

            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se pudo modificar la marcación.");
            }

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            response.put("resultado", "error");
            response.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al registrar la marcación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/marcacion/eliminar")
    public ResponseEntity<Map<String, Object>> eliminarMarcacion(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer aux = permisoAUXRH();
            Integer idMarcacion = Integer.parseInt(requestBody.get("idMarcacion").toString());

            int resultado = aux == null && !requestBody.containsKey("codiGrup") && !requestBody.containsKey("codiServ") ? service.eliminarMarcacion(idMarcacion) : notificacionesMarcacion.eliminar(idMarcacion, aux, contextoMarcacion(requestBody, "codiGrup"), contextoMarcacion(requestBody, "codiServ"), usuarioMarcacionAutenticado(), loginMarcacionAutenticado());

            if (resultado > 0) {
                response.put("resultado", "ok");
                response.put("mensaje", "Marcación anulada correctamente.");

            } else {
                response.put("resultado", "error");
                response.put("mensaje", "La marcación no existe o ya fue anulada.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al eliminar la marcación");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/marcacion/registrar-falta")
    public ResponseEntity<Map<String, Object>> registrarFalta(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {

            Integer aux = permisoAUXRH();

            Integer codiGrup = Integer.parseInt(
                    requestBody.get("codiGrup").toString());

            String fechProg = java.time.LocalDate.parse(
                    requestBody.get("fechProg").toString()
            ).toString();

            Integer codiServ = Integer.parseInt(
                    requestBody.get("codiServ").toString());

            Integer codiPers = Integer.parseInt(
                    requestBody.get("codiPers").toString());

            String codiHora =
                    requestBody.get("codiHora").toString().trim();

            // Obtener usuario desde la sesion autenticada.
            Integer usuacrea = usuarioMarcacionAutenticado();

            String tipoFalta =
                    requestBody.get("tipoFalta").toString();

            String glosa = requestBody.get("glosa") != null
                    ? requestBody.get("glosa").toString().trim()
                    : null;

        /* =====================================
           1. VALIDAR USUARIO AUXRH
           ===================================== */

            if (aux != null && !aux.equals(usuacrea)) {

                response.put("resultado", "error");
                response.put("mensaje", "Usuario incompatible.");

                return ResponseEntity.status(403).body(response);
            }

        /* =====================================
           2. IDENTIFICAR NUEVO FLUJO
           ===================================== */

            boolean nuevoFlujo =
                    requestBody.containsKey("confirmarReemplazo");

            if (nuevoFlujo &&
                    !(requestBody.get("confirmarReemplazo")
                            instanceof Boolean)) {

                response.put("resultado", "error");
                response.put("mensaje", "Confirmación inválida.");

                return ResponseEntity.badRequest().body(response);
            }

            boolean confirmarReemplazo = Boolean.TRUE.equals(
                    requestBody.get("confirmarReemplazo"));

            String horaAnteriorEsperada =
                    requestBody.get("horaAnteriorEsperada") != null
                            ? requestBody.get("horaAnteriorEsperada")
                            .toString().trim()
                            : null;

            String fechaFaltaEsperada =
                    requestBody.get("fechaFaltaEsperada") != null
                            ? requestBody.get("fechaFaltaEsperada")
                            .toString()
                            : null;

            int resultado;

            Map<String, Object> datos = new LinkedHashMap<>();

        /* =====================================
           3. NUEVO REGISTRO Y ACTUALIZACION
           ===================================== */

            if (nuevoFlujo) {

                if (aux == null && !esSupervisorPermiso(usuacrea)) {

                    response.put("resultado", "error");
                    response.put("mensaje",
                            "No tiene autorización para regularizar faltas.");

                    return ResponseEntity.status(403).body(response);
                }

                if (codiGrup <= 0 ||
                        codiServ <= 0 ||
                        codiPers <= 0 ||
                        !codiHora.matches("[0-9]{1,10}") ||
                        glosa == null ||
                        glosa.isEmpty() ||
                        glosa.length() > 100) {

                    response.put("resultado", "error");
                    response.put("mensaje",
                            "Los datos de la falta son inválidos.");

                    return ResponseEntity.badRequest().body(response);
                }

                if (confirmarReemplazo) {

                    if (horaAnteriorEsperada == null ||
                            fechaFaltaEsperada == null ||
                            !horaAnteriorEsperada.matches("[0-9]{1,10}")) {

                        response.put("resultado", "error");
                        response.put("mensaje",
                                "No se recibieron los datos de la falta anterior.");

                        return ResponseEntity.badRequest().body(response);
                    }

                    // Validar fecha sin perder precision.
                    java.time.LocalDateTime.parse(
                            fechaFaltaEsperada);
                }

                datos = service.registrarOActualizarFalta(
                        codiGrup,
                        fechProg,
                        codiServ,
                        codiPers,
                        codiHora,
                        usuacrea,
                        tipoFalta,
                        glosa,
                        aux,
                        confirmarReemplazo,
                        horaAnteriorEsperada,
                        fechaFaltaEsperada
                );

                resultado =
                        ((Number) datos.get("id_generado")).intValue();

            } else {

            /* =================================
               4. COMPATIBILIDAD CON FLUJO ANTERIOR
               ================================= */

                resultado = service.agregarMarcacionFalta(
                        codiGrup,
                        fechProg,
                        codiServ,
                        codiPers,
                        codiHora,
                        usuacrea,
                        tipoFalta,
                        glosa,
                        aux
                );
            }

        /* =====================================
           5. PROCESAR RESULTADOS
           ===================================== */

            response.put("id_generado", resultado);

            if (resultado == -1) {

                response.put("resultado", "duplicado");

                response.put("mensaje",
                        "La falta ya fue registrada.");

            } else if (resultado == -2) {

                response.put("resultado", "error");

                response.put("mensaje",
                        "Tipo de falta inválido.");

            } else if (resultado == -3) {

                response.put("resultado", "incompatible");

                response.put("mensaje",
                        "Existe una falta registrada con un horario diferente. " +
                                "¿Desea actualizarla con el horario vigente?");

                response.put("data", datos);

            } else if (resultado == -4) {

                response.put("resultado", "desactualizado");

                response.put("mensaje",
                        "La falta cambió durante la operación. " +
                                "Vuelva a consultar la asistencia.");

            } else if (resultado == 2) {

                response.put("resultado", "actualizado");

                response.put("mensaje",
                        "Falta actualizada correctamente.");

                response.put("data", datos);

            } else if (resultado == 1) {

                response.put("resultado", "ok");

                response.put("mensaje",
                        "Falta registrada correctamente.");

            } else {

                response.put("resultado", "error");

                response.put("mensaje",
                        "No se pudo registrar la falta.");
            }

            return ResponseEntity.ok(response);

        } catch (org.springframework.web.server.ResponseStatusException e) {

            throw e;

        } catch (IllegalArgumentException |
                 java.time.DateTimeException e) {

            response.put("resultado", "error");
            response.put("mensaje", "Datos de la falta inválidos.");

            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {

            Throwable causa = e;

            while (causa != null) {

                if (causa instanceof java.sql.SQLException) {

                    java.sql.SQLException sql =
                            (java.sql.SQLException) causa;

                    int codigo = sql.getErrorCode();

                    if ((codigo >= 51801 && codigo <= 51811)
                            || codigo == 55302
                            || codigo == 55303) {

                        response.put("resultado", "error");
                        response.put("codigo", codigo);
                        response.put("mensaje", sql.getMessage());

                        return ResponseEntity.status(
                                codigo == 51802 || codigo == 51806
                                        ? 403 : 409
                        ).body(response);
                    }
                }

                causa = causa.getCause();
            }

            e.printStackTrace();

            response.put("resultado", "error");

            response.put("mensaje",
                    "Error al registrar o actualizar la falta.");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/marcacion/eliminar-falta")
    public ResponseEntity<Map<String, Object>> eliminarFalta(
            @RequestBody Map<String, Object> requestBody) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            Integer aux = permisoAUXRH();
            Integer codiGrup = Integer.parseInt(requestBody.get("codiGrup").toString());
            String fechProg = requestBody.get("fechProg").toString();
            Integer codiServ = Integer.parseInt(requestBody.get("codiServ").toString());
            Integer codiPers = Integer.parseInt(requestBody.get("codiPers").toString());

            int resultado = service.eliminarMarcacionFalta(codiGrup, fechProg, codiServ, codiPers, aux);

            if (resultado == -1) {
                response.put("resultado", "no_existe");
                response.put("mensaje", "No existe la falta a eliminar.");
            } else if (resultado == 1) {
                response.put("resultado", "ok");
                response.put("mensaje", "Falta eliminada correctamente.");
            } else {
                response.put("resultado", "error");
                response.put("mensaje", "No se pudo eliminar.");
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al eliminar la falta");
            response.put("error_tecnico", e.getMessage());

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/marcaciones/reporte")
    public ResponseEntity<Map<String, Object>> obtenerMarcacionesReporte(
            @RequestParam String fechaInicio,
            @RequestParam String fechaFin) {
        bloquearRutaLegacyAUXRH();

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            List<Map<String, Object>> result = service.obtenerMarcacionesReporte(fechaInicio, fechaFin);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("marcaciones", result);

            response.put("resultado", "ok");
            response.put("data", data);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje", "Error al obtener reporte de marcaciones");
            response.put("error_tecnico", e.getMessage());
            response.put("causa_raiz", e.getCause() != null ? e.getCause().toString() : "Desconocida");

            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/horario-extraordinario/personal/{codiDepa}")
    public ResponseEntity<Map<String, Object>> listarPersonalExtraordinario(
            @PathVariable Integer codiDepa) {

        List<Map<String, Object>> personal =
                service.listarPersonalExtraordinario(codiDepa);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("personal", personal);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }


    /*====================== HORARIOS EXTRAORDINARIOS ======================*/

    @GetMapping("/horario-extraordinario/listar")
    public ResponseEntity<Map<String, Object>> listarHorariosExtraordinarios(
            @RequestParam(required = false) Integer codiPers,
            @RequestParam(required = false) String fecha,
            @RequestParam(defaultValue = "false") boolean incluirAnulados) {
        try {
            java.time.LocalDate fechaConsulta = fecha == null || fecha.isBlank()
                    ? null : java.time.LocalDate.parse(fecha);
            List<Map<String, Object>> registros = service.listarHorariosExtraordinarios(
                    codiPers, fechaConsulta, incluirAnulados);
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("horarios", registros);
            return respuestaHorarioExtraordinario("Horarios consultados.", data);
        } catch (IllegalArgumentException e) {
            return errorHorarioExtraordinario(HttpStatus.BAD_REQUEST, "Fecha inválida. Use yyyy-MM-dd.");
        } catch (Exception e) {
            return errorHorarioExtraordinario(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo listar los horarios extraordinarios.");
        }
    }

    @PostMapping("/horario-extraordinario/guardar")
    public ResponseEntity<Map<String, Object>> guardarHorarioExtraordinario(
            @RequestBody Map<String, Object> body) {
        try {
            Map<String, Object> registro = service.guardarHorarioExtraordinario(
                    enteroHorario(body, "codiDepa"), enteroHorario(body, "codiServ"),
                    enteroHorario(body, "codiPers"), fechaHorario(body),
                    horaHorario(body, "horaIgr"), horaHorario(body, "horaSal"),
                    enteroHorario(body, "usuacrea"));
            return respuestaHorarioExtraordinario("Horario extraordinario registrado correctamente.", registro);
        } catch (IllegalArgumentException e) {
            return errorHorarioExtraordinario(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (org.springframework.dao.DataAccessException e) {
            return errorHorarioExtraordinario(HttpStatus.CONFLICT, mensajeBaseDatosHorario(e));
        } catch (Exception e) {
            return errorHorarioExtraordinario(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar el horario extraordinario.");
        }
    }

    @PutMapping("/horario-extraordinario/editar/{id}")
    public ResponseEntity<Map<String, Object>> editarHorarioExtraordinario(
            @PathVariable Integer id, @RequestBody Map<String, Object> body) {
        try {
            Map<String, Object> registro = service.editarHorarioExtraordinario(
                    id, enteroHorario(body, "codiDepa"), enteroHorario(body, "codiServ"),
                    enteroHorario(body, "codiPers"), fechaHorario(body),
                    horaHorario(body, "horaIgr"), horaHorario(body, "horaSal"),
                    enteroHorario(body, "usuamodi"));
            return respuestaHorarioExtraordinario("Horario extraordinario modificado correctamente.", registro);
        } catch (IllegalArgumentException e) {
            return errorHorarioExtraordinario(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (org.springframework.dao.DataAccessException e) {
            return errorHorarioExtraordinario(HttpStatus.CONFLICT, mensajeBaseDatosHorario(e));
        } catch (Exception e) {
            return errorHorarioExtraordinario(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo editar el horario extraordinario.");
        }
    }

    @PutMapping("/horario-extraordinario/anular/{id}")
    public ResponseEntity<Map<String, Object>> anularHorarioExtraordinario(
            @PathVariable Integer id, @RequestBody Map<String, Object> body) {
        try {
            Map<String, Object> registro = service.anularHorarioExtraordinario(
                    id, enteroHorario(body, "usuamodi"));
            return respuestaHorarioExtraordinario("Horario extraordinario anulado correctamente.", registro);
        } catch (IllegalArgumentException e) {
            return errorHorarioExtraordinario(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (org.springframework.dao.DataAccessException e) {
            return errorHorarioExtraordinario(HttpStatus.CONFLICT, mensajeBaseDatosHorario(e));
        } catch (Exception e) {
            return errorHorarioExtraordinario(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo anular el horario extraordinario.");
        }
    }

    private Integer enteroHorario(Map<String, Object> body, String campo) {
        Object valor = body.get(campo);
        if (valor == null || valor.toString().trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        try {
            return Integer.valueOf(valor.toString().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser numérico.");
        }
    }

    private java.time.LocalDate fechaHorario(Map<String, Object> body) {
        Object valor = body.get("fechHoraextr");
        if (valor == null) throw new IllegalArgumentException("La fecha es obligatoria.");
        try {
            return java.time.LocalDate.parse(valor.toString());
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida. Use yyyy-MM-dd.");
        }
    }

    private java.time.LocalTime horaHorario(Map<String, Object> body, String campo) {
        Object valor = body.get(campo);
        if (valor == null) throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        try {
            return java.time.LocalTime.parse(valor.toString());
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("Hora inválida para " + campo + ". Use HH:mm o HH:mm:ss.");
        }
    }

    private String mensajeBaseDatosHorario(org.springframework.dao.DataAccessException e) {
        Throwable causa = e.getMostSpecificCause();
        String mensaje = causa == null ? null : causa.getMessage();
        return mensaje == null || mensaje.isBlank() ? "La operación fue rechazada por SQL Server." : mensaje;
    }

    private ResponseEntity<Map<String, Object>> respuestaHorarioExtraordinario(
            String mensaje, Object datos) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("resultado", "ok");
        r.put("mensaje", mensaje);
        r.put("data", datos);
        return ResponseEntity.ok(r);
    }

    private ResponseEntity<Map<String, Object>> errorHorarioExtraordinario(
            HttpStatus estado, String mensaje) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("resultado", "error");
        r.put("mensaje", mensaje);
        return ResponseEntity.status(estado).body(r);
    }


    @GetMapping("/horario-extraordinario/programacion-dia")
    public ResponseEntity<Map<String, Object>> listarProgramacionDiaExtraordinario(
            @RequestParam String fecha,
            @RequestParam Integer codiServ) {

        List<Map<String, Object>> programacion =
                service.listarProgramacionDiaExtraordinario(
                        fecha, codiServ
                );

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("resultado", "ok");
        respuesta.put("data", programacion);

        return ResponseEntity.ok(respuesta);
    }


    @PostMapping("/asistencia-procesada/guardar")
    public ResponseEntity<Map<String, Object>> guardarAsistenciaProcesada(@RequestBody Map<String, Object> body) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("resultado", "error");
        respuesta.put("mensaje", "Utilice Guardar general en la pantalla actualizada.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }


    /* ========== ASISTENCIA PROCESADA ========== */

    @GetMapping("/asistencia-procesada/obtener")
    public ResponseEntity<Map<String, Object>> obtenerAsistenciaProcesada(
            @RequestParam int codiGrup,
            @RequestParam String fechProc) {

        List<Map<String, Object>> filas =
                service.obtenerAsistenciaProcesada(codiGrup, fechProc, permisoAUXRH());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("existe", !filas.isEmpty());
        response.put("estadoProc",
                filas.isEmpty() ? null : filas.get(0).get("estadoProc"));
        response.put("codiAsisProc",
                filas.isEmpty() ? null : filas.get(0).get("codiAsisProc"));
        response.put("tratamientoPorTurno",
                filas.isEmpty() ? null : filas.get(0).get("tratamientoPorTurno"));
        response.put("data", filas);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/asistencia-procesada/inicializar")
    public ResponseEntity<Map<String, Object>> inicializarAsistenciaProcesada(@RequestBody Map<String, Object> body) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("resultado", "error");
        respuesta.put("mensaje", "El guardado individual fue reemplazado por Guardar general. Recargue la pantalla.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }

    @PostMapping("/asistencia-procesada/aprobar")
    public ResponseEntity<Map<String, Object>> aprobarAsistenciaProcesada(@RequestBody Map<String, Object> body) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("resultado", "error");
        respuesta.put("mensaje", "El guardado individual fue reemplazado por Guardar general. Recargue la pantalla.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }

    @PostMapping("/asistencia-procesada/finalizar")
    public ResponseEntity<Map<String, Object>> finalizarAsistenciaProcesada(@RequestBody Map<String, Object> body) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("resultado", "error");
        respuesta.put("mensaje", "El guardado individual fue reemplazado por Guardar general. Recargue la pantalla.");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
    }


    // Se invoca únicamente cuando la validación general no devuelve pendientes.
    // El SP vuelve a comprobar todas las reglas en servidor antes de insertar.
    @PostMapping("/marcaciones/validacion/consolidar")
    public ResponseEntity<Map<String, Object>> consolidarProgramacionValidada(
            @RequestBody Map<String, Object> request) {
        bloquearRutaLegacyAUXRH();
        Map<String, Object> respuesta = new LinkedHashMap<>();
        try {
            int grupo = Integer.parseInt(request.get("codiGrup").toString());
            String fecha = request.get("fechProg").toString();
            Integer usuario = request.get("usuavalida") == null ? null
                    : Integer.valueOf(request.get("usuavalida").toString());
            Map<String, Object> datos = service.consolidarProgramacion(grupo, fecha, usuario);
            respuesta.put("resultado", "ok");
            respuesta.put("data", datos);
            return ResponseEntity.ok(respuesta);
        } catch (IllegalArgumentException | java.time.DateTimeException | NullPointerException e) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Grupo, fecha o usuario inválido.");
            return ResponseEntity.badRequest().body(respuesta);
        } catch (org.springframework.dao.DataAccessException e) {
            Throwable causa = e;
            while (causa != null) {
                if (causa instanceof java.sql.SQLException) {
                    java.sql.SQLException sql = (java.sql.SQLException) causa;
                    int codigo = sql.getErrorCode();
                    if (codigo == 51002) {
                        respuesta.put("resultado", "sin_turnos");
                        respuesta.put("codigo", 51002);
                        respuesta.put("mensaje", "No existen horarios programados para el grupo y la fecha seleccionados.");
                        return ResponseEntity.ok(respuesta);
                    }
                    if (codigo == 51003 || codigo == 51005) {
                        respuesta.put("resultado", "pendiente");
                        respuesta.put("mensaje", "Todavía hay marcaciones pendientes o mal clasificadas.");
                        return ResponseEntity.status(org.springframework.http.HttpStatus.CONFLICT).body(respuesta);
                    }
                }
                causa = causa.getCause();
            }
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "No se pudo consolidar. Revise las reglas del historial y el log SQL.");
            return ResponseEntity.internalServerError().body(respuesta);
        }
    }

    // NUEVO: Consultar consolidado individual
    @GetMapping("/asistencia-procesada/consolidado")
    public ResponseEntity<Map<String, Object>> listarConsolidadoAsistencia(
            @RequestParam int codiAsisProc) {

        List<Map<String, Object>> filas =
                service.listarConsolidadoAsistencia(codiAsisProc, permisoAUXRH());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("resultado", "ok");
        response.put("data", filas);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/asistencia-procesada/excel-programacion-integral")
    public ResponseEntity<Map<String, Object>> exportarProgramacionIntegral(
            @RequestParam("codiAsisProc") int codiAsisProc) {
        bloquearRutaLegacyAUXRH();

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("resultado", "ok");
        respuesta.put("data",
                service.exportarProgramacionIntegral(codiAsisProc));

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/asistencia-procesada/guardar-general")
    public ResponseEntity<Map<String, Object>> guardarGeneralAtomico(
            @RequestBody Map<String, Object> body, Authentication authentication) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Usuario no autenticado.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuesta);
        }
        try {
            int usuario = service.obtenerCodigoUsuarioAutenticado(authentication.getName());
            int mes = Integer.parseInt(body.get("codiMes").toString());
            String empresaId = body.get("EmpresaId").toString().trim();
            if (!empresaId.matches("[0-9]{2}")) {
                throw new IllegalArgumentException("EmpresaId invalido.");
            }
            int departamento = Integer.parseInt(body.get("codiDepa").toString());
            int grupo = Integer.parseInt(body.get("codiGrup").toString());
            String fecha = java.time.LocalDate.parse(body.get("fechProc").toString()).toString();
            if (!(body.get("filasConsultadas") instanceof List)
                    || !(body.get("decisiones") instanceof List)) {
                throw new IllegalArgumentException("Faltan la captura consultada o las decisiones.");
            }
            // El navegador sigue enviando JSON; solamente Java -> SQL utiliza XML.
            String captura = filasAXml(body.get("filasConsultadas"), "filas", "fila", new String[]{
                    "codiAsisVali", "codiPers", "nombre", "codiGrup", "fechProg", "codiServ", "nombServ", "codiHora", "codiTurn", "ingr_prog", "sald_prog", "tipoTurn", "ingr_real", "sald_real", "es_prog_descanso", "es_prog_licencia", "es_prog_feriado", "es_feriado", "toleEntrPrev", "toleEntrPost", "toleSaliPrev", "toleSaliPost", "requiere_ajuste", "aprobar_antes", "aprobar_despues", "es_inasistencia", "minutos_tardanza", "minutos_salida_antes", "minutos_a_descontar", "origenHorario", "codiHoraextr",
                    "minutosPermanenciaAntesReal",
                    "minutosPermanenciaDespuesReal"
            });
            String decisiones = filasAXml(body.get("decisiones"), "decisiones", "decision",
                    new String[]{"codiAsisVali", "aproboAntes", "aproboDespues"});
            // El modelo anterior sigue disponible si no se envia el indicador.
            Object indicador = body.get("tratamientoPorTurno");
            boolean porTurno = false;
            if (body.containsKey("tratamientoPorTurno")) {
                if (!(indicador instanceof Boolean)) {
                    throw new IllegalArgumentException("tratamientoPorTurno debe ser booleano.");
                }
                porTurno = (Boolean) indicador;
            }
            String tratamientosXml = null;
            if (porTurno) {
                tratamientosXml = filasAXml(body.get("tratamientos"),
                        "tratamientos", "tratamiento",
                        new String[]{"codiAsisVali", "tipoTratamiento"});
            } else if (body.get("tratamientos") != null) {
                throw new IllegalArgumentException("Los tratamientos requieren el modelo por turno.");
            }
            // El usuario se resuelve con el JWT; no se toma del cuerpo de la petición.
            return ResponseEntity.ok(service.guardarGeneralAtomico(
                    mes, empresaId, departamento, grupo, fecha, usuario, captura, decisiones,
                    porTurno, tratamientosXml, permisoAUXRH()));
        } catch (IllegalArgumentException | java.time.DateTimeException | NullPointerException e) {
            e.printStackTrace();
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Los datos del guardado son invalidos.");
            return ResponseEntity.badRequest().body(respuesta);
        } catch (IllegalStateException e) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "No se encontro un usuario activo y unico.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(respuesta);
        } catch (org.springframework.dao.DataAccessException e) {
            Throwable causa = e;
            while (causa != null) {
                if (causa instanceof java.sql.SQLException) {
                    java.sql.SQLException sql = (java.sql.SQLException) causa;
                    if ((sql.getErrorCode() >= 51401 && sql.getErrorCode() <= 51424)
                            || (sql.getErrorCode() >= 51430 && sql.getErrorCode() <= 51436)
                            || (sql.getErrorCode() >= 51440 && sql.getErrorCode() <= 51449)) {
                        respuesta.put("resultado", "error");
                        respuesta.put("codigo", sql.getErrorCode());
                        respuesta.put("mensaje", sql.getMessage());
                        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
                    }
                }
                causa = causa.getCause();
            }
            e.printStackTrace();
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "No se pudo guardar el procesamiento completo. Vuelva a consultar antes de reintentar.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        } catch (Exception e) {
            e.printStackTrace();
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Error interno al guardar la asistencia.");
            return ResponseEntity.internalServerError().body(respuesta);
        }
    }


    // StAX pertenece al JDK: escapa &, <, > y conserva Unicode sin dependencias nuevas.
    // Los nombres de elementos proceden de la lista fija de campos, no del usuario.
    private String filasAXml(Object filas, String raiz, String elemento, String[] campos)
            throws javax.xml.stream.XMLStreamException {
        if (!(filas instanceof List)) throw new IllegalArgumentException("Se esperaba una lista de filas.");
        java.io.StringWriter texto = new java.io.StringWriter();
        javax.xml.stream.XMLStreamWriter xml = javax.xml.stream.XMLOutputFactory.newFactory()
                .createXMLStreamWriter(texto);
        try {
            xml.writeStartElement(raiz);
            for (Object fila : (List<?>) filas) {
                if (!(fila instanceof Map)) throw new IllegalArgumentException("Una fila tiene formato invalido.");
                Map<?, ?> datos = (Map<?, ?>) fila;
                xml.writeStartElement(elemento);
                for (String campo : campos) {
                    Object valor = datos.get(campo);
                    if (valor == null) continue; // Ausente en XML se interpreta como NULL en SQL.
                    xml.writeStartElement(campo);
                    xml.writeCharacters(valor instanceof Boolean
                            ? (((Boolean) valor) ? "1" : "0") : valor.toString());
                    xml.writeEndElement();
                }
                xml.writeEndElement();
            }
            xml.writeEndElement();
            xml.flush();
            return texto.toString();
        } finally {
            xml.close();
        }
    }

    @GetMapping("/asistencia-procesada/tratamientos/obtener")
    public ResponseEntity<Map<String, Object>> obtenerTratamientosAsistencia(@RequestParam int codiAsisProc) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        if (codiAsisProc <= 0) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Procesamiento invalido.");
            return ResponseEntity.badRequest().body(respuesta);
        }
        List<Map<String, Object>> filas = service.obtenerTratamientosAsistencia(codiAsisProc, permisoAUXRH());
        respuesta.put("resultado", "ok");
        respuesta.put("guardado", !filas.isEmpty());
        respuesta.put("data", filas);
        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/asistencia-procesada/tratamientos/guardar")
    public ResponseEntity<Map<String, Object>> guardarTratamientosAsistencia(
            @RequestBody Map<String, Object> body, Authentication authentication) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Usuario no autenticado.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuesta);
        }
        try {
            int usuario = service.obtenerCodigoUsuarioAutenticado(authentication.getName());
            int proceso = Integer.parseInt(body.get("codiAsisProc").toString());
            if (proceso <= 0 || !(body.get("filasConsultadas") instanceof List)
                    || !(body.get("tratamientos") instanceof List))
                throw new IllegalArgumentException("Falta la captura o los tratamientos.");
            String capturaXml = filasAXml(body.get("filasConsultadas"), "filas", "fila",
                    new String[]{"id", "empresa", "departamento", "persona", "turnos",
                            "es_prog_descanso", "es_prog_licencia", "es_prog_feriado", "es_feriado",
                            "minutosDescuento", "minutosPermanencia", "minutosIncidencia",
                            "es_inasistencia", "min_desc_inasistencia"});
            String tratamientosXml = filasAXml(body.get("tratamientos"), "tratamientos", "tratamiento",
                    new String[]{"codiPers", "tipoTratamiento"});
            return ResponseEntity.ok(service.guardarTratamientosAsistencia(
                    proceso, usuario, capturaXml, tratamientosXml, permisoAUXRH()));
        } catch (IllegalArgumentException | NullPointerException e) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Los datos de tratamiento son invalidos.");
            return ResponseEntity.badRequest().body(respuesta);
        } catch (IllegalStateException e) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "No se encontro un usuario activo y unico.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(respuesta);
        } catch (org.springframework.dao.DataAccessException e) {
            Throwable causa = e;
            while (causa != null) {
                if (causa instanceof java.sql.SQLException) {
                    java.sql.SQLException sql = (java.sql.SQLException) causa;
                    if ((sql.getErrorCode() >= 51501 && sql.getErrorCode() <= 51517)
                            || sql.getErrorCode() == 51530) {
                        respuesta.put("resultado", "error");
                        respuesta.put("codigo", sql.getErrorCode());
                        respuesta.put("mensaje", sql.getMessage());
                        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
                    }
                }
                causa = causa.getCause();
            }
            e.printStackTrace();
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "No se pudo guardar el lote de tratamientos. Consulte antes de reintentar.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        } catch (Exception e) {
            e.printStackTrace();
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Error interno al guardar tratamientos.");
            return ResponseEntity.internalServerError().body(respuesta);
        }
    }


    @GetMapping("/asistencia-procesada/bolsa-horas/saldos")
    public ResponseEntity<Map<String, Object>> obtenerSaldosBolsaAsistencia(@RequestParam int codiAsisProc) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        if (codiAsisProc <= 0) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Procesamiento invalido.");
            return ResponseEntity.badRequest().body(respuesta);
        }
        respuesta.put("resultado", "ok");
        respuesta.put("data", service.obtenerSaldosBolsaAsistencia(codiAsisProc, permisoAUXRH()));
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/departamentos/activos/listar/{empresaId}")
    public ResponseEntity<Map<String, Object>> listarDepartamentosActivos(
            @PathVariable String empresaId) {

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", Map.of(
                        "departamentos",
                        service.listarDepartamentosActivos(empresaId)
                )
        ));
    }

    @GetMapping("/bolsaHoras/movimientos/{codiPers}")
    public ResponseEntity<Map<String, Object>> listarMovimientosBolsaHoras(
            @PathVariable int codiPers) {

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", Map.of(
                        "movimientos",
                        service.listarMovimientosBolsaHoras(codiPers)
                )
        ));
    }

    @PostMapping("/bolsaHoras/registrar")
    public ResponseEntity<Map<String, Object>> registrarMovimientoBolsaHoras(
            @RequestBody Map<String, Object> body,
            Authentication authentication) {

        Map<String, Object> respuesta = new LinkedHashMap<>();

        // Validar autenticacion
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {

            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Usuario no autenticado.");

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(respuesta);
        }

        try {

            // Obtener usuario autenticado
            int usuaRegi = service.obtenerCodigoUsuarioAutenticado(
                    authentication.getName());

            // Obtener datos del movimiento
            int codiPers = Integer.parseInt(
                    body.get("codiPers").toString());

            int tipo = Integer.parseInt(
                    body.get("tipo").toString());

            int cantidad = Integer.parseInt(
                    body.get("cantidad").toString());

            String observacion = body.get("observacion") == null
                    ? ""
                    : body.get("observacion").toString().trim();

            // Validaciones
            if (codiPers <= 0) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un trabajador.");
            }

            if (tipo != 1 && tipo != 2) {
                throw new IllegalArgumentException(
                        "Tipo de movimiento invalido.");
            }

            if (cantidad <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor a cero.");
            }

            if (observacion.isEmpty()) {
                throw new IllegalArgumentException(
                        "Debe ingresar una observacion.");
            }

            if (observacion.length() > 500) {
                throw new IllegalArgumentException(
                        "La observacion no debe superar los 500 caracteres.");
            }

            // Registrar movimiento
            Map<String, Object> resultado =
                    service.registrarMovimientoBolsaHoras(
                            codiPers,
                            tipo,
                            cantidad,
                            observacion,
                            usuaRegi
                    );

            return ResponseEntity.ok(resultado);

        } catch (IllegalArgumentException e) {

            respuesta.put("resultado", "error");
            respuesta.put("mensaje", e.getMessage());

            return ResponseEntity.badRequest().body(respuesta);

        } catch (NullPointerException e) {

            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Faltan datos obligatorios.");

            return ResponseEntity.badRequest().body(respuesta);

        } catch (IllegalStateException e) {

            respuesta.put("resultado", "error");
            respuesta.put("mensaje",
                    "No se encontro un usuario activo y unico.");

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(respuesta);

        } catch (org.springframework.dao.DataAccessException e) {

            Throwable causa = e;

            while (causa != null) {

                if (causa instanceof java.sql.SQLException) {

                    java.sql.SQLException sql =
                            (java.sql.SQLException) causa;

                    if (sql.getErrorCode() >= 51601
                            && sql.getErrorCode() <= 51610) {

                        respuesta.put("resultado", "error");
                        respuesta.put("codigo", sql.getErrorCode());
                        respuesta.put("mensaje", sql.getMessage());

                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(respuesta);
                    }
                }

                causa = causa.getCause();
            }

            e.printStackTrace();

            respuesta.put("resultado", "error");
            respuesta.put("mensaje",
                    "No se pudo confirmar el registro. Consulte los movimientos antes de reintentar.");

            return ResponseEntity.internalServerError().body(respuesta);

        } catch (Exception e) {

            e.printStackTrace();

            respuesta.put("resultado", "error");
            respuesta.put("mensaje",
                    "Error interno al registrar el movimiento.");

            return ResponseEntity.internalServerError().body(respuesta);
        }
    }

    @GetMapping("/asistencia-procesada/excel-marcaciones-sin-programacion")
    public ResponseEntity<?> listarMarcacionesSinProgramacion(
            @RequestParam Integer codiAsisProc) {
        Integer aux = permisoAUXRH();

        try {

            return ResponseEntity.ok(Map.of(
                    "resultado", "ok",
                    "data", service.listarMarcacionesSinProgramacion(
                            codiAsisProc, aux)
            ));

        } catch (Exception e) {

            return ResponseEntity.status(500).body(Map.of(
                    "resultado", "error",
                    "mensaje", "Error al consultar marcaciones sin programación"
            ));
        }
    }

    @GetMapping("/asistencia-procesada/reporte-rango")
    public ResponseEntity<Map<String, Object>> obtenerAsistenciaProcesadaReporteRango(
            @RequestParam("EmpresaId") String EmpresaId,
            @RequestParam("codiDepa") Integer codiDepa,
            @RequestParam("codiGrup") Integer codiGrup,
            @RequestParam("codiMes") Integer codiMes,
            @RequestParam("fechaDesde") String fechaDesde,
            @RequestParam("fechaHasta") String fechaHasta) {
        Integer aux = permisoAUXRH();

        Map<String, Object> response = new LinkedHashMap<>();

        try {

            List<Map<String, Object>> registros =
                    service.obtenerAsistenciaProcesadaReporteRango(
                            EmpresaId,
                            codiDepa,
                            codiGrup,
                            codiMes,
                            fechaDesde,
                            fechaHasta, aux
                    );

            response.put("resultado", "ok");
            response.put("data", registros);
            response.put("total", registros.size());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {

            response.put("resultado", "error");
            response.put("mensaje", e.getMessage());

            return ResponseEntity.badRequest().body(response);

        } catch (Exception e) {

            e.printStackTrace();

            response.put("resultado", "error");
            response.put("mensaje",
                    "Error al obtener el reporte de asistencia procesada.");

            return ResponseEntity.internalServerError().body(response);
        }
    }
    @GetMapping("/programacion/misServicios")
    public ResponseEntity<Map<String, Object>> listarMisServiciosProgramacion() {
        Integer permiso = permisoAUXRH();
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("resultado", "ok");
        r.put("restringido", permiso != null);
        r.put("data", service.listarMisServiciosProgramacion(permiso));
        return ResponseEntity.ok(r);
    }


    // NUEVO: consulta de servicios autorizados para procesamiento.
    @GetMapping("/asistencia/procesada/servicios")
    public ResponseEntity<Map<String, Object>> listarServiciosProcesamiento(
            @RequestParam Integer codiGrup,
            @RequestParam String fechProc) {
        Integer usecodAUXRH = permisoAUXRH();
        List<Map<String, Object>> servicios = service.listarServiciosProcesamiento(
                codiGrup, fechProc, usecodAUXRH);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("servicios", servicios);
        data.put("esAUXRH", usecodAUXRH != null);
        data.put("permisoPiloto",
                usecodAUXRH != null ||
                        esSupervisorPermiso(usuarioMarcacionAutenticado()));
        data.put("tienePermisos", !service.permisosJornadaPiloto(codiGrup, java.time.LocalDate.parse(fechProc).toString(), usecodAUXRH).isEmpty());
        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("resultado", "ok");
        resultado.put("data", data);
        return ResponseEntity.ok(resultado);
    }


    private int usuarioMarcacionAutenticado() {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken)
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no autenticado");
        return service.obtenerCodigoUsuarioAutenticado(auth.getName());
    }

    private boolean estadoServicio(Map<String,Object> fila, String estado) {
        return estado.equalsIgnoreCase(String.valueOf(fila.get("EstadoServicio")));
    }

    // Una consulta de alcance por usuario: jamás devuelve turnos de servicios ajenos.
    // Las escrituras se validan de nuevo en el SP, no con el estado de esta respuesta.
    @GetMapping("/asistencia/procesada/turnos-autorizados")
    public ResponseEntity<Map<String, Object>> consultarTurnosAutorizados(
            @RequestParam int codiGrup, @RequestParam String fechProc) {
        Integer aux = permisoAUXRH();
        String fecha = java.time.LocalDate.parse(fechProc).toString();
        return ResponseEntity.ok(respuestaAlcanceServicio(codiGrup, fecha, aux, true));
    }

    // Solo añade el identificador de un turno ordinario inequívoco a filas ya autorizadas.
    // La autorización y la validación definitiva siguen en los SP de permisos.
    private List<Map<String,Object>> filasConDetallePermiso(List<Map<String,Object>> filas) {
        Map<String,Integer> cache = new HashMap<>();
        List<Map<String,Object>> salida = new java.util.ArrayList<>();
        for (Map<String,Object> fila : filas) {
            Map<String,Object> r = new LinkedHashMap<>(fila);
            Object hora = r.get("codiHora"), inicio = r.get("ingr_prog"), fin = r.get("sald_prog");
            if (r.get("codiHoraDeta") == null && hora instanceof Number
                    && ((Number)hora).intValue() > 3 && inicio != null && fin != null
                    && "ORDINARIO".equalsIgnoreCase(String.valueOf(r.get("origenHorario")))
                    && r.get("codiHoraextr") == null) {
                int codigo = ((Number)hora).intValue();
                String ini = inicio.toString(), sal = fin.toString();
                String clave = codigo + "|" + ini + "|" + sal;
                if (!cache.containsKey(clave)) cache.put(clave, service.detalleHorarioPermiso(codigo, ini, sal));
                Integer detalle = cache.get(clave);
                if (detalle != null) r.put("codiHoraDeta", detalle);
            }
            salida.add(r);
        }
        return salida;
    }

    private Map<String,Object> respuestaAlcanceServicio(int codiGrup, String fecha, Integer aux, boolean cargarPendientes) {
        List<Map<String,Object>> servicios = service.listarServiciosProcesamiento(codiGrup, fecha, aux);
        java.util.Set<String> autorizados = new java.util.HashSet<>();
        java.util.Set<String> pendientes = new java.util.HashSet<>();
        java.util.Set<String> cerrados = new java.util.HashSet<>();
        java.util.Set<String> bloqueados = new java.util.HashSet<>();
        for (Map<String,Object> x : servicios) {
            String id = String.valueOf(x.get("codiServ"));
            autorizados.add(id);
            if (estadoServicio(x, "PROCESADO")) cerrados.add(id);
            else if (estadoServicio(x, "PENDIENTE")) pendientes.add(id);
            else bloqueados.add(id);
        }
        List<Map<String,Object>> guardadas = new java.util.ArrayList<>();
        List<Map<String,Object>> filas = new java.util.ArrayList<>();
        List<Map<String,Object>> validacion = new java.util.ArrayList<>();
        if (!cerrados.isEmpty() || !bloqueados.isEmpty()) {
            for (Map<String,Object> r : service.obtenerAsistenciaProcesada(codiGrup, fecha, aux)) {
                String id = String.valueOf(r.get("codiServ"));
                if (!autorizados.contains(id)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Respuesta de detalle fuera del alcance");
                if (cerrados.contains(id) || bloqueados.contains(id)) guardadas.add(r);
            }
        }
        if (cargarPendientes && !pendientes.isEmpty()) {
            for (Map<String,Object> r : service.consultarTurnosAutorizados(codiGrup, fecha, aux)) {
                String id = String.valueOf(r.get("codiServ"));
                if (!autorizados.contains(id)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Respuesta diaria fuera del alcance");
                if (pendientes.contains(id)) filas.add(r);
            }
        }
        Map<String,Object> respuesta = new LinkedHashMap<>();
        respuesta.put("resultado", "ok");
        respuesta.put("data", filas);
        respuesta.put("guardadas", guardadas);
        respuesta.put("validacion", validacion);
        respuesta.put("servicios", servicios);
        respuesta.put("bloqueados", bloqueados);
        List<Map<String,Object>> permisos = new java.util.ArrayList<>();
        for (Map<String,Object> p : service.permisosJornadaPiloto(codiGrup, fecha, aux)) {
            if (!autorizados.contains(String.valueOf(p.get("codiServ")))) continue;
            Map<String,Object> m = new LinkedHashMap<>();
            for (String k : new String[]{"IdPermiso","codiPers","codiServ","codiGrup","minutosPermiso","tipoTratamiento","codiTipoPermiso","nombTipoPermiso","codiHoraDeta","codiHoraextr","origenHorario","observacion"}) m.put(k,p.get(k));
            m.put("fecha",fecha);
            m.put("ingr_prog", horaPermisoTexto(p.get("inicioProgramado")));
            m.put("sald_prog", horaPermisoTexto(p.get("finProgramado")));
            m.put("horaInicio", horaPermisoTexto(p.get("horaInicioPermiso")));
            m.put("horaFin", horaPermisoTexto(p.get("horaFinPermiso")));
            permisos.add(m);
        }
        respuesta.put("permisos", permisos);
        if (!permisos.isEmpty()) respuesta.put("data", filasConDetallePermiso(filas));
        return respuesta;
    }

    @PostMapping("/asistencia/procesada/preparar")
    public ResponseEntity<Map<String,Object>> prepararAsistenciaPorServicio(
            @RequestParam int codiGrup, @RequestParam String fechProc) {
        Integer aux = permisoAUXRH();
        String fecha = java.time.LocalDate.parse(fechProc).toString();
        try {
            int usuario = usuarioMarcacionAutenticado();
            Map<String,Object> validacion = service.validarPendientesPorServicio(codiGrup, fecha, usuario, aux);
            boolean sinIncidencias = validacion.get("validacion") instanceof List && ((List<?>) validacion.get("validacion")).isEmpty();
            Map<String,Object> cuerpo = respuestaAlcanceServicio(codiGrup, fecha, aux, sinIncidencias);
            Object pendientes = validacion.get("validacion");
            if (pendientes instanceof List && (aux != null || esSupervisorPermiso(usuario))) {
                @SuppressWarnings("unchecked")
                List<Map<String,Object>> filas = (List<Map<String,Object>>) pendientes;
                pendientes = filasConDetallePermiso(filas);
            }
            cuerpo.put("validacion", pendientes);
            return ResponseEntity.ok(cuerpo);
        } catch (IllegalStateException ex) {
            Map<String,Object> respuesta = new LinkedHashMap<>();
            respuesta.put("resultado", "error"); respuesta.put("mensaje", ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
        } catch (org.springframework.dao.DataAccessException ex) {
            Map<String,Object> respuesta = new LinkedHashMap<>(); respuesta.put("resultado", "error");
            Throwable causa = ex;
            while (causa != null) {
                if (causa instanceof java.sql.SQLException) {
                    java.sql.SQLException sql = (java.sql.SQLException) causa;
                    if ((sql.getErrorCode() >= 51000 && sql.getErrorCode() <= 51049) || (sql.getErrorCode() >= 52000 && sql.getErrorCode() <= 52899)) {
                        respuesta.put("codigo", sql.getErrorCode()); respuesta.put("mensaje", sql.getMessage());
                        return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
                    }
                }
                causa = causa.getCause();
            }
            ex.printStackTrace(); respuesta.put("mensaje", "No se pudo preparar la asistencia. Verifique los SP protegidos y el log SQL.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
    }


    @PostMapping("/asistencia-procesada/consolidado/excel")
    public ResponseEntity<Map<String, Object>> guardarConsolidadoExcel(
            @RequestBody Map<String, Object> body, Authentication authentication) {
        Map<String, Object> respuesta = new LinkedHashMap<>();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof org.springframework.security.authentication.AnonymousAuthenticationToken) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Usuario no autenticado.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuesta);
        }
        try {
            int proceso = contextoMarcacion(body, "codiAsisProc");
            List<Map<String, Object>> filas = service.guardarConsolidadoExcel(proceso, authentication.getName());
            respuesta.put("resultado", "ok");
            respuesta.put("data", filas);
            return ResponseEntity.ok(respuesta);
        } catch (IllegalArgumentException e) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "Procesamiento invalido.");
            return ResponseEntity.badRequest().body(respuesta);
        } catch (IllegalStateException e) {
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "No se identifico un usuario activo y unico.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(respuesta);
        } catch (org.springframework.dao.DataAccessException e) {
            Throwable causa = e;
            while (causa != null) {
                if (causa instanceof java.sql.SQLException) {
                    java.sql.SQLException sql = (java.sql.SQLException) causa;
                    if (sql.getErrorCode() >= 51901 && sql.getErrorCode() <= 51912) {
                        respuesta.put("resultado", "error");
                        respuesta.put("codigo", sql.getErrorCode());
                        respuesta.put("mensaje", sql.getMessage());
                        return ResponseEntity.status(sql.getErrorCode() == 51906 || sql.getErrorCode() == 51907
                                ? HttpStatus.FORBIDDEN : HttpStatus.CONFLICT).body(respuesta);
                    }
                }
                causa = causa.getCause();
            }
            e.printStackTrace();
            respuesta.put("resultado", "error");
            respuesta.put("mensaje", "No se pudo guardar o consultar el consolidado. Revise el log SQL.");
            return ResponseEntity.internalServerError().body(respuesta);
        }
    }


    private String horaPermisoTexto(Object v) {
        if (v instanceof java.sql.Timestamp) return ((java.sql.Timestamp)v).toLocalDateTime().toLocalTime().toString().substring(0,5);
        if (v instanceof java.time.LocalDateTime) return ((java.time.LocalDateTime)v).toLocalTime().toString().substring(0,5);
        String s=String.valueOf(v);
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("[ T](\\d{2}:\\d{2})").matcher(s);
        return m.find()?m.group(1):"";
    }

    private int actorPermisoPiloto(Integer aux) {

        int actor = usuarioMarcacionAutenticado();

        if ((aux == null && !esSupervisorPermiso(actor))
                || (aux != null && actor != aux)) {

            throw new org.springframework.web.server
                    .ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuario no autorizado para registrar permisos."
            );
        }

        return actor;
    }

    // El contexto de autorización se obtiene del JWT, no de la petición.
    @GetMapping("/asistencia/permisos/sin-turno")
    public ResponseEntity<Map<String, Object>> consultarPermisosSinTurno(
            @RequestParam("codiGrup") int codiGrup, @RequestParam("fecha") String fecha) {
        Integer aux = permisoAUXRH();
        int actor = actorPermisoPiloto(aux);
        try {
            if (codiGrup <= 0) throw new IllegalArgumentException("Grupo inválido.");
            String dia = java.time.LocalDate.parse(fecha).toString();
            return ResponseEntity.ok(Map.of("resultado", "ok", "data",
                    service.consultarPermisosSinTurno(codiGrup, dia, actor, aux)));
        } catch (java.time.DateTimeException e) {
            return errorPermisoPiloto(new IllegalArgumentException("Fecha inválida."));
        } catch (Exception e) {
            return errorPermisoPiloto(e);
        }
    }

    @PostMapping("/asistencia/permisos/sin-turno")
    public ResponseEntity<Map<String, Object>> anularPermisoSinTurno(@RequestBody Map<String, Object> b) {
        Integer aux = permisoAUXRH();
        int actor = actorPermisoPiloto(aux);
        try {
            int grupo = contextoMarcacion(b, "codiGrup"), id = contextoMarcacion(b, "IdPermiso");
            String fecha = java.time.LocalDate.parse(String.valueOf(b.get("fecha"))).toString();
            String huella = String.valueOf(b.get("huella"));
            if (grupo <= 0 || id <= 0 || !huella.matches("[0-9A-F]{64}")) {
                throw new IllegalArgumentException("Confirmación de permiso inválida.");
            }
            return ResponseEntity.ok(Map.of("resultado", "ok", "data",
                    service.anularPermisoSinTurno(grupo, fecha, actor, aux, id, huella)));
        } catch (java.time.DateTimeException e) {
            return errorPermisoPiloto(new IllegalArgumentException("Fecha inválida."));
        } catch (Exception e) {
            return errorPermisoPiloto(e);
        }
    }


    @GetMapping("/asistencia/permisos/piloto")
    public ResponseEntity<Map<String,Object>> consultarPermisoPiloto(@RequestParam int codiGrup,
                                                                     @RequestParam String fecha,@RequestParam int codiServ,@RequestParam int codiPers,
                                                                     @RequestParam(name = "codiHoraDeta", required = false) Integer codiHoraDeta) {
        Integer aux=permisoAUXRH(); int actor=actorPermisoPiloto(aux);
        try {
            if (codiHoraDeta != null && codiHoraDeta <= 0) throw new IllegalArgumentException("Detalle de horario invalido.");
            Map<String, Object> fila = service.operarPermisoPiloto(
                    "C",
                    codiGrup,
                    java.time.LocalDate.parse(fecha).toString(),
                    codiServ,
                    codiPers,
                    actor,
                    aux,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    aux == null ? "SUPERV" : "AUXRH",
                    codiHoraDeta
            );
            return ResponseEntity.ok(Map.of("resultado","ok","data",fila,"tipos",service.tiposPermisoPiloto()));
        } catch (Exception e) { return errorPermisoPiloto(e); }
    }

    @PostMapping("/asistencia/permisos/piloto")
    public ResponseEntity<Map<String,Object>> guardarPermisoPiloto(@RequestBody Map<String,Object> b) {
        Integer aux=permisoAUXRH(); int actor=actorPermisoPiloto(aux);
        try {
            int grupo=contextoMarcacion(b,"codiGrup"), serv=contextoMarcacion(b,"codiServ"), pers=contextoMarcacion(b,"codiPers");
            String fecha=java.time.LocalDate.parse(String.valueOf(b.get("fecha"))).toString();
            Integer id=b.get("IdPermiso")==null?null:contextoMarcacion(b,"IdPermiso");
            Integer codiHoraDeta=b.get("codiHoraDeta")==null?null:contextoMarcacion(b,"codiHoraDeta");
            boolean anular=Boolean.TRUE.equals(b.get("anular"));
            String ini=anular?null:String.valueOf(b.get("horaInicio")),fin=anular?null:String.valueOf(b.get("horaFin"));
            String tipo=anular?null:String.valueOf(b.get("tipoTratamiento"));
            String obs=b.get("observacion")==null?null:String.valueOf(b.get("observacion"));
            if (!anular && (!ini.matches("[0-2][0-9]:[0-5][0-9]") || !fin.matches("[0-2][0-9]:[0-5][0-9]") || !("P".equals(tipo)||"B".equals(tipo)))) throw new IllegalArgumentException("Horas o tratamiento invalidos.");
            if(obs!=null && obs.length()>250) throw new IllegalArgumentException("Observacion demasiado larga.");
            Integer codiTipoPermiso=anular?null:contextoMarcacion(b,"codiTipoPermiso");
            if (!anular && (codiTipoPermiso==null || codiTipoPermiso<=0)) throw new IllegalArgumentException("Seleccione el tipo de permiso.");
            Map<String, Object> fila = service.operarPermisoPiloto(
                    anular ? "A" : "G",
                    grupo,
                    fecha,
                    serv,
                    pers,
                    actor,
                    aux,
                    id,
                    ini,
                    fin,
                    tipo,
                    obs,
                    codiTipoPermiso,
                    aux == null ? "SUPERV" : "AUXRH",
                    codiHoraDeta
            );
            return ResponseEntity.ok(Map.of("resultado","ok","data",fila));
        } catch(Exception e) { return errorPermisoPiloto(e); }
    }
    private ResponseEntity<Map<String,Object>> errorPermisoPiloto(Exception e) {
        Throwable x=e;
        while(x!=null) {
            if(x instanceof java.sql.SQLException) {
                java.sql.SQLException q=(java.sql.SQLException)x;
                if(q.getErrorCode()>=52000 && q.getErrorCode()<=52899)
                    return ResponseEntity.status(q.getErrorCode()==52805||q.getErrorCode()==52005?HttpStatus.FORBIDDEN:HttpStatus.CONFLICT)
                            .body(Map.of("resultado","error","mensaje",q.getMessage(),"codigo",q.getErrorCode()));
            }
            x=x.getCause();
        }
        if(e instanceof IllegalArgumentException) return ResponseEntity.badRequest().body(Map.of("resultado","error","mensaje","Datos de permiso invalidos."));
        e.printStackTrace(); return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("resultado","error","mensaje","No se pudo completar la operacion del permiso. Revise el log."));
    }

    private boolean esSupervisorPermiso(int actor) {

        Authentication auth =
                org.springframework.security.core.context
                        .SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof org.springframework.security
                .authentication.AnonymousAuthenticationToken) {

            return false;
        }

        return service.esSupervisorActivo(
                auth.getName(),
                actor
        );
    }
    @GetMapping("/asistencia-procesada/reporte-ajustes-marcaciones")
    public ResponseEntity<Map<String, Object>> listarReporteAjustesMarcaciones(
            @RequestParam("codiAsisProc") int codiAsisProc) {

        Integer aux = permisoAUXRH();

        Map<String, Object> respuesta = new LinkedHashMap<>();

        if (aux != null ||
                !esSupervisorPermiso(usuarioMarcacionAutenticado())) {

            respuesta.put("resultado", "error");
            respuesta.put("mensaje",
                    "No tiene autorización para consultar este reporte.");

            return ResponseEntity.status(403).body(respuesta);
        }

        try {

            List<Map<String, Object>> registros =
                    service.listarReporteAjustesMarcaciones(
                            codiAsisProc,
                            aux
                    );

            respuesta.put("resultado", "ok");
            respuesta.put("data", registros);
            respuesta.put("total", registros.size());

            return ResponseEntity.ok(respuesta);

        } catch (IllegalArgumentException e) {

            respuesta.put("resultado", "error");
            respuesta.put("mensaje", e.getMessage());

            return ResponseEntity.badRequest().body(respuesta);

        } catch (Exception e) {

            respuesta.put("resultado", "error");
            respuesta.put("mensaje",
                    "Error al consultar el reporte de ajustes de marcaciones.");

            return ResponseEntity.status(500).body(respuesta);
        }
    }

    @GetMapping("/asistencia-procesada/reporte-marcaciones-comparativo")
    public ResponseEntity<Map<String, Object>> listarReporteMarcacionesComparativo(
            @RequestParam("codiAsisProc") int codiAsisProc) {

        // Exactamente el mismo alcance de acceso del reporte de ajustes.
        Integer aux = permisoAUXRH();
        if (aux != null || !esSupervisorPermiso(usuarioMarcacionAutenticado())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "resultado", "error",
                    "mensaje", "No tiene autorización para consultar este reporte."));
        }

        try {
            Map<String, Object> data = service.listarReporteMarcacionesComparativo(
                    codiAsisProc, aux);

            return ResponseEntity.ok(Map.of(
                    "resultado", "ok",
                    "data", data));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", e.getMessage()));

        } catch (Exception e) {
            // Traducir únicamente los errores funcionales conocidos del SP.
            Throwable causa = e;
            while (causa != null) {
                if (causa instanceof java.sql.SQLException) {
                    java.sql.SQLException sql = (java.sql.SQLException) causa;
                    if (sql.getErrorCode() == 58200) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                                "resultado", "error",
                                "mensaje", "Reporte exclusivo de supervisores."));
                    }
                    if (sql.getErrorCode() == 58201 || sql.getErrorCode() == 58202) {
                        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                                "resultado", "error",
                                "mensaje", "No existe una asistencia cerrada con turnos para este código."));
                    }
                }
                causa = causa.getCause();
            }

            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "resultado", "error",
                    "mensaje", "Error al consultar el comparativo de marcaciones."));
        }
    }

    @GetMapping("/minutosIncidencia/movimientos/{codiPers}")
    public ResponseEntity<Map<String, Object>> listarMinutosIncidencia(

            @PathVariable int codiPers,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaFin,

            @RequestParam(defaultValue = "T")
            String tipoTratamiento,

            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof
                org.springframework.security.authentication.AnonymousAuthenticationToken) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("resultado", "error",
                            "mensaje", "Usuario no autenticado."));
        }

        tipoTratamiento = tipoTratamiento.trim().toUpperCase(
                java.util.Locale.ROOT);

        if (codiPers <= 0
                || !List.of("T", "P", "B").contains(tipoTratamiento)
                || ((fechaInicio == null) != (fechaFin == null))
                || (fechaInicio != null
                && fechaFin != null
                && fechaInicio.isAfter(fechaFin))) {

            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error",
                    "mensaje", "Filtros de consulta invalidos."
            ));
        }

        Integer aux;
        Integer codigo;

        try {
            aux = permisoAUXRH();

            codigo = service.obtenerCodigoUsuarioAutenticado(
                    authentication.getName());

        } catch (IllegalStateException | IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "resultado", "error",
                            "mensaje", "Usuario no autorizado."
                    ));
        }

        // Acceso piloto: supervisor 1374 y AUXRH autorizados.
        if (aux == null && !Integer.valueOf(1374).equals(codigo)) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "resultado", "error",
                            "mensaje", "Sin permiso para consultar incidencias."
                    ));
        }

        List<Map<String, Object>> movimientos =
                service.listarMinutosIncidencia(
                        codiPers,
                        fechaInicio,
                        fechaFin,
                        tipoTratamiento,
                        aux
                );

        long totalMinutos = movimientos.stream()
                .mapToLong(m ->
                        ((Number) m.get("minutos_incidencia")).longValue()
                )
                .sum();

        Map<String, Object> data = new LinkedHashMap<>();

        data.put("movimientos", movimientos);
        data.put("totalRegistros", movimientos.size());
        data.put("totalMinutos", totalMinutos);
        data.put("rangoCompleto", true);

        return ResponseEntity.ok(Map.of(
                "resultado", "ok",
                "data", data
        ));
    }
    @GetMapping("/bolsaHoras/historial/{codiPers}")
    public ResponseEntity<Map<String, Object>> listarHistorialBolsaHoras(
            @PathVariable("codiPers") int codiPers,
            @RequestParam(name = "fechaInicio", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(name = "fechaFin", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof
                org.springframework.security.authentication.AnonymousAuthenticationToken) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("resultado", "error",
                            "mensaje", "Usuario no autenticado."));
        }

        if (codiPers <= 0 || ((fechaInicio == null) != (fechaFin == null))
                || (fechaInicio != null && fechaFin != null
                && fechaInicio.isAfter(fechaFin))) {
            return ResponseEntity.badRequest().body(Map.of(
                    "resultado", "error", "mensaje", "Filtros de consulta invalidos."));
        }

        Integer codigo;
        try {
            codigo = service.obtenerCodigoUsuarioAutenticado(authentication.getName());
            if (permisoAUXRH() != null || !Integer.valueOf(1374).equals(codigo)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "resultado", "error",
                        "mensaje", "Sin permiso para consultar el historial global de bolsa."));
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "resultado", "error", "mensaje", "Usuario no autorizado."));
        }

        Map<String, Object> data = service.listarHistorialBolsaHoras(
                codiPers, fechaInicio, fechaFin);
        return ResponseEntity.ok(Map.of("resultado", "ok", "data", data));
    }

}




