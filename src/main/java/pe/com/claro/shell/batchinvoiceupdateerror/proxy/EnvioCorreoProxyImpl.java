package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.com.claro.shell.batchinvoiceupdateerror.bean.ConfiguracionNotificacion;
import pe.com.claro.shell.batchinvoiceupdateerror.util.Constantes;
import pe.com.claro.shell.batchinvoiceupdateerror.util.PropertiesExterno;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilHttp;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilJson;

@Service
public class EnvioCorreoProxyImpl implements EnvioCorreoProxy {

  private static final Logger logger = Logger.getLogger(EnvioCorreoProxyImpl.class);

  private static final String OPERACION = "enviarCorreo";

  @Autowired
  private PropertiesExterno prop;

  @Autowired
  private UtilHttp utilHttp;

  @Override
  public boolean enviarCorreo(String msjTrx, String executionId, ConfiguracionNotificacion configuracion,
      String asunto, String mensaje) {
    long tiempoInicio = System.currentTimeMillis();
    String traza = msjTrx + String.format(Constantes.TRAZA, this.getClass().getSimpleName(), OPERACION);
    logger.info(traza + "[INICIO] - PROXY: [" + OPERACION + "] destinatarios: " + configuracion.getTo());
    try {
      String cuerpo = "{\"remitente\":\"" + UtilJson.escaparJson(configuracion.getRemitente()) + "\""
          + ",\"destinatario\":\"" + UtilJson.escaparJson(unir(configuracion.getTo())) + "\""
          + ",\"asunto\":\"" + UtilJson.escaparJson(asunto) + "\""
          + ",\"mensaje\":\"" + UtilJson.escaparJson(mensaje) + "\""
          + ",\"htmlFlag\":\"" + (configuracion.getHtmlflag() != null ? configuracion.getHtmlflag() : 1) + "\"}";
      String respuesta = utilHttp.ejecutar(traza, Constantes.METODO_POST, prop.wsEnvioCorreoUrl, cuerpo,
          headersCorreo(executionId),
          Integer.parseInt(prop.wsEnvioCorreoMaxConnectionTimeout.trim()),
          Integer.parseInt(prop.wsEnvioCorreoMaxRequestTimeout.trim()));
      return evaluarRespuesta(traza, respuesta);
    } catch (Exception e) {
      // Datamapping ACT-11: timeout -> correo idt3; disponibilidad -> correo idt4; continuar el proceso.
      logIdtCorreo(traza, e);
      return false;
    } finally {
      logger.info(traza + "Tiempo total: [" + (System.currentTimeMillis() - tiempoInicio) + " ms]");
      logger.info(traza + "[FIN] - PROXY: [" + OPERACION + "]");
    }
  }

  private boolean evaluarRespuesta(String traza, String respuesta) {
    String codigoRespuesta = UtilJson.campoTexto(respuesta, "codigoRespuesta");
    String mensajeRespuesta = UtilJson.campoTexto(respuesta, "mensajeRespuesta");
    if (codigoRespuesta == null) {
      logger.error(traza + "Respuesta del correo sin codigoRespuesta: [" + respuesta + "]");
      return false;
    }
    // Datamapping ACT-11: codigoRespuesta 0 o 1 -> continuar con el flujo.
    if ("0".equals(codigoRespuesta) || "1".equals(codigoRespuesta)) {
      logger.info(traza + "Correo aceptado por el servicio. codigoRespuesta: [" + codigoRespuesta + "]");
      return true;
    }
    logger.error(traza + " [" + codigoRespuesta + "] " + (mensajeRespuesta != null ? mensajeRespuesta : ""));
    return false;
  }

  private void logIdtCorreo(String traza, Throwable e) {
    String motivo = pe.com.claro.shell.batchinvoiceupdateerror.util.UtilError.clasificarMotivo(e);
    if (Constantes.MOTIVO_TIMEOUT.equals(motivo)) {
      String detalle = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
      String mensaje = prop.correoIdt3Mensaje.replace(Constantes.PLACEHOLDER_DETALLE, detalle);
      logger.error(traza + " [" + prop.correoIdt3Codigo + "] " + mensaje, e);
    } else if (Constantes.MOTIVO_DISPONIBILIDAD.equals(motivo)) {
      String mensaje = prop.correoIdt4Mensaje.replace(Constantes.PLACEHOLDER_RECURSO, prop.wsEnvioCorreoUrl);
      logger.error(traza + " [" + prop.correoIdt4Codigo + "] " + mensaje, e);
    } else {
      String detalle = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
      logger.error(traza + " [" + prop.correoIdt3Codigo + "] "
          + prop.correoIdt3Mensaje.replace(Constantes.PLACEHOLDER_DETALLE, detalle), e);
    }
  }

  /**
   * Headers del envio de correo segun datamapping ACT-11.
   */
  private Map<String, String> headersCorreo(String executionId) {
    Map<String, String> headers = new LinkedHashMap<String, String>();
    headers.put(Constantes.HEADER_ID_TRANSACCION, executionId);
    headers.put(Constantes.HEADER_CODIGO_APLICACION, prop.wsEnvioCorreoCodigoAplicacion);
    headers.put(Constantes.HEADER_IP_APLICACION, prop.wsEnvioCorreoIpAplicacion);
    headers.put(Constantes.HEADER_USR_APLICACION, prop.wsEnvioCorreoUsrAplicacion);
    return headers;
  }

  private String unir(java.util.List<String> destinatarios) {
    StringBuilder sb = new StringBuilder();
    for (String destinatario : destinatarios) {
      if (sb.length() > 0) {
        sb.append(",");
      }
      sb.append(destinatario);
    }
    return sb.toString();
  }
}
