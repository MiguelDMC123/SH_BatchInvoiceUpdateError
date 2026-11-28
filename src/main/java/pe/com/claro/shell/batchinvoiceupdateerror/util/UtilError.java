package pe.com.claro.shell.batchinvoiceupdateerror.util;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.sql.SQLNonTransientConnectionException;
import java.sql.SQLRecoverableException;
import java.sql.SQLTimeoutException;
import java.text.MessageFormat;
import java.util.Locale;

import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;

/**
 * Construye el mensaje de error estandar y clasifica el motivo del fallo.
 */
public class UtilError {

  private UtilError() {
  }

  /**
   * "Error en " + actividad + " - " + detalle + " [" + executionId + "]"
   */
  public static String construirMensaje(String nombreActividad, String detalle, String executionId) {
    return MessageFormat.format(Constantes.MENSAJE_ERROR, nombreActividad, detalle, executionId);
  }

  /**
   * "Servicio " + nombreServicio + ". " + motivo
   */
  public static String detalleServicio(String nombreServicio, String motivo) {
    return MessageFormat.format(Constantes.DETALLE_SERVICIO, nombreServicio, motivo);
  }

  /**
   * "BD " + nombreBd + ". " + motivo
   */
  public static String detalleBd(String nombreBd, String motivo) {
    return MessageFormat.format(Constantes.DETALLE_BD, nombreBd, motivo);
  }

  /**
   * Error de una actividad sobre un servicio ("Servicio X. motivo").
   */
  public static ActividadException errorServicio(String nombreServicio, Exception e) {
    return new ActividadException("Servicio " + nombreServicio, clasificarMotivo(e), e);
  }

  public static ActividadException errorServicio(String nombreServicio, String motivo) {
    return new ActividadException("Servicio " + nombreServicio, motivo, null);
  }

  /**
   * Error de una actividad sobre la BD ("BD X. motivo").
   */
  public static ActividadException errorBd(String nombreBd, Exception e) {
    return new ActividadException("BD " + nombreBd, clasificarMotivo(e), e);
  }

  /**
   * Recorre la cadena de causas: TimeOut, disponibilidad, datos no encontrados u otro error.
   */
  public static String clasificarMotivo(Throwable e) {
    Throwable causa = e;
    while (causa != null) {
      if (causa instanceof SocketTimeoutException || causa instanceof SQLTimeoutException
          || contiene(causa, "timeout") || contiene(causa, "timed out")) {
        return Constantes.MOTIVO_TIMEOUT;
      }
      if (causa instanceof ConnectException || causa instanceof UnknownHostException
          || causa instanceof NoRouteToHostException || causa instanceof SQLRecoverableException
          || causa instanceof SQLNonTransientConnectionException || contiene(causa, "connection refused")) {
        return Constantes.MOTIVO_DISPONIBILIDAD;
      }
      if (contiene(causa, "datos no encontrados")) {
        return Constantes.MOTIVO_NO_ENCONTRADO;
      }
      causa = causa.getCause();
    }
    String detalle = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    return Constantes.MOTIVO_GENERAL + detalle;
  }

  private static boolean contiene(Throwable t, String texto) {
    return t.getMessage() != null && t.getMessage().toLowerCase(Locale.ROOT).contains(texto);
  }
}
