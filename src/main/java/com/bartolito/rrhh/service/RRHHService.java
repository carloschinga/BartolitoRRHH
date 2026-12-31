package com.bartolito.rrhh.service;

import com.bartolito.rrhh.repository.RRHHRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class RRHHService {

    private final RRHHRepository repository;


    public Integer obtenerPermisoAUXRH(String username) {
        return repository.obtenerPermisoAUXRH(username);
    }

    public RRHHService(RRHHRepository repository) {
        this.repository = repository;
    }

    public List<Map<String, Object>> obtenerdTurnos() {
        return repository.obtenerTurnos();
    }

    public Map<String, Object> seleccionarTurnoPorCodigo(int codiTurn) {
        List<Map<String, Object>> results = repository.seleccionarTurnoPorCodigo(codiTurn);

        if (results.isEmpty()) {
            throw new NoSuchElementException("El turno con código " + codiTurn + " no fue encontrado.");
            // return Collections.singletonMap("mensaje", "No existe turno con código " +
            // codiTurn);
        }
        return results.get(0);
    }

    public int agregarTurno(String nombTurn, String ingrTurn, String saldTurn) {
        return repository.agregarTurno(nombTurn, ingrTurn, saldTurn);
    }

    public void editarTurno(int codiTurn, String nombTurn, String ingrTurn, String saldTurn) {

        int filasAfectadas = repository.editarTurno(codiTurn, nombTurn, ingrTurn, saldTurn);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException("No se pudo editar el turno. El código " + codiTurn + " no existe.");
        }
    }

    /*
     * ====================== SECCIÓN DE LA GESTIÓN HORARIO ======================
     */

    public String obtenerSiguienteCorrelativo(String tipo, Integer codiEmpr) {
        return repository.obtenerSiguienteCorrelativo(tipo, codiEmpr);
    }

    public List<Map<String, Object>> obtenerHorarioPorEmpresa(int codiEmpr) {
        return repository.obtenerHorarioPorEmpresa(codiEmpr);
    }

    public List<Map<String, Object>> obtenerHorarioPorEmpresaTurnos(String EmpresaId) {
        return repository.obtenerHorarioPorEmpresaTurnos(EmpresaId);
    }

    public Map<String, Object> seleccionarHorarioPorCodigo(int codiHora) {
        List<Map<String, Object>> results = repository.seleccionarHorarioPorCodigo(codiHora);

        if (results.isEmpty()) {
            throw new NoSuchElementException("El horario con código " + codiHora + " no fue encontrado.");
            // return Collections.singletonMap("mensaje", "No existe turno con código " +
            // codiTurn);
        }
        return results.get(0);
    }

    public int agregarHorario(String nombHora, String cortHora, Integer usuacrea, Integer codiEmpr) {
        return repository.agregarHorario(nombHora, cortHora, usuacrea, codiEmpr);
    }

    public int editarHorario(Integer codiHora, String nombHora, String cortHora, Integer usuamodi, Integer codiEmpr,
                             Integer anulHora) {

        return repository.editarHorario(codiHora, nombHora, cortHora, usuamodi, codiEmpr, anulHora);

    }

    /*
     * ====================== SECCIÓN DE GESTION DETALLE HORARIO
     * ======================
     */

    public List<Map<String, Object>> obtenerHorarioDetalle() {
        return repository.obtenerHorarioDetalle();
    }

    public List<Map<String, Object>> seleccionarHorarioDetallePorCodigo(Integer codiHora) {

        List<Map<String, Object>> results = repository.seleccionarHorarioDetallePorCodigo(codiHora);

        return results;
    }

    public int agregarHorarioDetalle(Integer codiHora, Integer codiTurn, Integer anulTurn, Integer usuacrea) {
        return repository.agregarHorarioDetalle(codiHora, codiTurn, anulTurn, usuacrea);
    }

    public void editarHorarioDetalle(Integer codiHoraDeta, Integer codiHora, Integer codiTurn, Integer anulTurn,
                                     Integer usuamodi) {

        int filasAfectadas = repository.editarHorarioDetalle(codiHoraDeta, codiHora, codiTurn, anulTurn, usuamodi);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException("No se pudo editar el detalle. El código " + codiHoraDeta + " no existe.");
        }
    }

    public void eliminarHorarioDetalle(Integer codiHoraDeta, Integer codiHora, Integer codiTurn, Integer usuamodi) {

        int filasAfectadas = repository.editarHorarioDetalle(codiHoraDeta, codiHora, codiTurn, 1, usuamodi);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException(
                    "No se pudo eliminar (anular) el detalle. El código " + codiHoraDeta + " no existe.");
        }
    }

    /*====================== SECCIÓN DE AJUSTE DE PROGRAMACION  ======================*/
    public int ajusteCancelacion(Integer codiGrup, String fechProg, Integer codiServ, Integer codiPers, Integer usuario, Integer usecodAUXRH) {
        return repository.ajusteCancelacion(codiGrup, fechProg, codiServ, codiPers, usuario, usecodAUXRH);
    }

    public int ajusteIntercambio(Integer codiGrup, String fechProg, Integer codiServA, Integer persA,Integer codiServB,  Integer persB, Integer usuario, Integer usecodAUXRH) {
        return repository.ajusteIntercambio(codiGrup, fechProg, codiServA, persA,codiServB, persB, usuario, usecodAUXRH);
    }

    public int ajusteReemplazo(Integer codiGrup, String fechProg, Integer codiServ, Integer persSale, Integer persEntra, Integer usuario, Integer usecodAUXRH) {
        return repository.ajusteReemplazo(codiGrup, fechProg, codiServ, persSale, persEntra, usuario, usecodAUXRH);
    }

    public int ajusteCambioHorario(Integer codiGrup, String fechProg, Integer codiServ, Integer codiPers, Integer codiHoraNueva, Integer usuario, Integer usecodAUXRH) {
        return repository.ajusteCambioHorario(codiGrup, fechProg, codiServ, codiPers, codiHoraNueva, usuario, usecodAUXRH);
    }

    public int ajusteCambioServicio(Integer codiGrup,String fechProg,Integer codiServBase,Integer codiPersBase,Integer codiHoraBase,Integer codiServNuevo,Integer usuario, Integer usecodAUXRH) {
        return repository.ajusteCambioServicio(codiGrup,fechProg,codiServBase,codiPersBase,codiHoraBase,codiServNuevo,usuario, usecodAUXRH);
    }

    public List<Map<String, Object>> listarAjustesHorarioPorPersonalYServicio(Integer codiPersBase, Integer codiServ, String fechProg, Integer usecodAUXRH, Integer codiGrup) {

        List<Map<String, Object>> results = repository
                .listarAjustesHorarioPorPersonalYServicio(codiPersBase, codiServ, fechProg, usecodAUXRH, codiGrup);

        return results;
    }



    /* ====================== SECCIÓN PROGRAMACIÓN MENSUAL ====================== */

    public List<Map<String, Object>> listarProgramacionMensual(String inicio, String fin, int codiGrup, Integer usecodAUXRH) {

        List<Map<String, Object>> data = repository.listarProgramacionMensual(inicio, fin, codiGrup, usecodAUXRH);

        if (data == null || data.isEmpty()) {
            return List.of();
        }

        if (data.size() == 1 && data.get(0).containsKey("Mensaje")) {
            return List.of();
        }

        return data;
    }

    public List<Map<String, Object>> seleccionarProgramacionPorPersona(Integer codiPersona, String fechaInicio,
                                                                       String fechaFin, Integer codiServ, Integer usecodAUXRH) {
        return repository.seleccionarProgramacionPorPersona(codiPersona, fechaInicio, fechaFin, codiServ, usecodAUXRH);
    }

    public int modificarProgramacion(Integer nuevoCodiHora, Integer codiPers, String fechProg, Integer codiGrup, Integer codiServ, Integer usecodAUXRH) {
        return repository.modificarProgramacion(nuevoCodiHora, codiPers, fechProg, codiGrup, codiServ, usecodAUXRH);

    }


    public int agregarProgramacion(Integer codiPers, String periodo, Integer codiGrup, Integer codiServ, Integer usecodAUXRH) {
        return repository.agregarProgramacion(codiPers, periodo, codiGrup, codiServ, usecodAUXRH);
    }

    public int eliminarProgramacion(Integer codiPers, String periodo ,int codiGrup, int codiServ, Integer usecodAUXRH) {
        return repository.eliminarProgramacion(codiPers, periodo, codiGrup, codiServ, usecodAUXRH);
    }

    public int eliminarProgramaciondia(Integer codiPers, String fechProg) {
        return repository.eliminarProgramaciondia(codiPers,  fechProg);
    }

    public int eliminarProgramaciondia(Integer codiPers, String fechProg,
                                       Integer codiGrup, Integer codiServ, Integer usecodAUXRH) {
        return repository.eliminarProgramaciondia(codiPers, fechProg, codiGrup, codiServ, usecodAUXRH);
    }

    public int cerrarProgramacion(Integer codiProg, Integer usuaCerr, Integer usecodAUXRH) {
        return repository.cerrarProgramacion(codiProg,  usuaCerr, usecodAUXRH);
    }

    public int aperturarProgramacion(Integer codiProg, Integer usuaCerr, Integer usecodAUXRH) {
        return repository.aperturarProgramacion(codiProg,  usuaCerr, usecodAUXRH);
    }

    public int guardar2fa(Integer usuario, String secret) {
        return repository.guardar2fa(usuario,  secret);
    }

    public String obtenerSecret(Integer usuario) {
        return repository.obtenerSecret(usuario);
    }

    public int validaSolapaProgramacion(Integer codiTrab, String fecha, Integer codiTurno, Integer codiServ, Integer usecodAUXRH) {
        return repository.validaSolapaProgramacion(codiTrab, fecha, codiTurno, codiServ, usecodAUXRH);
    }

    public List<Map<String, Object>> listarPersonal() {
        return repository.listarPersonal();
    }

    public Map<String, Object> seleccionarPersonal(Integer id) {
        List<Map<String, Object>> results = repository.seleccionarPersonal(id);

        if (results.isEmpty()) {
            throw new NoSuchElementException("El personal con ID " + id + " no fue encontrado.");
        }
        return results.get(0);
    }

    public List<Map<String, Object>> listarPersonarPorMesYDepartamento(
            Integer codiDepa,
            String codiMes) {

        List<Map<String, Object>> result =
                repository.listarPersonarPorMesYDepartamento(codiDepa, codiMes);

        if (result == null || result.isEmpty()) {
            // Mantengo tu estilo: no lanzar excepción, solo lista vacía
            return result;
        }

        return result;
    }
    public List<Map<String, Object>> listarCabecera(String codiMes, Boolean soloActivos, Integer usecodAUXRH) {

        List<Map<String, Object>> data = repository.listarCabecera(codiMes, soloActivos, usecodAUXRH);

        if (data == null || data.isEmpty()) {
            return List.of();
        }

        if (data.size() == 1 && data.get(0).containsKey("Mensaje")) {
            return List.of();
        }

        return data;
    }

    public List<Map<String, Object>> listarServiciosPorGrupo(Integer codiGrup, Integer usecodAUXRH) {

        List<Map<String, Object>> data = repository.listarServiciosPorGrupo(codiGrup, usecodAUXRH);

        if (data == null || data.isEmpty()) {
            return List.of();
        }

        if (data.size() == 1 && data.get(0).containsKey("Mensaje")) {
            return List.of();
        }

        return data;
    }

    public int agregarCabecera(String codiMes, String listaServ, Integer usuaCrea, Integer usecodAUXRH) {
        return repository.agregarCabecera(codiMes, listaServ, usuaCrea, usecodAUXRH);
    }

    public int eliminarCabecera(Integer codiProg, Integer usuaModi, Integer usecodAUXRH) {
        return repository.eliminarCabecera(codiProg, usuaModi, usecodAUXRH);
    }

    /*
     * ====================== SECCIÓN REPORTES DE ASISTENCIA ======================
     */


    // HISTORIAL: no guarda si el trabajador sigue con inconsistencias ese día.
    public Map<String, Object> guardarHistorialValidacion(
            int codiGrup, int codiPers, String fechProg,
            List<Map<String, Object>> filas, Integer usuavalida) {
        if (filas == null || filas.isEmpty())
            throw new IllegalArgumentException("No hay inconsistencias originales para conservar.");
        java.time.LocalDate fecha = java.time.LocalDate.parse(fechProg);
        for (Map<String, Object> f : filas) {
            if (f.get("codiGrup") == null || f.get("codiPers") == null || f.get("fechProg") == null
                    || Integer.parseInt(f.get("codiGrup").toString()) != codiGrup
                    || Integer.parseInt(f.get("codiPers").toString()) != codiPers
                    || !java.time.LocalDate.parse(f.get("fechProg").toString().substring(0,10)).equals(fecha)) {
                throw new IllegalArgumentException("Las filas deben corresponder al mismo trabajador, grupo y fecha.");
            }
        }
        // Reutiliza el SP existente, sin alterar su lógica.
        List<Map<String, Object>> pendientes = repository.validacionMarcacionesVsTurnos(
                codiGrup, fechProg, fechProg);
        for (Map<String, Object> p : pendientes) {
            if (p.get("codiPers") != null && p.get("fechProg") != null
                    && Integer.parseInt(p.get("codiPers").toString()) == codiPers
                    && java.time.LocalDate.parse(p.get("fechProg").toString().substring(0,10)).equals(fecha)) {
                throw new IllegalStateException("Aun existen marcaciones pendientes del trabajador en esta fecha.");
            }
        }
        return repository.guardarHistorialValidacion(codiGrup, codiPers, fechProg, filas, usuavalida);
    }

    public List<Map<String, Object>> validacionMarcacionesVsTurnos(int codiGrup,String fecha_ini, String fecha_fin) {

        return repository.validacionMarcacionesVsTurnos(codiGrup, fecha_ini, fecha_fin);
    }

    public List<Map<String, Object>> marcacionesDiarias(
            int codiGrup,
            String fecha_ini,
            String fecha_fin,
            int reprocesar) {

        List<Map<String, Object>> registros =
                repository.marcacionesDiarias(
                        codiGrup,
                        fecha_ini,
                        fecha_fin,
                        reprocesar
                );

        for (Map<String, Object> fila : registros) {

            Object pers = fila.get("codiPers");
            Object fecha = fila.get("fechProg");
            Object hora = fila.get("codiHora");
            Object turno = fila.get("codiTurn");

            fila.put("codiHoraDeta", null);
            fila.put("totalMarcaciones", null);

            if (pers == null || fecha == null ||
                    hora == null || turno == null) {
                continue;
            }

            Map<String, Object> datos =
                    repository.obtenerDatosComplementariosAsistencia(
                            Integer.parseInt(pers.toString()),
                            fecha.toString(),
                            Integer.parseInt(hora.toString()),
                            Integer.parseInt(turno.toString())
                    );

            if (!datos.isEmpty()) {
                fila.put(
                        "codiHoraDeta",
                        datos.get("codiHoraDeta")
                );

                fila.put(
                        "totalMarcaciones",
                        datos.get("totalMarcaciones")
                );
            }
        }

        return registros;
    }

    public List<Map<String, Object>> marcacionesDiariasXMes(int codiGrup, String fecha_ini, String fecha_fin, int reprocesar) {
        return repository.marcacionesDiariasXMes(codiGrup,fecha_ini,fecha_fin, reprocesar);
    }
    public void reprocesarMarcacionPorTurno(Integer codiPers,String fechProg,Integer codiTurn) {

        repository.reprocesarMarcacionPorTurno(codiPers, fechProg, codiTurn);
    }


    public List<Map<String, Object>> reporteAsistenciaMensual(String fechaInicio, String fechaFin, int codiServ) {
        return repository.reporteAsistenciaMensual(fechaInicio, fechaFin, codiServ);
    }

    public List<Map<String, Object>> reporteAsistenciaDiaria(String fecha, Integer idEmpleado) {
        // Si no envían ID, asumimos 0 (para que el SP traiga a todos)
        Integer idFinal = (idEmpleado != null) ? idEmpleado : 0;

        return repository.reporteAsistenciaDiaria(fecha, idFinal);
    }

    public List<Map<String, Object>> reporteMarcacionesDiaria(String fecha, Integer idEmpleado) {
        return repository.reporteMarcacionesDiaria(fecha, idEmpleado);
    }

    public List<Map<String, Object>> reporteResumenDiarioServicio(String fecha,
                                                                  Integer codiServ) {
        return repository.reporteResumenDiarioServicio(fecha,  codiServ);
    }

    public int modificarMarcaciones(
            Integer codiPers,
            String fechProg,
            int codiServ,
            int codiTurn,
            String hora,
            String tipo,
            int codiTipoObsv,
            int codiUsua
    ) {

        return repository.modificarMarcaciones(
                codiPers,
                fechProg,
                codiServ,
                codiTurn,
                hora,
                tipo,
                codiTipoObsv,
                codiUsua
        );
    }

    public List<Map<String, Object>> listarProgramacionHorarioFarmacia(Integer siscod) {
        return repository.listarProgramacionHorarioFarmacia(siscod);
    }

    public List<Map<String, Object>> listarCabeceraFarmacia(Integer siscod) {
        return repository.listarCabeceraFarmacia(siscod);
    }

    /*====================== SECCIÓN PROGRAMACION DE ACTIVIDADES  ======================*/
    public List<Map<String, Object>> listarPersonalActividades(Integer codiGrup, String fecha) {
        return repository.listarPersonalActividades(codiGrup,fecha);
    }

    public int agregarProgramacionActividad(Integer codiGrup,
                                            String fechProg,
                                            Integer codiPers,
                                            Integer usuaCrea) {
        return repository.agregarProgramacionActividad(codiGrup,fechProg,codiPers,usuaCrea);
    }

    public void modificarProgramacionActividad(Integer codiGrup,Integer codiPers,String fechProg,Integer hora,Integer codiServicio,Integer usuaModi) {
        int filasAfectadas = repository.modificarProgramacionActividad(codiGrup,codiPers,fechProg,hora,codiServicio,usuaModi);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException(
                    "No se pudo modificar la programación. No existe registro para el personal "
                            + codiPers + " en la fecha " + fechProg + " hora " + hora + ".");
        }
    }

    public void eliminarProgramacionActividad(Integer codiGrup,String fechProg,Integer codiPers) {

        int filasAfectadas = repository.eliminarProgramacionActividad(codiGrup,fechProg,codiPers);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException(
                    "No se pudo eliminar la programación. No existe registro para el grupo "
                            + codiGrup + ", personal "
                            + codiPers + " en la fecha "
                            + fechProg + "."
            );
        }
    }

    public List<Map<String, Object>> listarProgramacionActividadHoras(Integer codiGrup, String fecha) {
        return repository.listarProgramacionActividadHoras(codiGrup,fecha);
    }

    /*====================== SECCIÓN AJUSTE DE MARCACION  ======================*/

    public int agregarMarcacionAjuste(Integer idMarcacion,Integer empId,String fecha,String horaAjustada,Integer punchState,String motivo,Integer usuaCrea) {
        return repository.agregarMarcacionAjuste(idMarcacion,empId,fecha,horaAjustada,punchState,motivo,usuaCrea);
    }

    public int agregarMarcacion(Integer empId, String fecha, String hora, int tipomarc,String usuacrea) {
        return repository.agregarMarcacion(empId, fecha, hora, tipomarc, usuacrea);
    }
    public int modificarMarcacion(Integer id,  int tipomarc,String usuacrea) {
        return repository.modificarMarcacion(id, tipomarc, usuacrea);
    }

    public int eliminarMarcacion(Integer idMarcacion) {
        return repository.eliminarMarcacion(idMarcacion);
    }

    public int agregarMarcacionFalta(Integer codiGrup,String fechProg,Integer codiServ,Integer codiPers,String codiHora,Integer usuacrea,String tipoFalta,String glosa) {
        return repository.agregarMarcacionFalta(codiGrup,fechProg,codiServ,codiPers,codiHora,usuacrea,tipoFalta,glosa);
    }
    public Map<String, Object> registrarOActualizarFalta(
            Integer codiGrup,
            String fechProg,
            Integer codiServ,
            Integer codiPers,
            String codiHora,
            Integer usuacrea,
            String tipoFalta,
            String glosa,
            Integer aux,
            boolean confirmarReemplazo,
            String horaAnteriorEsperada,
            String fechaFaltaEsperada) {

        return repository.registrarOActualizarFalta(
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
    }
    public int eliminarMarcacionFalta(Integer codiGrup,
                                      String fechProg,
                                      Integer codiServ,
                                      Integer codiPers) {

        return repository.eliminarMarcacionFalta(
                codiGrup,
                fechProg,
                codiServ,
                codiPers
        );
    }
    public List<Map<String, Object>> obtenerMarcacionesReporte(String fechaInicio, String fechaFin) {
        return repository.obtenerMarcacionesReporte(fechaInicio, fechaFin);
    }

    public List<Map<String, Object>> listarPersonalExtraordinario(
            Integer codiDepa) {

        return repository.listarPersonalExtraordinario(codiDepa);
    }

    /*====================== HORARIOS EXTRAORDINARIOS ======================*/

    public List<Map<String, Object>> listarHorariosExtraordinarios(
            Integer codiPers, java.time.LocalDate fecha, boolean incluirAnulados) {
        return repository.listarHorariosExtraordinarios(codiPers, fecha, incluirAnulados);
    }

    public Map<String, Object> guardarHorarioExtraordinario(
            Integer codiDepa, Integer codiServ, Integer codiPers,
            java.time.LocalDate fecha, java.time.LocalTime entrada,
            java.time.LocalTime salida, Integer usuario) {
        return repository.guardarHorarioExtraordinario(codiDepa, codiServ, codiPers,
                fecha, entrada, salida, usuario);
    }

    public Map<String, Object> editarHorarioExtraordinario(
            Integer id, Integer codiDepa, Integer codiServ, Integer codiPers,
            java.time.LocalDate fecha, java.time.LocalTime entrada,
            java.time.LocalTime salida, Integer usuario) {
        return repository.editarHorarioExtraordinario(id, codiDepa, codiServ, codiPers,
                fecha, entrada, salida, usuario);
    }

    public Map<String, Object> anularHorarioExtraordinario(Integer id, Integer usuario) {
        return repository.anularHorarioExtraordinario(id, usuario);
    }


    public List<Map<String, Object>> listarProgramacionDiaExtraordinario(
            String fecha, Integer codiServ) {

        return repository.listarProgramacionDiaExtraordinario(
                fecha, codiServ
        );
    }



    public Map<String, Object> guardarAsistenciaProcesada(
            Map<String, Object> datos) {

        if (datos == null) {
            throw new IllegalArgumentException(
                    "No se recibieron los datos de asistencia."
            );
        }

        String[] obligatorios = {
                "codiGrup",
                "fechProg",
                "codiPers",
                "codiServ",
                "codiHora",
                "codiHoraDeta",
                "codiTurn",
                "usuaCrea"
        };

        for (String campo : obligatorios) {

            Object valor = datos.get(campo);

            if (valor == null ||
                    valor.toString().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "El campo " + campo + " es obligatorio."
                );
            }
        }

        // Validar identificadores
        String[] identificadores = {
                "codiGrup",
                "codiPers",
                "codiServ",
                "codiHora",
                "codiHoraDeta",
                "codiTurn",
                "usuaCrea"
        };

        for (String campo : identificadores) {

            try {
                int valor = Integer.parseInt(
                        datos.get(campo).toString()
                );

                if (valor <= 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {

                throw new IllegalArgumentException(
                        "El campo " + campo +
                                " debe ser un número entero positivo."
                );
            }
        }

        // Valores predeterminados
        datos.putIfAbsent("totalMarcaciones", 0);
        datos.putIfAbsent("esFeriado", false);
        datos.putIfAbsent("minutosTardanza", 0);
        datos.putIfAbsent("minutosSalidaAntes", 0);
        datos.putIfAbsent("minutosADescontar", 0);

        // Validar cantidades y minutos
        String[] cantidades = {
                "totalMarcaciones",
                "minutosTardanza",
                "minutosSalidaAntes",
                "minutosADescontar"
        };

        for (String campo : cantidades) {

            try {
                int valor = Integer.parseInt(
                        datos.get(campo).toString()
                );

                if (valor < 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {

                throw new IllegalArgumentException(
                        "El campo " + campo +
                                " debe ser un entero mayor o igual a cero."
                );
            }
        }

        // Registrar mediante el SP existente
        return repository.guardarAsistenciaProcesada(datos);
    }




    public Integer obtenerCodigoUsuarioAutenticado(String username) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "No se recibió el usuario autenticado."
            );
        }

        return repository.obtenerCodigoUsuarioAutenticado(username);
    }


    /* ========== ASISTENCIA PROCESADA ========== */

    public List<Map<String, Object>> obtenerAsistenciaProcesada(
            int codiGrup, String fechProc) {

        return repository.obtenerAsistenciaProcesada(codiGrup, fechProc);
    }

    public Map<String, Object> inicializarAsistenciaProcesada(
            int codiMes, String EmpresaId, int codiDepa,
            int codiGrup, String fechProc, int usuaProc) {

        return repository.inicializarAsistenciaProcesada(
                codiMes, EmpresaId, codiDepa,
                codiGrup, fechProc, usuaProc
        );
    }

    public Map<String, Object> guardarAprobacionAsistencia(
            int codiAsisProcDeta, boolean aproboAntes,
            boolean aproboDespues, int usuaAprob) {

        return repository.guardarAprobacionAsistencia(
                codiAsisProcDeta, aproboAntes,
                aproboDespues, usuaAprob
        );
    }

    public Map<String, Object> finalizarAsistenciaProcesada(
            int codiAsisProc, int usuaProc) {

        return repository.finalizarAsistenciaProcesada(
                codiAsisProc, usuaProc
        );
    }


    public List<Map<String, Object>> listarHorariosDepartamento(Integer codiDepa) {
        return repository.listarHorariosDepartamento(codiDepa);
    }

    public List<Map<String, Object>> listarHorariosPermitidosDepartamento(
            Integer codiDepa) {

        return repository.listarHorariosPermitidosDepartamento(codiDepa);
    }


    public List<Map<String, Object>> exportarDetalleAsistencia(int codiAsisProc) {
        return repository.exportarDetalleAsistencia(codiAsisProc);
    }


    // Una sola operación central para consolidar el día completo.
    public Map<String, Object> consolidarProgramacion(int codiGrup, String fechProg, Integer usuavalida) {
        if (codiGrup <= 0) throw new IllegalArgumentException("Grupo inválido.");
        java.time.LocalDate.parse(fechProg);
        return repository.consolidarProgramacion(codiGrup, fechProg, usuavalida);
    }

    // NUEVO: Consolidado individual de asistencia
    public List<Map<String, Object>> listarConsolidadoAsistencia(
            int codiAsisProc) {

        return repository.listarConsolidadoAsistencia(codiAsisProc);
    }
    public List<Map<String, Object>> exportarProgramacionIntegral(
            int codiAsisProc) {

        return repository.exportarProgramacionIntegral(codiAsisProc);
    }
    // filasConsultadas y decisiones son cadenas XML, no JSON.
    public Map<String, Object> guardarGeneralAtomico(int codiMes, String EmpresaId,
                                                     int codiDepa, int codiGrup, String fechProc, int usuaProc,
                                                     String filasConsultadas, String decisiones) {
        return repository.guardarGeneralAtomico(codiMes, EmpresaId, codiDepa,
                codiGrup, fechProc, usuaProc, filasConsultadas, decisiones);
    }


    // Nuevo modelo: tratamiento individual por turno, en el mismo guardado general.
    public Map<String, Object> guardarGeneralAtomico(int codiMes, String EmpresaId,
                                                     int codiDepa, int codiGrup, String fechProc, int usuaProc,
                                                     String filasConsultadas, String decisiones,
                                                     boolean tratamientoPorTurno, String tratamientosXml) {
        return repository.guardarGeneralAtomico(codiMes, EmpresaId, codiDepa,
                codiGrup, fechProc, usuaProc, filasConsultadas, decisiones,
                tratamientoPorTurno, tratamientosXml);
    }

    public List<Map<String, Object>> obtenerTratamientosAsistencia(int codiAsisProc) {
        return repository.obtenerTratamientosAsistencia(codiAsisProc);
    }

    public Map<String, Object> guardarTratamientosAsistencia(int codiAsisProc,
                                                             int usuaRegi, String capturaXml, String tratamientosXml) {
        return repository.guardarTratamientosAsistencia(
                codiAsisProc, usuaRegi, capturaXml, tratamientosXml);
    }


    public List<Map<String, Object>> obtenerSaldosBolsaAsistencia(int codiAsisProc) {
        return repository.obtenerSaldosBolsaAsistencia(codiAsisProc);
    }
    public List<Map<String, Object>> listarDepartamentosActivos(
            String empresaId) {

        return repository.listarDepartamentosActivos(empresaId);
    }
    public List<Map<String, Object>> listarMovimientosBolsaHoras(
            int codiPers) {

        return repository.listarMovimientosBolsaHoras(codiPers);
    }

    public Map<String, Object> registrarMovimientoBolsaHoras(
            int codiPers,
            int tipo,
            int cantidad,
            String observacion,
            int usuaRegi) {

        return repository.registrarMovimientoBolsaHoras(
                codiPers,
                tipo,
                cantidad,
                observacion,
                usuaRegi
        );
    }
    public List<Map<String, Object>> listarMarcacionesSinProgramacion(
            Integer codiAsisProc) {

        return repository.listarMarcacionesSinProgramacion(codiAsisProc);
    }
    public List<Map<String, Object>> obtenerAsistenciaProcesadaReporteRango(
            String EmpresaId,
            Integer codiDepa,
            Integer codiGrup,
            Integer codiMes,
            String fechaDesde,
            String fechaHasta) {

        return obtenerAsistenciaProcesadaReporteRango(EmpresaId, codiDepa, codiGrup, codiMes, fechaDesde, fechaHasta, null);
    }

    public List<Map<String, Object>> obtenerAsistenciaProcesadaReporteRango(
            String EmpresaId,
            Integer codiDepa,
            Integer codiGrup,
            Integer codiMes,
            String fechaDesde,
            String fechaHasta, Integer aux) {

        java.time.LocalDate desde;
        java.time.LocalDate hasta;

        try {
            desde = java.time.LocalDate.parse(fechaDesde);
            hasta = java.time.LocalDate.parse(fechaHasta);
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "El formato de las fechas debe ser yyyy-MM-dd."
            );
        }

        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser mayor a la fecha final."
            );
        }

        int mesDesde = desde.getYear() * 100 + desde.getMonthValue();
        int mesHasta = hasta.getYear() * 100 + hasta.getMonthValue();

        if (mesDesde != codiMes || mesHasta != codiMes) {
            throw new IllegalArgumentException(
                    "Las fechas deben pertenecer al mes seleccionado."
            );
        }

        return repository.obtenerAsistenciaProcesadaReporteRango(
                EmpresaId,
                codiDepa,
                codiGrup,
                codiMes,
                fechaDesde,
                fechaHasta, aux
        );
    }

    public List<Map<String, Object>> listarMisServiciosProgramacion(Integer permiso) {
        return repository.listarMisServiciosProgramacion(permiso);
    }


    // NUEVO: consulta de servicios autorizados para procesamiento.
    public List<Map<String, Object>> listarServiciosProcesamiento(
            Integer codiGrup, String fechProc, Integer usecodAUXRH) {
        return repository.listarServiciosProcesamiento(codiGrup, fechProc, usecodAUXRH);
    }

    public List<Map<String, Object>> consultarTurnosAutorizados(int grupo, String fecha, Integer usuario) {
        return repository.consultarTurnosAutorizados(grupo, fecha, usuario);
    }


    public int agregarMarcacion(Integer empId, String fecha, String hora, int tipomarc, String usuacrea, Integer aux, Integer grupo, Integer servicio) {
        return repository.agregarMarcacion(empId, fecha, hora, tipomarc, usuacrea, aux, grupo, servicio);
    }

    public int modificarMarcacion(Integer id, int tipomarc, String usuacrea, Integer aux, Integer grupo, Integer servicio) {
        return repository.modificarMarcacion(id, tipomarc, usuacrea, aux, grupo, servicio);
    }

    public int eliminarMarcacion(Integer idMarcacion, Integer aux, Integer grupo, Integer servicio) {
        return repository.eliminarMarcacion(idMarcacion, aux, grupo, servicio);
    }

    public List<Map<String, Object>> listarClasificacionesAjusteMarcacion() {
        return repository.listarClasificacionesAjusteMarcacion();
    }

    public int agregarMarcacion(Integer empId, String fecha, String hora, int tipomarc, String usuario, Integer aux, Integer grupo, Integer servicio, Integer clasificacion, String glosa) {
        return repository.agregarMarcacion(empId, fecha, hora, tipomarc, usuario, aux, grupo, servicio, clasificacion, glosa);
    }

    public int modificarMarcacion(Integer id, int tipomarc, String usuario, Integer aux, Integer grupo, Integer servicio, Integer clasificacion, String glosa) {
        return repository.modificarMarcacion(id, tipomarc, usuario, aux, grupo, servicio, clasificacion, glosa);
    }

    public int eliminarMarcacion(Integer idMarcacion, Integer aux, Integer grupo, Integer servicio, int usuario) {
        return repository.eliminarMarcacion(idMarcacion, aux, grupo, servicio, usuario);
    }

    public int agregarMarcacionFalta(Integer codiGrup, String fechProg, Integer codiServ, Integer codiPers, String codiHora, Integer usuacrea, String tipoFalta, String glosa, Integer aux) {
        return repository.agregarMarcacionFalta(codiGrup, fechProg, codiServ, codiPers, codiHora, usuacrea, tipoFalta, glosa, aux);
    }

    public int eliminarMarcacionFalta(Integer codiGrup, String fechProg, Integer codiServ, Integer codiPers, Integer aux) {
        return repository.eliminarMarcacionFalta(codiGrup, fechProg, codiServ, codiPers, aux);
    }

    public List<Map<String, Object>> reporteMarcacionesDiaria(String fecha, Integer idEmpleado, Integer aux, Integer grupo, Integer servicio) {
        return repository.reporteMarcacionesDiaria(fecha, idEmpleado, aux, grupo, servicio);
    }

    public List<Map<String, Object>> obtenerAsistenciaProcesada(int grupo, String fecha, Integer aux) {
        return repository.obtenerAsistenciaProcesada(grupo, fecha, aux);
    }
    public Map<String, Object> guardarGeneralAtomico(int mes, String empresa, int depa, int grupo,
                                                     String fecha, int usuario, String captura, String decisiones, boolean porTurno, String tratamientos, Integer aux) {
        return repository.guardarGeneralAtomico(mes, empresa, depa, grupo, fecha, usuario, captura, decisiones, porTurno, tratamientos, aux);
    }
    public List<Map<String, Object>> listarConsolidadoAsistencia(int proceso, Integer aux) {
        return repository.listarConsolidadoAsistencia(proceso, aux);
    }
    public List<Map<String, Object>> obtenerTratamientosAsistencia(int proceso, Integer aux) {
        return repository.obtenerTratamientosAsistencia(proceso, aux);
    }
    public Map<String, Object> guardarTratamientosAsistencia(int proceso, int usuario, String captura, String tratamientos, Integer aux) {
        return repository.guardarTratamientosAsistencia(proceso, usuario, captura, tratamientos, aux);
    }


    public Map<String,Object> validarPendientesPorServicio(int grupo, String fecha, int usuario, Integer aux) {
        return repository.validarPendientesPorServicio(grupo, fecha, usuario, aux);
    }
    public Map<String,Object> consolidarProgramacionPorServicio(int grupo, String fecha, int usuario, Integer aux) {
        return repository.consolidarProgramacionPorServicio(grupo, fecha, usuario, aux);
    }


    public List<Map<String,Object>> obtenerSaldosBolsaAsistencia(int proceso, Integer aux) {
        return repository.obtenerSaldosBolsaAsistencia(proceso, aux);
    }


    public List<Map<String, Object>> guardarConsolidadoExcel(int proceso, String username) {
        return repository.guardarConsolidadoExcel(proceso, username);
    }

    public List<Map<String, Object>> listarMarcacionesSinProgramacion(Integer codiAsisProc, Integer aux) {
        return repository.listarMarcacionesSinProgramacion(codiAsisProc, aux);
    }

    public List<Map<String, Object>> consultarPermisosSinTurno(int grupo, String fecha, int actor, Integer aux) {
        return repository.consultarPermisosSinTurno(grupo, fecha, actor, aux);
    }

    public Map<String, Object> anularPermisoSinTurno(int grupo, String fecha, int actor, Integer aux,
                                                     int idPermiso, String huella) {
        return repository.anularPermisoSinTurno(grupo, fecha, actor, aux, idPermiso, huella);
    }


    public Integer detalleHorarioPermiso(int codiHora, String inicio, String fin) {
        return repository.detalleHorarioPermiso(codiHora, inicio, fin);
    }

    public List<Map<String,Object>> permisosJornadaPiloto(int grupo, String fecha, Integer aux) {
        return repository.permisosJornadaPiloto(grupo, fecha, aux);
    }
    public Map<String, Object> operarPermisoPiloto(
            String modo,
            int grupo,
            String fecha,
            int servicio,
            int persona,
            int actor,
            Integer aux,
            Integer id,
            String inicio,
            String fin,
            String tipo,
            String observacion,
            Integer codiTipoPermiso,
            String grupoAutorizado) {

        return repository.operarPermisoPiloto(
                modo,
                grupo,
                fecha,
                servicio,
                persona,
                actor,
                aux,
                id,
                inicio,
                fin,
                tipo,
                observacion,
                codiTipoPermiso,
                grupoAutorizado
        );
    }
    public Map<String, Object> operarPermisoPiloto(
            String modo,
            int grupo,
            String fecha,
            int servicio,
            int persona,
            int actor,
            Integer aux,
            Integer id,
            String inicio,
            String fin,
            String tipo,
            String observacion,
            Integer codiTipoPermiso,
            String grupoAutorizado,
            Integer codiHoraDeta) {

        return repository.operarPermisoPiloto(
                modo,
                grupo,
                fecha,
                servicio,
                persona,
                actor,
                aux,
                id,
                inicio,
                fin,
                tipo,
                observacion,
                codiTipoPermiso,
                grupoAutorizado,
                codiHoraDeta
        );
    }
    public List<Map<String,Object>> tiposPermisoPiloto() {
        return repository.tiposPermisoPiloto();
    }
    public boolean esSupervisorActivo(String username, int usecod) {
        return repository.esSupervisorActivo(username, usecod);
    }

    public List<Map<String, Object>> listarReporteAjustesMarcaciones(
            int codiAsisProc,
            Integer usecodAUXRH) {

        if (codiAsisProc <= 0) {
            throw new IllegalArgumentException(
                    "El código de asistencia procesada es obligatorio."
            );
        }

        return repository.listarReporteAjustesMarcaciones(
                codiAsisProc,
                usecodAUXRH
        );
    }

    public Map<String, Object> listarReporteMarcacionesComparativo(
            int codiAsisProc, Integer usecodAUXRH) {

        if (codiAsisProc <= 0) {
            throw new IllegalArgumentException(
                    "El código de asistencia procesada es obligatorio.");
        }

        if (usecodAUXRH != null) {
            throw new IllegalArgumentException(
                    "El reporte comparativo es exclusivo de supervisores.");
        }

        return repository.listarReporteMarcacionesComparativo(
                codiAsisProc, usecodAUXRH);
    }

    public List<Map<String, Object>> listarMinutosIncidencia(
            int codiPers,
            java.time.LocalDate fechaInicio,
            java.time.LocalDate fechaFin,
            String tipoTratamiento,
            Integer usecodAUXRH) {

        return repository.listarMinutosIncidencia(
                codiPers,
                fechaInicio,
                fechaFin,
                tipoTratamiento,
                usecodAUXRH
        );
    }

    public Map<String, Object> listarHistorialBolsaHoras(
            int codiPers,
            java.time.LocalDate fechaInicio,
            java.time.LocalDate fechaFin) {

        return repository.listarHistorialBolsaHoras(
                codiPers, fechaInicio, fechaFin);
    }

}



