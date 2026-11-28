package pe.com.claro.shell.batchinvoiceupdateerror.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pe.com.claro.shell.batchinvoiceupdateerror.util.Constantes;

/**
 * Configuracion de correo leida de sod-general-configurations (configGroup de properties).
 * Llaves esperadas: REMITENTE, DESTINATARIO, ASUNTO, MENSAJE y HTMLFLAG.
 * Inmutable: se arma una vez en la Actividad 1.
 */
public class ConfiguracionNotificacion {

  private final String remitente;
  private final List<String> to;
  private final String subject;
  private final String body;
  private final Long htmlflag;

  private ConfiguracionNotificacion(String remitente, List<String> to, String subject, String body,
      Long htmlflag) {
    this.remitente = remitente;
    this.to = to;
    this.subject = subject;
    this.body = body;
    this.htmlflag = htmlflag;
  }

  /**
   * Arma la configuracion desde el mapa configKey/configValue. Retorna null si no se
   * obtuvo ninguna de las llaves de correo.
   */
  public static ConfiguracionNotificacion desde(Map<String, String> configuraciones) {
    if (configuraciones == null) {
      return null;
    }
    String remitente = valor(configuraciones, Constantes.CONFIG_KEY_REMITENTE);
    String destinatario = valor(configuraciones, Constantes.CONFIG_KEY_DESTINATARIO);
    String asunto = valor(configuraciones, Constantes.CONFIG_KEY_ASUNTO);
    String mensaje = valor(configuraciones, Constantes.CONFIG_KEY_MENSAJE);
    String htmlflag = valor(configuraciones, Constantes.CONFIG_KEY_HTMLFLAG);
    if (remitente == null && destinatario == null && asunto == null && mensaje == null) {
      return null;
    }
    return new ConfiguracionNotificacion(remitente, separar(destinatario), asunto, mensaje, numero(htmlflag));
  }

  /**
   * La configuracion esta completa cuando hay remitente, destinatarios, asunto y cuerpo
   * (Actividad 10: validar que la configuracion de correo este completa).
   */
  public boolean esCompleta() {
    return remitente != null && !remitente.trim().isEmpty()
        && !to.isEmpty()
        && subject != null && !subject.trim().isEmpty()
        && body != null && !body.trim().isEmpty();
  }

  private static String valor(Map<String, String> configuraciones, String llave) {
    String valor = configuraciones.get(llave);
    return valor == null || valor.trim().isEmpty() ? null : valor.trim();
  }

  private static List<String> separar(String destinatarios) {
    List<String> lista = new ArrayList<String>();
    if (destinatarios != null) {
      for (String correo : destinatarios.split("[,;]")) {
        if (!correo.trim().isEmpty()) {
          lista.add(correo.trim());
        }
      }
    }
    return lista;
  }

  private static Long numero(String valor) {
    if (valor == null) {
      return null;
    }
    try {
      return Long.valueOf(valor);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  public String getRemitente() {
    return remitente;
  }

  public String getSubject() {
    return subject;
  }

  public List<String> getTo() {
    return to;
  }

  public String getBody() {
    return body;
  }

  public Long getHtmlflag() {
    return htmlflag;
  }
}
