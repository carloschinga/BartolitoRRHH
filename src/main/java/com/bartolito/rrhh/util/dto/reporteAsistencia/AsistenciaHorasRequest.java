package com.bartolito.rrhh.util.dto.reporteAsistencia;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class AsistenciaHorasRequest {

    private String fecha;
    private Integer codiPers;
    private String dni;
    private String persona;
    private Integer numero_horas;
    private String ingreso;
    private String salida;
    private String tiempo_real;
    private BigDecimal horas_normales;
    private BigDecimal hora_doble_feriado;
    private BigDecimal hora_doble_descanso ;
    private BigDecimal hora_nocturno;
    private BigDecimal hora_extra_25;
    private BigDecimal hora_extra_35;
    private String observacion;
    private String usuario;
}
