package com.bartolito.rrhh.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Locale;

@Configuration
@EnableScheduling
class MarcacionCorreoScheduling { }

@Component
public class MarcacionCorreoWorker {
    private static final Logger log = LoggerFactory.getLogger(MarcacionCorreoWorker.class);
    private final JdbcTemplate db;
    private final ObjectProvider<JavaMailSender> mail;
    private final boolean enviar;
    private final String ambiente, destinatario, remitente, host;

    public MarcacionCorreoWorker(@Qualifier("sigoldJdbcTemplate") JdbcTemplate db,
                                 ObjectProvider<JavaMailSender> mail,
                                 @Value("${rrhh.notificaciones.marcaciones.enviar:false}") boolean enviar,
                                 @Value("${rrhh.notificaciones.marcaciones.ambiente:PRUEBA}") String ambiente,
                                 @Value("${rrhh.notificaciones.marcaciones.destinatario-prueba:}") String prueba,
                                 @Value("${rrhh.notificaciones.marcaciones.destinatario:mdiaz@gruposanbartolome.com}") String produccion,
                                 @Value("${rrhh.notificaciones.marcaciones.remitente:}") String remitente,
                                 @Value("${spring.mail.host:}") String host) {
        this.db = db;
        this.mail = mail;
        this.enviar = enviar;
        this.ambiente = ambiente.trim().toUpperCase(Locale.ROOT);
        this.destinatario = ("PRUEBA".equals(this.ambiente) ? prueba : produccion).trim();
        this.remitente = remitente.trim();
        this.host = host.trim();
        if (enviar && (!("PRUEBA".equals(this.ambiente) || "PRODUCCION".equals(this.ambiente))
                || !direccion(this.destinatario) || !direccion(this.remitente)
                || ("PRUEBA".equals(this.ambiente) && destinatario.equalsIgnoreCase(produccion.trim()))))
            throw new IllegalArgumentException("Revise ambiente, correo de prueba y remitente.");
    }

    private static boolean direccion(String s) {
        return s.matches("[^\\s,@;]+@[^\\s,@;]+\\.[^\\s,@;]+");
    }

    @Scheduled(fixedDelayString="${rrhh.notificaciones.marcaciones.intervalo-ms:15000}")
    public void despachar() {
        if (!enviar) return;
        try {
            // Un envío abandonado puede haber sido aceptado por SMTP: no duplicar automáticamente.
            db.update("UPDATE dbo.bart_rrhh_marcaciones_notificacion SET estado='REVISION', "
                    + "ultimoError=N'Resultado SMTP incierto; verificar antes de reenviar.' "
                    + "WHERE estado='ENVIANDO' AND ambiente=? AND destinatario=? "
                    + "AND inicioEnvio < DATEADD(minute,-15,SYSDATETIME())", ambiente,destinatario);
            for (int i=0; i<10; i++) {
                List<Map<String,Object>> filas = db.queryForList(
                        ";WITH siguiente AS (SELECT TOP (1) * FROM dbo.bart_rrhh_marcaciones_notificacion WITH(UPDLOCK,ROWLOCK) "
                                + "WHERE ambiente=? AND destinatario=? AND estado='PENDIENTE' AND siguienteIntento<=SYSDATETIME() "
                                + "ORDER BY id_notificacion) UPDATE siguiente SET estado='ENVIANDO', intentos=intentos+1, "
                                + "inicioEnvio=SYSDATETIME(),ultimoError=NULL "
                                + "OUTPUT INSERTED.id_notificacion,INSERTED.destinatario,INSERTED.asunto,INSERTED.cuerpo,INSERTED.intentos;",
                        ambiente,destinatario);
                if (filas.isEmpty()) break;
                procesar(filas.get(0));
            }
        } catch (RuntimeException e) {
            // No incluir glosas, direcciones ni credenciales en el log.
            log.error("RRHH: no se pudo procesar cola de correo ({})",e.getClass().getSimpleName());
        }
    }

    private void procesar(Map<String,Object> fila) {
        long id=((Number)fila.get("id_notificacion")).longValue();
        int intentos=((Number)fila.get("intentos")).intValue();
        JavaMailSender sender;
        SimpleMailMessage msg = new SimpleMailMessage();
        MimeMessage mime = null;
        try {
            sender = mail.getIfAvailable();
            if (sender == null || host.isEmpty()) {
                reintentar(id,intentos,"SMTP todavía no configurado.");
                return;
            }
            String cuerpo = String.valueOf(fila.get("cuerpo"));
            String destino = String.valueOf(fila.get("destinatario"));
            String asunto = String.valueOf(fila.get("asunto"));
            if (cuerpo.startsWith(MarcacionCorreoFormato.MARCADOR_HTML)) {
                mime = sender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(mime, false, "UTF-8");
                helper.setFrom(remitente);
                helper.setTo(destino);
                helper.setSubject(asunto);
                helper.setText(cuerpo.substring(MarcacionCorreoFormato.MARCADOR_HTML.length()), true);
            } else {
                // Compatibilidad con notificaciones antiguas de texto plano.
                msg.setFrom(remitente);
                msg.setTo(destino);
                msg.setSubject(asunto);
                msg.setText(cuerpo);
            }
        } catch (MessagingException | RuntimeException e) {
            reintentar(id,intentos,"Configuración SMTP incorrecta.");
            return;
        }
        try {
            if (mime != null) sender.send(mime);
            else sender.send(msg);
        } catch (MailAuthenticationException e) {
            // No se autenticó: no se entregó este correo.
            reintentar(id,intentos,"SMTP rechazó la autenticación.");
            return;
        } catch (RuntimeException e) {
            // El resultado puede ser ambiguo, por ejemplo una caída tras aceptar el mensaje.
            db.update("UPDATE dbo.bart_rrhh_marcaciones_notificacion SET estado='REVISION',ultimoError=? "
                            + "WHERE id_notificacion=? AND estado='ENVIANDO'",
                    "SMTP: " + e.getClass().getSimpleName() + ". Verificar antes de reenviar.",id);
            return;
        }
        // Separado del try de SMTP: si la BD falla, queda ENVIANDO y luego pasa a REVISION.
        db.update("UPDATE dbo.bart_rrhh_marcaciones_notificacion SET estado='ENVIADO', "
                + "fechaEnvio=SYSDATETIME(),ultimoError=NULL WHERE id_notificacion=? AND estado='ENVIANDO'",id);
    }

    private void reintentar(long id, int intentos, String error) {
        db.update("UPDATE dbo.bart_rrhh_marcaciones_notificacion SET estado=?,ultimoError=?,"
                        + "siguienteIntento=DATEADD(minute,?,SYSDATETIME()) WHERE id_notificacion=? AND estado='ENVIANDO'",
                intentos>=3 ? "ERROR" : "PENDIENTE",error,intentos*5,id);
    }
}
