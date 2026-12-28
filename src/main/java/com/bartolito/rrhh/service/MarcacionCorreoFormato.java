package com.bartolito.rrhh.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Genera el asunto y el cuerpo; no realiza consultas, ajustes ni envíos. */
final class MarcacionCorreoFormato {
    static final String MARCADOR_HTML = "<!-- BARTOLITO_RRHH_HTML_V1 -->";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private MarcacionCorreoFormato() { }

    static String asunto(String ambiente, String nombre, List<Map<String,Object>> eventos) {
        int a=0, e=0, m=0;
        for (Map<String,Object> h : eventos) {
            switch (operacion(h)) {
                case "A": a++; break;
                case "E": e++; break;
                case "M": m++; break;
                default: break;
            }
        }
        String accion = a==eventos.size() ? (a==1 ? "Marcación agregada" : "Marcaciones agregadas")
                : e==eventos.size() ? (e==1 ? "Marcación anulada" : "Marcaciones anuladas")
                : m==eventos.size() ? (m==1 ? "Marcación modificada" : "Marcaciones modificadas")
                : "Ajustes de marcaciones";
        String prefijo = ("PRUEBA".equals(ambiente) ? "[PRUEBA] " : "") + "Bartolito RRHH | " + accion + " | ";
        String sufijo = " | " + fechas(eventos);
        String n = valor(nombre).replaceAll("[\\r\\n\\t\\p{Cntrl}]+", " ").trim();
        int max = 250-prefijo.length()-sufijo.length();
        if (max < 4) return limitar(prefijo + n + sufijo, 250);
        return prefijo + limitar(n, max) + sufijo;
    }

    static String cuerpo(String ambiente, UUID lote, String nombre, int emp, String empresa,
            String departamento, int grupo, String servicio, String usuario,
            List<Map<String,Object>> eventos) {
        int a=0,e=0,m=0;
        for (Map<String,Object> h : eventos) {
            switch(operacion(h)) {
                case "A": a++; break;
                case "E": e++; break;
                case "M": m++; break;
                default: break;
            }
        }
        StringBuilder b = new StringBuilder(5000 + eventos.size()*1100);
        b.append(MARCADOR_HTML)
            .append("<!doctype html><html lang='es'><head><meta charset='UTF-8'>")
            .append("<meta name='viewport' content='width=device-width,initial-scale=1.0'>")
            .append("<title>Bartolito RRHH - Ajustes de marcaciones</title></head>")
            .append("<body style='margin:0;padding:0;background:#eef2f6;font-family:Arial,Helvetica,sans-serif;color:#26374b;'>")
            .append("<table role='presentation' width='100%' cellspacing='0' cellpadding='0' border='0' style='background:#eef2f6;'><tr><td align='center' style='padding:24px 10px;'>")
            .append("<table role='presentation' width='100%' cellspacing='0' cellpadding='0' border='0' style='max-width:680px;background:#ffffff;border:1px solid #dbe3ed;border-radius:12px;overflow:hidden;'>")
            .append("<tr><td bgcolor='#173c63' style='padding:23px 25px;color:#ffffff;background:#173c63;'>")
            .append("<div style='font-size:13px;letter-spacing:1px;font-weight:bold;color:#c7def3;'>BARTOLITO &middot; RRHH</div>")
            .append("<div style='font-size:24px;font-weight:bold;line-height:1.3;margin-top:8px;'>Ajustes de marcaciones</div>")
            .append("<div style='font-size:13px;color:#e4eef9;margin-top:6px;'>Notificación automática de asistencia</div></td></tr>");
        if ("PRUEBA".equals(ambiente))
            b.append("<tr><td bgcolor='#fff4d9' style='padding:11px 25px;font-size:13px;font-weight:bold;color:#8b520b;'>AMBIENTE DE PRUEBA</td></tr>");
        b.append("<tr><td style='padding:23px 25px 11px;'>")
            .append("<div style='font-size:13px;color:#52677d;'>Trabajador</div>")
            .append("<div style='font-size:20px;line-height:1.4;font-weight:bold;color:#173c63;margin-top:4px;'>")
            .append(html(nombre)).append("</div><div style='font-size:13px;color:#52677d;margin-top:5px;'>ID personal: ")
            .append(emp).append(" &nbsp;&middot;&nbsp; Fecha: ").append(html(fechas(eventos))).append("</div>")
            .append("<table role='presentation' width='100%' cellspacing='0' cellpadding='0' style='margin-top:17px;background:#f4f7fa;border:1px solid #e1e8f0;border-radius:8px;'>");
        dato(b,"Empresa",empresa);
        dato(b,"Departamento",departamento);
        dato(b,"Grupo",String.valueOf(grupo));
        dato(b,"Servicio",servicio);
        dato(b,"Usuario responsable",usuario);
        b.append("</table></td></tr><tr><td style='padding:10px 25px 23px;'>")
            .append("<div style='font-size:17px;font-weight:bold;color:#173c63;margin-bottom:9px;'>")
            .append(eventos.size()).append(eventos.size()==1 ? " cambio registrado" : " cambios registrados").append("</div>")
            .append("<div style='font-size:13px;line-height:1.8;margin-bottom:15px;'>");
        if(a>0) b.append(insignia(a + " agregada(s)","#e8f5ed","#17683e")).append(" &nbsp; ");
        if(e>0) b.append(insignia(e + " anulada(s)","#fdebec","#9e2530")).append(" &nbsp; ");
        if(m>0) b.append(insignia(m + " modificada(s)","#fff1dc","#92510c"));
        b.append("</div><table width='100%' cellspacing='0' cellpadding='0' border='0' style='border:1px solid #dbe3ed;border-collapse:collapse;font-size:13px;'>")
            .append("<tr bgcolor='#e8eff6' style='color:#173c63;'>");
        for(String t : new String[]{"Acción","Fecha","Hora","Tipo"})
            b.append("<th scope='col' align='left' style='padding:11px 8px;border-bottom:1px solid #dbe3ed;'>").append(t).append("</th>");
        b.append("</tr>");
        for (Map<String,Object> h : eventos) {
            String op=operacion(h), etiqueta="AJUSTE", fondo="#edf2f7", tinta="#354b63";
            if("A".equals(op)){ etiqueta="AGREGADA"; fondo="#e8f5ed"; tinta="#17683e"; }
            else if("E".equals(op)){ etiqueta="ANULADA"; fondo="#fdebec"; tinta="#9e2530"; }
            else if("M".equals(op)){ etiqueta="MODIFICADA"; fondo="#fff1dc"; tinta="#92510c"; }
            b.append("<tr><td style='padding:12px 8px;vertical-align:top;'>")
                .append(insignia(etiqueta,fondo,tinta)).append("</td>");
            celda(b,fecha(h.get("fecha")));
            celda(b,hora(h.get("hora_ajustada")));
            celda(b,tipo(h.get("tipomarc")));
            b.append("</tr><tr><td colspan='4' style='padding:0 10px 13px;line-height:1.55;border-bottom:1px solid #dbe3ed;'>")
                .append("<div style='font-size:12px;color:#52677d;'>Clasificación: <strong>")
                .append(html(h.get("codiClasAjuste"))).append("</strong></div>")
                .append("<div style='margin-top:5px;overflow-wrap:anywhere;'><strong>Glosa:</strong> ")
                .append(html(h.get("motivo")).replace("\r\n","\n").replace("\r","\n").replace("\n","<br>"))
                .append("</div><div style='font-size:11px;color:#64748b;margin-top:7px;'>ID marcación: ")
                .append(html(h.get("id_marcacion"))).append(" &nbsp;&middot;&nbsp; ID ajuste: ")
                .append(html(h.get("id_ajuste"))).append("<br>Fecha de operación: ")
                .append(html(fechaHora(h.get("fechcrea")))).append("</div></td></tr>");
        }
        b.append("</table><p style='font-size:13px;color:#52677d;line-height:1.6;margin:17px 0 0;'>Los cambios indicados quedaron registrados en el historial de asistencia.</p></td></tr>")
            .append("<tr><td bgcolor='#f4f7fa' style='padding:17px 25px;color:#64748b;font-size:11px;line-height:1.6;border-top:1px solid #e1e8f0;'>")
            .append("<strong>Bartolito RRHH</strong> &middot; Mensaje automático<br>Referencia: ")
            .append(html(lote)).append("</td></tr></table></td></tr></table></body></html>");
        return b.toString();
    }

    private static void dato(StringBuilder b,String etiqueta,String contenido) {
        b.append("<tr><td style='font-size:12px;color:#52677d;padding:7px 12px;vertical-align:top;width:34%;'>")
            .append(etiqueta).append("</td><td style='font-size:13px;color:#26374b;font-weight:bold;padding:7px 12px;'>")
            .append(html(contenido)).append("</td></tr>");
    }

    private static void celda(StringBuilder b,String contenido) {
        b.append("<td style='padding:12px 8px;vertical-align:top;font-size:13px;'>")
            .append(html(contenido)).append("</td>");
    }

    private static String insignia(String texto,String fondo,String tinta) {
        return "<span style='display:inline-block;background:"+fondo+";color:"+tinta
                +";padding:4px 7px;border-radius:5px;font-size:11px;font-weight:bold;'>"+html(texto)+"</span>";
    }

    private static String operacion(Map<String,Object> h) {
        return valor(h.get("tipoOperacion")).toUpperCase(Locale.ROOT);
    }

    private static String tipo(Object o) {
        String s=valor(o);
        return "0".equals(s)||"false".equalsIgnoreCase(s) ? "Entrada"
                : "1".equals(s)||"true".equalsIgnoreCase(s) ? "Salida" : "Sin clasificar";
    }

    private static String fechas(List<Map<String,Object>> eventos) {
        Set<String> f = new LinkedHashSet<>();
        for (Map<String,Object> h : eventos) f.add(fecha(h.get("fecha")));
        return f.size()==1 ? f.iterator().next() : "Varias fechas";
    }

    private static String fecha(Object o) {
        String s=valor(o);
        try { return LocalDate.parse(s.substring(0,10)).format(FECHA); }
        catch (RuntimeException ex) { return s; }
    }

    private static String hora(Object o) {
        String s=valor(o);
        return s.matches("\\d{2}:\\d{2}:\\d{2}\\.\\d+") ? s.substring(0,8) : s;
    }

    private static String fechaHora(Object o) {
        String s=valor(o);
        if(s.length()>=19 && (s.charAt(10)==' ' || s.charAt(10)=='T'))
            return fecha(s.substring(0,10))+" "+s.substring(11); // conserva precisión de auditoría
        return s;
    }

    private static String valor(Object o) {
        return o==null || o.toString().trim().isEmpty() ? "No registrado" : o.toString().trim();
    }

    private static String html(Object o) {
        return valor(o).replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&#39;");
    }

    private static String limitar(String s,int max) {
        if(s.length()<=max) return s;
        if(max<=1) return "…";
        int fin=max-1;
        if(Character.isHighSurrogate(s.charAt(fin-1))) fin--;
        return s.substring(0,fin)+"…";
    }
}
