package com.bartolito.rrhh.service;

import com.bartolito.rrhh.repository.MaestrasRepository;
import com.bartolito.rrhh.repository.RRHHRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class MaestrasService {

    private final MaestrasRepository repository;

    public MaestrasService(MaestrasRepository repository) {
        this.repository = repository;
    }
    /* ====================== SECCIÓN EMPRESA ====================== */

    public List<Map<String, Object>> listarEmpresasDeDestaque() {
        return repository.listarEmpresasDeDestaque();
    }

    public List<Map<String, Object>> listarEmpresasMaestras() {
        return repository.listarEmpresasMaestras();
    }

    public Map<String, Object> seleccionarEmpresaPorCodigo(int codiEmpr) {

        List<Map<String, Object>> results = repository.seleccionarEmpresa(codiEmpr);

        if (results.isEmpty()) {
            throw new NoSuchElementException("La Empresa con código " + codiEmpr + " no fue encontrada.");
        }
        return results.get(0);
    }

    public int agregarEmpresa(String empresaId,

                              String rangEntrPrev, String rangEntrPost, String rangSaliPrev, String rangSaliPost,

                              String toleEntrPrev, String toleEntrPost, String toleSaliPrev, String toleSaliPost) {

        return repository.agregarEmpresa(empresaId,

                rangEntrPrev, rangEntrPost, rangSaliPrev, rangSaliPost,

                toleEntrPrev, toleEntrPost, toleSaliPrev, toleSaliPost);
    }

    public Map<String, Object> modificarEmpresa(
            Integer codiEmpr,
            String nombEmpr,
            String rangEntrPrev,
            String rangEntrPost,
            String rangSaliPrev,
            String rangSaliPost,
            String toleEntrPrev,
            String toleEntrPost,
            String toleSaliPrev,
            String toleSaliPost,
            String empresaId) {

        Map<String, Object> resultado = repository.modificarEmpresa(
                codiEmpr,
                nombEmpr,
                rangEntrPrev,
                rangEntrPost,
                rangSaliPrev,
                rangSaliPost,
                toleEntrPrev,
                toleEntrPost,
                toleSaliPrev,
                toleSaliPost,
                empresaId
        );

        int filas = ((Number) resultado.get("RegistrosModificados"))
                .intValue();

        if (filas == 0) {
            throw new NoSuchElementException(
                    "No se pudo guardar la configuración de la empresa"
            );
        }

        return resultado;
    }
    public List<Map<String, Object>> listarEmpresaService() {
        return repository.listarEmpresaService();
    }

    private void validarModalidad(Integer empresa, Integer service, Integer destacada) {
        if (empresa == null && service == null)
            throw new IllegalArgumentException("Seleccione Empresa o Service");
        if (destacada == null)
            throw new IllegalArgumentException("La empresa destacada es obligatoria");
        if (empresa != null && !empresa.equals(destacada))
            throw new IllegalArgumentException("La empresa destacada debe coincidir con la empresa seleccionada");
        if (service != null && repository.listarEmpresaService().stream().noneMatch(
                x -> ((Number)x.get("codiEmprServ")).intValue() == service.intValue()))
            throw new IllegalArgumentException("La empresa Service no existe");
        if (repository.seleccionarEmpresa(destacada).isEmpty())
            throw new IllegalArgumentException("La empresa destacada no existe");
    }

    public Map<String, Object> agregarEmpresaService(String nombre) {
        validarNombreEmpresaService(nombre);
        return repository.agregarEmpresaService(nombre.trim());
    }

    public Map<String, Object> modificarEmpresaService(Integer id, String nombre) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Código Service inválido");
        validarNombreEmpresaService(nombre);
        return repository.modificarEmpresaService(id, nombre.trim());
    }

    private void validarNombreEmpresaService(String nombre) {
        if (nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("Ingrese el nombre de la empresa Service");
        if (nombre.trim().length() > 150)
            throw new IllegalArgumentException("El nombre no puede superar 150 caracteres");
    }

    /* ====================== SECCIÓN DEPARTAMENTO ====================== */

    public List<Map<String, Object>> obtenerDepartamentoPorEmpresa(int codiEmpr) {
        return repository.obtenerDepartamentoXEmpresa(codiEmpr);
    }

    public Map<String, Object> seleccionarDepartamentoPorCodigo(int codiDepar) {
        List<Map<String, Object>> results = repository.seleccionarEmpresa(codiDepar);

        if (results.isEmpty()) {
            throw new NoSuchElementException("El Departamento con código " + codiDepar + " no fue encontrado.");
            // return Collections.singletonMap("mensaje", "No existe turno con código " +
            // codiTurn);
        }
        return results.get(0);
    }

    public int agregarDepartamento(String nombDepa, Integer codiEmpr) {
        return repository.agregarDepartamento(nombDepa, codiEmpr);
    }

    public void modificarDepartamento(Integer codiDepa, String nombDepa, Integer codiEmpr, Boolean teneActv) {

        int filasAfectadas = repository.modificarDepartamento(codiDepa, nombDepa, codiEmpr, teneActv);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException("No se pudo editar el Servicio. El código " + codiDepa + " no existe.");
        }
    }
    public List<Map<String, Object>> listarEmpresasOrigen() {

        return repository.listarEmpresasOrigen();
    }

    // NUEVO: mantenimiento de departamentos con EmpresaId oficial.
    public List<Map<String, Object>> listarDepartamentosEmpresa(String empresaId) {
        validarEmpresa(empresaId, "Empresa");
        return repository.listarDepartamentosEmpresa(empresaId);
    }

    public Map<String, Object> seleccionarDepartamentoEmpresa(Integer codiDepa) {
        if (codiDepa == null || codiDepa <= 0) throw new IllegalArgumentException("Departamento inválido");
        return repository.seleccionarDepartamentoEmpresa(codiDepa);
    }

    public Map<String, Object> agregarDepartamentoEmpresa(
            String nombre, String empresaId, Boolean activo) {
        validarNombreDepartamento(nombre);

        if (empresaId == null || !empresaId.matches("[0-9]{2}")
                || !repository.empresaDestaqueActiva(empresaId)) {
            throw new IllegalArgumentException(
                    "Solo se pueden crear departamentos en una Empresa Destaque activa"
            );
        }

        return repository.agregarDepartamentoEmpresa(
                nombre.trim(), empresaId, Boolean.TRUE.equals(activo)
        );
    }

    public Map<String, Object> modificarDepartamentoEmpresa(Integer codiDepa, String nombre,
                                                            String empresaId, Boolean activo) {
        if (codiDepa == null || codiDepa <= 0) throw new IllegalArgumentException("Departamento inválido");
        validarNombreDepartamento(nombre);
        validarEmpresa(empresaId, "Empresa");
        if (activo == null) throw new IllegalArgumentException("Indique el estado del departamento");
        return repository.modificarDepartamentoEmpresa(codiDepa, nombre.trim(), empresaId, activo);
    }

    private void validarNombreDepartamento(String nombre) {
        if (nombre == null || nombre.trim().isEmpty() || nombre.trim().length() > 50)
            throw new IllegalArgumentException("Nombre de departamento obligatorio (máximo 50 caracteres)");
    }

    /* ====================== SECCIÓN SERVICIOS ====================== */

    public List<Map<String, Object>> obtenerServiciosPorDepartamento(int codiDepa) {
        return repository.obtenerServiciosXDepartamento(codiDepa);
    }
    public List<Map<String, Object>> obtenerServiciosXDepartamentoIncluidoSinServicio(int codiDepa) {
        return repository.obtenerServiciosXDepartamentoIncluidoSinServicio(codiDepa);
    }

    public Map<String, Object> seleccionarServiciosPorCodigo(int codiServ) {
        List<Map<String, Object>> results = repository.seleccionaServicioPorCodigo(codiServ);

        if (results.isEmpty()) {
            throw new NoSuchElementException("El Servicio con código " + codiServ + " no fue encontrado.");
            // return Collections.singletonMap("mensaje", "No existe turno con código " +
            // codiTurn);
        }
        return results.get(0);
    }

    public int agregarServicio(String nombServ,int codiDepa,String cortServ,int codiUsua) {
        return repository.agregarServicio(nombServ, codiDepa, cortServ, codiUsua);
    }

    public void editarServicio(Integer codiServ,String nombServ,Integer codiDepa,String cortServ,Integer anulServ,Integer usuamodi) {

        int filasAfectadas = repository.editarServicio(codiServ,nombServ,codiDepa,cortServ,anulServ,usuamodi);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException(
                    "No se pudo editar el Servicio. El código " + codiServ + " no existe.");
        }
    }

    /* ====================== SECCIÓN CARGO ====================== */

    public List<Map<String, Object>> obtenerCargos(Integer codiEmpr) {
        return repository.obtenerCargos(codiEmpr);
    }

    public Map<String, Object> seleccionarCargosPorCodigo(Integer codiCarg) {
        List<Map<String, Object>> results = repository.seleccionaCargp(codiCarg);

        if (results.isEmpty()) {
            throw new NoSuchElementException("El Cargo con código " + codiCarg + " no fue encontrado.");
            // return Collections.singletonMap("mensaje", "No existe turno con código " +
            // codiTurn);
        }
        return results.get(0);
    }

    public int agregarCargo(String nombCarg, Integer codiEmpr) {
        return repository.agregarCargo(nombCarg, codiEmpr);
    }

    public void modificarCargo(Integer codiCarg, String nombCarg, Integer codiEmpr) {

        int filasAfectadas = repository.editarCargo(codiCarg, nombCarg, codiEmpr);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException("No se pudo editar el Servicio. El código " + codiCarg + " no existe.");
        }
    }

    // NUEVO: métodos de Cargos que usan EmpresaId oficial.
    public List<Map<String, Object>> listarCargosEmpresa(String empresaId) {
        validarEmpresa(empresaId, "Empresa");
        return repository.listarCargosEmpresa(empresaId);
    }

    public Map<String, Object> seleccionarCargoEmpresa(Integer codiCarg) {
        return repository.seleccionarCargoEmpresa(codiCarg);
    }

    public Map<String, Object> agregarCargoEmpresa(String nombCarg, String empresaId) {
        validarNombreCargo(nombCarg);
        validarEmpresa(empresaId, "Empresa");
        return repository.agregarCargoEmpresa(nombCarg.trim(), empresaId);
    }

    public Map<String, Object> modificarCargoEmpresa(Integer codiCarg, String nombCarg, String empresaId) {
        if (codiCarg == null || codiCarg <= 0) throw new IllegalArgumentException("Código de cargo inválido");
        validarNombreCargo(nombCarg);
        validarEmpresa(empresaId, "Empresa");
        return repository.modificarCargoEmpresa(codiCarg, nombCarg.trim(), empresaId);
    }

    private void validarNombreCargo(String nombre) {
        if (nombre == null || nombre.trim().isEmpty() || nombre.trim().length() > 50)
            throw new IllegalArgumentException("Ingrese un nombre de cargo válido (máximo 50 caracteres)");
    }

    /* ====================== SECCIÓN Parametros ====================== */

    public List<Map<String, Object>> listarParametros(Integer codiEmpr) {
        return repository.listarParametros(codiEmpr);
    }

    public List<Map<String, Object>> seleccionarParametro(Integer codiPara, Integer codiEmpr) {
        return repository.seleccionarParametro(codiPara, codiEmpr);
    }

    public int modificarParametro(Integer codiPara, String nombPara, String valuPara, Integer codiEmpr) {
        return repository.modificarParametro(codiPara, nombPara, valuPara, codiEmpr);
    }

    public int toggleParametro(Integer codiPara, int codiEmpr, String valuPara) {
        return repository.toggleParametro(codiPara, codiEmpr, valuPara);
    }
    /* ====================== SECCIÓN CAP ====================== */

    public List<Map<String, Object>> obtenerCAPPorServicio(int codiServ) {
        return repository.obtenerCAPPorServicio(codiServ);
    }

    public Map<String, Object> seleccionarCAPPorPersona(int codiPers) {
        List<Map<String, Object>> results = repository.seleccionaCAPPorPersona(codiPers);

        if (results.isEmpty()) {
            throw new NoSuchElementException("El Cargo con código " + codiPers + " no fue encontrado.");
            // return Collections.singletonMap("mensaje", "No existe turno con código " +
            // codiTurn);
        }
        return results.get(0);
    }

    public int agregarCAP(int codiPers, int codiServ) {
        return repository.agregarCAP(codiPers, codiServ);
    }

    public int agregarCAPCargo(int codiServ, int codiCarg) {
        return repository.agregarCAPCargo(codiServ, codiCarg);
    }

    public void eliminarCAP(int codiPers) {

        int filasAfectadas = repository.eliminarCAP(codiPers);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException("No se pudo editar el persona. El código " + codiPers + " no existe.");
        }
    }

    /* ====================== ASIGNAR CARGO ====================== */

    public List<Map<String, Object>> obtenerTrabajadoresconCargo() {
        return repository.obtenerTrabajadoresconCargo();
    }

    public Map<String, Object> seleccionarTrabajadoresconCargo(int codiPers) {
        List<Map<String, Object>> results = repository.seleccionarTrabajadoresconCargo(codiPers);

        if (results.isEmpty()) {
            throw new NoSuchElementException("La asignacion de Cargo con código " + codiPers + " no fue encontrado.");
            // return Collections.singletonMap("mensaje", "No existe turno con código " +
            // codiTurn);
        }
        return results.get(0);
    }

    public void asignarTrabajadoresconCargo(Integer codiPers, Integer codiCarg) {

        int filasAfectadas = repository.asignarTrabajadoresconCargo(codiPers, codiCarg);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException("No se pudo la asignacion. El código " + codiPers + " no existe.");
        }
    }

    /*====================== SECCIÓN DE CONTRATOS ======================*/

    public List<Map<String, Object>> listarContrato(String empresaId) {

        if (empresaId != null) {
            validarEmpresa(empresaId, "Empresa Destaque");
        }

        return repository.listarContrato(empresaId);
    }

    public List<Map<String, Object>> listarCargosContrato(String empresaIdDest) {
        validarEmpresa(empresaIdDest, "Empresa destacada");
        return repository.listarCargosContrato(empresaIdDest);
    }

    public List<Map<String, Object>> listarDepartamentosContrato(String empresaIdDest) {
        validarEmpresa(empresaIdDest, "Empresa destacada");
        return repository.listarDepartamentosContrato(empresaIdDest);
    }

    public Map<String, Object> seleccionarContrato(Integer codiCntr) {
        List<Map<String, Object>> results = repository.seleccionarContrato(codiCntr);
        if (results.isEmpty()) throw new NoSuchElementException("No existe contrato con código " + codiCntr);
        return results.get(0);
    }

    private void validarEmpresa(String id, String nombre) {
        if (id == null || !id.matches("[0-9]{2}") || !repository.empresaOficialExiste(id))
            throw new IllegalArgumentException(nombre + " no existe o no está activa en dbo.Empresa");
    }

    private void validarEmpresasContrato(String origen, String destino, Integer departamento) {
        validarEmpresa(origen, "Empresa Origen");

        if (destino == null || !destino.matches("[0-9]{2}")
                || !repository.empresaDestaqueActiva(destino)) {
            throw new IllegalArgumentException("Seleccione una Empresa Destaque habilitada");
        }

        if (departamento == null || !repository.departamentoDeEmpresa(departamento, destino)) {
            throw new IllegalArgumentException("El departamento no pertenece a la Empresa Destaque");
        }
    }

    private int verificarResultadoContrato(Map<String, Object> fila, boolean agregar) {
        Object valor = fila.get("resultado");
        if (!(valor instanceof Number)) throw new IllegalStateException("Respuesta inesperada del procedimiento de contrato");
        int resultado = ((Number) valor).intValue();
        if (resultado == 0) {
            if (agregar) throw new IllegalStateException("La persona ya tiene un contrato ACTIVO");
            throw new NoSuchElementException("No existe contrato para modificar");
        }
        if (resultado < 0) {
            Object mensaje = fila.get("error");
            if (mensaje == null) mensaje = fila.get("mensaje");
            throw new IllegalStateException(mensaje == null ? "Error al guardar contrato" : mensaje.toString());
        }
        return resultado;
    }

    public int agregarContrato(
            Integer codiPers,
            String numCntr,
            String tipoCntr,
            Integer codiDepa,
            Integer codiCarg,
            Integer numeHora,
            String tipoJorn,
            String modalCntr,
            String fechInic,
            String fechFina,
            Integer usuaCrea,
            String empresaId,
            String empresaIdDest) {

        validarEmpresasContrato(
                empresaId, empresaIdDest, codiDepa
        );

        if (numCntr == null || numCntr.trim().length() > 30) {
            throw new IllegalArgumentException(
                    "Número de contrato inválido (máximo 30 caracteres)"
            );
        }

        return verificarResultadoContrato(
                repository.agregarContrato(
                        codiPers,
                        numCntr,
                        tipoCntr,
                        codiDepa,
                        codiCarg,
                        numeHora,
                        tipoJorn,
                        modalCntr,
                        fechInic,
                        fechFina,
                        usuaCrea,
                        empresaId,
                        empresaIdDest
                ),
                true
        );
    }

    public int modificarContrato(
            Integer codiCntr,
            String numCntr,
            Integer codiDepa,
            Integer codiCarg,
            Integer numeHora,
            String tipoJorn,
            String modalCntr,
            String fechFina,
            Integer usuaModi,
            String empresaId,
            String empresaIdDest) {

        validarEmpresasContrato(
                empresaId, empresaIdDest, codiDepa
        );

        if (numCntr == null
                || numCntr.trim().isEmpty()
                || numCntr.length() > 30) {

            throw new IllegalArgumentException(
                    "El número de contrato es obligatorio (máximo 30 caracteres)"
            );
        }

        return verificarResultadoContrato(
                repository.modificarContrato(
                        codiCntr,
                        numCntr,
                        codiDepa,
                        codiCarg,
                        numeHora,
                        tipoJorn,
                        modalCntr,
                        fechFina,
                        usuaModi,
                        empresaId,
                        empresaIdDest
                ),
                false
        );
    }

    public int finalizarContrato(Integer codiCntr, String motivoFin, Integer usuaModi) {
        int resultado = repository.finalizarContrato(codiCntr, motivoFin, usuaModi);
        if (resultado < 0) throw new IllegalStateException("No se pudo finalizar el contrato");
        return resultado;
    }


    /*====================== SECCIÓN DE FERIADOS  ======================*/
    public List<Map<String, Object>> listarFeriados(String codiMes) {
        return repository.listarFeriados(codiMes);
    }


    public Map<String, Object> seleccionarFeriado(Integer codiFeri) {

        List<Map<String, Object>> results =
                repository.seleccionarFeriado(codiFeri);

        if (results.isEmpty()) {
            throw new NoSuchElementException(
                    "No existe feriado con código " + codiFeri
            );
        }

        return results.get(0);
    }
    public int agregarFeriado(String fechFeri) {

        int resultado = repository.agregarFeriado(fechFeri);

        if (resultado == -1) {
            throw new IllegalStateException(
                    "Ya existe un feriado registrado para la fecha " + fechFeri
            );
        }

        if (resultado <= 0) {
            throw new IllegalStateException(
                    "Error al registrar el feriado"
            );
        }

        return resultado;
    }
    public int modificarFeriado(Integer codiFeri, String fechFeri) {

        int filasAfectadas =
                repository.modificarFeriado(codiFeri, fechFeri);

        if (filasAfectadas == 0) {
            throw new NoSuchElementException(
                    "No existe feriado para modificar con código " + codiFeri
            );
        }

        if (filasAfectadas == -1) {
            throw new IllegalStateException(
                    "Ya existe otro feriado registrado para la fecha " + fechFeri
            );
        }

        if (filasAfectadas < 0) {
            throw new IllegalStateException(
                    "No se pudo modificar el feriado"
            );
        }

        return filasAfectadas;
    }
    /*
     * ====================== SECCIÓN LICENCIAS  ======================
     */
    public List<Map<String, Object>> listarLicencia(
            String empresaId,
            Integer codiPers,
            String anio
    ) {
        return repository.listarLicencia(
                empresaId,
                codiPers,
                anio
        );
    }

    public int agregarLicencia(
            String empresaId,
            Integer codiPers,
            LocalDate fechLiceIni,
            LocalDate fechLiceFin,
            String cortLice
    ) {

        if (empresaId == null || !empresaId.matches("[0-9]{2}") || codiPers == null || fechLiceIni == null || fechLiceFin == null || cortLice == null) {
            throw new IllegalArgumentException("Parámetros obligatorios incompletos");
        }

        return repository.agregarLicencia(
                empresaId,
                codiPers,
                fechLiceIni,
                fechLiceFin,
                cortLice
        );
    }

    public int eliminarLicencia(
            String empresaId,
            Integer codiPers,
            LocalDate fechLiceIni,
            LocalDate fechLiceFin
    ) {

        if (empresaId == null || !empresaId.matches("[0-9]{2}") || codiPers == null || fechLiceIni == null || fechLiceFin == null) {
            throw new IllegalArgumentException("Parámetros obligatorios incompletos");
        }

        if (fechLiceIni.isAfter(fechLiceFin)) {
            throw new IllegalArgumentException("La fecha inicio no puede ser mayor que la fecha fin");
        }

        return repository.eliminarLicencia(
                empresaId,
                codiPers,
                fechLiceIni,
                fechLiceFin
        );
    }

    /*
     * ====================== SECCIÓN TIPO DE LICENCIA  ======================
     */
    public List<Map<String, Object>> listarTipoLicencia() {
        return repository.listarTipoLicencia();
    }

    /*
     * ====================== SECCIÓN PERSONA AÑO  ======================
     */
    public List<Map<String, Object>> listarPersonaAnio(
            String empresaId,
            String anio
    ) {
        return repository.listarPersonaAnio(
                empresaId,
                anio
        );
    }


    /*
     * ====================== SECCIÓN TIPO DE OBSERVACION ======================
     */
    public List<Map<String, Object>> listarTipoObservacion(

    ) {
        return repository.listarTipoObservacion(

        );
    }



    /* =========== HORARIOS AUTORIZADOS POR DEPARTAMENTO =========== */

    public List<Map<String, Object>> listarHorariosDepartamento(Integer codiDepa) {
        if (codiDepa == null || codiDepa <= 0) {
            throw new IllegalArgumentException("El departamento es obligatorio");
        }
        return repository.listarHorariosDepartamento(codiDepa);
    }

    public Map<String, Object> guardarHorariosDepartamento(Integer codiDepa,
                                                           List<Integer> horarios,
                                                           Integer usuario) {
        if (codiDepa == null || codiDepa <= 0 || usuario == null || usuario <= 0 || horarios == null) {
            throw new IllegalArgumentException("Datos obligatorios incompletos");
        }
        if (horarios.stream().anyMatch(h -> h == null || h < 0)) {
            throw new IllegalArgumentException("La lista contiene códigos de horario inválidos");
        }
        if (horarios.size() != new java.util.HashSet<>(horarios).size()) {
            throw new IllegalArgumentException("La lista contiene horarios duplicados");
        }
        StringBuilder xml = new StringBuilder("<horarios>");
        for (Integer codigo : horarios) {
            xml.append("<codiHora>").append(codigo).append("</codiHora>");
        }
        xml.append("</horarios>");
        Map<String, Object> resultado = repository.guardarHorariosDepartamento(codiDepa, xml.toString(), usuario);
        Object correcto = resultado.get("correcto");
        if (!(correcto instanceof Number) || ((Number) correcto).intValue() != 1) {
            throw new IllegalStateException("El procedimiento no confirmó el guardado");
        }
        return resultado;
    }
    public List<Map<String, Object>> listarHorariosPermitidos(
            Integer codiDepa) {

        return repository.listarHorariosPermitidos(codiDepa);
    }

    /* =====================================================
   MANTENIMIENTO DE EMPRESA MAESTRA
   ===================================================== */

    public List<Map<String, Object>> listarEmpresaMaestra() {
        return repository.listarEmpresaMaestra();
    }

    public Map<String, Object> agregarEmpresaMaestra(
            Map<String, Object> datos) {

        validarDatosEmpresaMaestra(datos);

        return repository.agregarEmpresaMaestra(datos);
    }

    public Map<String, Object> modificarEmpresaMaestra(
            Map<String, Object> datos) {

        validarCodigoEmpresaMaestra(
                textoEmpresaMaestra(datos, "EmpresaId")
        );

        validarDatosEmpresaMaestra(datos);

        return repository.modificarEmpresaMaestra(datos);
    }

    public Map<String, Object> anularEmpresaMaestra(
            String empresaId, String usuario) {

        validarCodigoEmpresaMaestra(empresaId);

        if (usuario == null || usuario.trim().isEmpty()
                || usuario.length() > 10) {

            throw new IllegalArgumentException(
                    "Usuario de sistema inválido"
            );
        }

        return repository.anularEmpresaMaestra(
                empresaId, usuario
        );
    }

    /* ================= VALIDACIONES ================= */

    private String textoEmpresaMaestra(
            Map<String, Object> datos, String campo) {

        Object valor = datos.get(campo);

        return valor == null ? "" : valor.toString().trim();
    }

    private void validarCodigoEmpresaMaestra(String codigo) {

        if (codigo == null || !codigo.matches("[0-9]{2}")) {
            throw new IllegalArgumentException(
                    "Código de empresa inválido"
            );
        }
    }

    private void validarCampoEmpresaMaestra(
            Map<String, Object> datos,
            String campo,
            String etiqueta,
            int longitud,
            boolean obligatorio) {

        String valor = textoEmpresaMaestra(datos, campo);

        if (obligatorio && valor.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingrese " + etiqueta
            );
        }

        if (valor.length() > longitud) {
            throw new IllegalArgumentException(
                    etiqueta + ": máximo "
                            + longitud + " caracteres"
            );
        }
    }

    private void validarDatosEmpresaMaestra(
            Map<String, Object> datos) {

        validarCampoEmpresaMaestra(datos,
                "EmpresaDescripcion", "la descripción", 50, true);

        validarCampoEmpresaMaestra(datos,
                "EmpresaRazSocial", "la razón social", 50, true);

        validarCampoEmpresaMaestra(datos,
                "EmpresaDirecc", "la dirección", 50, true);

        validarCampoEmpresaMaestra(datos,
                "EmpresaAbrev", "la abreviatura", 50, true);

        validarCampoEmpresaMaestra(datos,
                "UsrSistema", "el usuario", 10, true);

        validarCampoEmpresaMaestra(datos,
                "EmpresaTelef01", "Teléfono 1", 8, false);

        validarCampoEmpresaMaestra(datos,
                "EmpresaTelef02", "Teléfono 2", 8, false);

        validarCampoEmpresaMaestra(datos,
                "EmpresaTelef03", "Teléfono 3", 8, false);

        validarCampoEmpresaMaestra(datos,
                "EmpresaFax", "Fax", 10, false);

        validarCampoEmpresaMaestra(datos,
                "EmpresaFicEle", "Ficha electrónica", 15, false);

        validarCampoEmpresaMaestra(datos,
                "EmpresaMail", "Correo electrónico", 200, false);

        validarCampoEmpresaMaestra(datos,
                "EmpFileNameFirma", "Archivo de firma", 20, false);

        validarCampoEmpresaMaestra(datos,
                "EmpRepLegal", "Representante legal", 100, false);

        String ruc = textoEmpresaMaestra(datos, "EmpresaRUC");

        if (!ruc.matches("[0-9]{11}")) {
            throw new IllegalArgumentException(
                    "El RUC debe contener 11 dígitos"
            );
        }

        String departamento = textoEmpresaMaestra(datos, "DptoGeoId");
        String provincia = textoEmpresaMaestra(datos, "ProvGeoId");
        String distrito = textoEmpresaMaestra(datos, "DistGeoId");

        if (!departamento.matches("[0-9]{2}")
                || !provincia.matches("[0-9]{2}")
                || !distrito.matches("[0-9]{2}")) {

            throw new IllegalArgumentException(
                    "Seleccione la ubicación geográfica completa"
            );
        }

        // Columnas NOT NULL que admiten cadenas vacías.
        for (String campo : new String[]{
                "EmpresaTelef01",
                "EmpresaTelef02",
                "EmpresaTelef03",
                "EmpresaFax"}) {

            datos.put(campo, textoEmpresaMaestra(datos, campo));
        }

        // Validar Empresa Destaque
        Object destaque = datos.get("EsEmpresaDestaque");

        if (destaque == null) {

            datos.put("EsEmpresaDestaque", false);

        } else {

            String valor = destaque.toString();

            if ("true".equalsIgnoreCase(valor) || "1".equals(valor)) {

                datos.put("EsEmpresaDestaque", true);

            } else if ("false".equalsIgnoreCase(valor)
                    || "0".equals(valor)) {

                datos.put("EsEmpresaDestaque", false);

            } else {

                throw new IllegalArgumentException(
                        "Valor de Empresa Destaque inválido"
                );
            }
        }

        // NUEVO: Validar HabilitadoParaRRHH
        Object habilitadoRRHH = datos.get("HabilitadoParaRRHH");

        if (habilitadoRRHH != null) {

            String valor = habilitadoRRHH.toString().trim();

            if ("true".equalsIgnoreCase(valor) || "1".equals(valor)) {

                datos.put("HabilitadoParaRRHH", true);

            } else if ("false".equalsIgnoreCase(valor)
                    || "0".equals(valor)) {

                datos.put("HabilitadoParaRRHH", false);

            } else {

                throw new IllegalArgumentException(
                        "Valor de Habilitado para RRHH inválido"
                );
            }
        }
    }

    /* ================= UBICACIÓN GEOGRÁFICA ================= */

    public List<Map<String, Object>> listarDepartamentosGeo() {
        return repository.listarDepartamentosGeo();
    }

    public List<Map<String, Object>> listarProvinciasGeo(
            String dptoGeoId) {

        return repository.listarProvinciasGeo(dptoGeoId);
    }

    public List<Map<String, Object>> listarDistritosGeo(
            String dptoGeoId, String provGeoId) {

        return repository.listarDistritosGeo(
                dptoGeoId, provGeoId
        );
    }

    /* ====================== PERMISOS DE PROCESAMIENTO ====================== */

    public List<Map<String, Object>> listarUsuariosPermisosProcesamiento(
            Integer usuario) {

        validarSupervisorPermisos(usuario);

        return repository.listarUsuariosPermisosProcesamiento();
    }

    public List<Map<String, Object>> listarPermisosProcesamiento(
            Integer usecod, Integer usuario) {

        validarSupervisorPermisos(usuario);
        validarUsuarioAuxRH(usecod);

        return repository.listarPermisosProcesamiento(usecod);
    }

    public Map<String, Object> guardarPermisosProcesamiento(
            Integer usecod,
            String servicios,
            Integer usuario) {

        validarSupervisorPermisos(usuario);
        validarUsuarioAuxRH(usecod);

        if (servicios == null) {
            throw new IllegalArgumentException(
                    "Debe indicar los servicios seleccionados.");
        }

        servicios = servicios.trim();

        if (!servicios.isEmpty()
                && !servicios.matches("[1-9][0-9]*(,[1-9][0-9]*)*")) {

            throw new IllegalArgumentException(
                    "La lista de servicios contiene valores inválidos.");
        }

        return repository.guardarPermisosProcesamiento(
                usecod, servicios, usuario);
    }

    private void validarUsuarioAuxRH(Integer usecod) {

        if (usecod == null || usecod <= 0
                || !repository.esUsuarioAuxRH(usecod)) {

            throw new IllegalArgumentException(
                    "El usuario debe pertenecer al grupo AUXRH y estar activo.");
        }
    }

    private void validarSupervisorPermisos(Integer usuario) {

        if (usuario == null || usuario <= 0
                || !repository.esUsuarioAdministradorPermisos(usuario)) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "No tiene permisos para administrar este mantenimiento.");
        }
    }

    public List<Map<String, Object>> listarResumenPermisosProcesamiento(
            Integer usuario) {

        validarSupervisorPermisos(usuario);

        List<Map<String, Object>> usuarios =
                repository.listarUsuariosPermisosProcesamiento();

        List<Map<String, Object>> permisos =
                repository.listarResumenPermisosProcesamiento();

        Map<Integer, Map<String, Object>> usuariosPorCodigo =
                new java.util.HashMap<>();

        for (Map<String, Object> u : usuarios) {

            Integer usecod = ((Number) u.get("usecod")).intValue();

            usuariosPorCodigo.put(usecod, u);
        }

        List<Map<String, Object>> resultado =
                new java.util.ArrayList<>();

        for (Map<String, Object> permiso : permisos) {

            Integer usecod =
                    ((Number) permiso.get("usecod")).intValue();

            Map<String, Object> datosUsuario =
                    usuariosPorCodigo.get(usecod);

            if (datosUsuario == null) {
                continue;
            }

            Map<String, Object> fila =
                    new java.util.LinkedHashMap<>();

            fila.putAll(permiso);

            fila.put("useusr", datosUsuario.get("useusr"));
            fila.put("usenam", datosUsuario.get("usenam"));
            fila.put("estado", "A");

            resultado.add(fila);
        }

        return resultado;
    }

    public List<Map<String, Object>> listarUsuariosDisponiblesPermisos(
            Integer usuario) {

        validarSupervisorPermisos(usuario);

        List<Map<String, Object>> usuarios =
                repository.listarUsuariosPermisosProcesamiento();

        List<Map<String, Object>> permisos =
                repository.listarResumenPermisosProcesamiento();

        java.util.Set<Integer> usuariosAsignados =
                new java.util.HashSet<>();

        for (Map<String, Object> permiso : permisos) {

            Integer usecod =
                    ((Number) permiso.get("usecod")).intValue();

            usuariosAsignados.add(usecod);
        }

        List<Map<String, Object>> disponibles =
                new java.util.ArrayList<>();

        for (Map<String, Object> u : usuarios) {

            Integer usecod =
                    ((Number) u.get("usecod")).intValue();

            if (!usuariosAsignados.contains(usecod)) {

                disponibles.add(u);
            }
        }

        return disponibles;
    }

}
