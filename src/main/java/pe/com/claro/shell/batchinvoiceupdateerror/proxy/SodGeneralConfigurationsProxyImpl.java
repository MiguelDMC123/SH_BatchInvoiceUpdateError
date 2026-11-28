package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;
import pe.com.claro.shell.batchinvoiceupdateerror.util.Constantes;
import pe.com.claro.shell.batchinvoiceupdateerror.util.PropertiesExterno;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilError;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilHttp;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilJson;

@Service
public class SodGeneralConfigurationsProxyImpl implements SodGeneralConfigurationsProxy {

  private static final Logger logger = Logger.getLogger(SodGeneralConfigurationsProxyImpl.class);

  private static final String OPERACION = "configurations";

  @Autowired
  private PropertiesExterno prop;

  @Autowired
  private UtilHttp utilHttp;

  @Override
  public Map<String, String> obtenerConfiguraciones(String msjTrx, String executionId, String userKey)
      throws ActividadException {
    long tiempoInicio = System.currentTimeMillis();
    String traza = msjTrx + String.format(Constantes.TRAZA, this.getClass().getSimpleName(), OPERACION);
    logger.info(traza + "[INICIO] - PROXY: [" + OPERACION + "]");
    try {
      String url = construirUrl();
      String respuesta = utilHttp.ejecutar(traza, Constantes.METODO_GET, url, null,
          construirHeaders(executionId),
          Integer.parseInt(prop.wsSodGeneralConfigurationsMaxConnectionTimeout.trim()),
          Integer.parseInt(prop.wsSodGeneralConfigurationsMaxRequestTimeout.trim()));

      Map<String, String> configuraciones = parsearRespuesta(traza, respuesta);
      logger.info(traza + "Configuraciones activas obtenidas: " + configuraciones.keySet());
      return configuraciones;
    } catch (Exception e) {
      throw UtilError.errorServicio(Constantes.SERVICIO_SOD_GENERAL_CONFIGURATIONS, e);
    } finally {
      logger.info(traza + "Tiempo total: [" + (System.currentTimeMillis() - tiempoInicio) + " ms]");
      logger.info(traza + "[FIN] - PROXY: [" + OPERACION + "]");
    }
  }

  // Solo configGroup como query param (segun curl/Postman); se descarta cualquier query previa
  private String construirUrl() throws UnsupportedEncodingException {
    String url = prop.wsSodGeneralConfigurationsUrl.trim();
    int idx = url.indexOf('?');
    if (idx >= 0) {
      url = url.substring(0, idx);
    }
    return url + "?configGroup=" + URLEncoder.encode(prop.CONFIG_GROUP.trim(), "UTF-8");
  }

  private Map<String, String> construirHeaders(String executionId) {
    String traceId = UUID.randomUUID().toString().replace("-", "");
    String spanId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    Map<String, String> headers = new LinkedHashMap<String, String>();
    headers.put("traceparent", "00-" + traceId + "-" + spanId + "-01");
    headers.put(Constantes.HEADER_APP_ID, prop.headerAppId.trim());
    headers.put(Constantes.HEADER_CHANNEL, prop.headerChannel.trim());
    headers.put(Constantes.HEADER_VERSION_ID, prop.headerVersionId.trim());
    headers.put("x-correlation-id", UUID.randomUUID().toString());
    headers.put(Constantes.HEADER_REQUEST_ID, executionId);
    headers.put(Constantes.HEADER_USER_ID, prop.headerUserId.trim());
    return headers;
  }

  /**
   * Respuesta esperada: {"data":[{"configKey":"...","configValue":"{...}"},...]}
   */
  private Map<String, String> parsearRespuesta(String traza, String respuesta) {
    Map<String, String> configuraciones = new HashMap<String, String>();
    if (respuesta == null || respuesta.trim().isEmpty()) {
      return configuraciones;
    }
    List<String> elementos = UtilJson.campoArrayObjetos(respuesta, "data");
    for (String elemento : elementos) {
      String configKey = UtilJson.campoTexto(elemento, "configKey");
      String configValue = UtilJson.campoTexto(elemento, "configValue");
      if (configKey != null && configValue != null) {
        configuraciones.put(configKey, configValue);
      }
    }
    return configuraciones;
  }
}
