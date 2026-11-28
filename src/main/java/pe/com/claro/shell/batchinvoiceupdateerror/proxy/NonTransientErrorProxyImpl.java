package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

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
public class NonTransientErrorProxyImpl implements NonTransientErrorProxy {

  private static final Logger logger = Logger.getLogger(NonTransientErrorProxyImpl.class);

  private static final String OPERACION = "nonTransientError";

  @Autowired
  private PropertiesExterno prop;

  @Autowired
  private UtilHttp utilHttp;

  @Override
  public void registrarErrorNoTransitorio(String msjTrx, String executionId, String userKey,
      long epdRequestId) throws ActividadException {
    long tiempoInicio = System.currentTimeMillis();
    String traza = msjTrx + String.format(Constantes.TRAZA, this.getClass().getSimpleName(), OPERACION);
    logger.info(traza + "[INICIO] - PROXY: [" + OPERACION + "] epdRequestId=" + epdRequestId);
    try {
      String cuerpo = "{\"epdRequestId\":" + epdRequestId
          + ",\"messagePayload\":\"" + UtilJson.escaparJson(prop.MENSAJE_ERROR_AGOTADO) + "\""
          + ",\"creationUser\":\"" + UtilJson.escaparJson(prop.USUARIO_PROCESO) + "\"}";
      utilHttp.ejecutar(traza, Constantes.METODO_POST, prop.wsNonTransientErrorUrl, cuerpo,
          utilHttp.headersEstandar(executionId, userKey),
          Integer.parseInt(prop.wsNonTransientErrorMaxConnectionTimeout.trim()),
          Integer.parseInt(prop.wsNonTransientErrorMaxRequestTimeout.trim()));
    } catch (Exception e) {
      throw UtilError.errorServicio(Constantes.SERVICIO_NON_TRANSIENT_ERROR, e);
    } finally {
      logger.info(traza + "Tiempo total: [" + (System.currentTimeMillis() - tiempoInicio) + " ms]");
      logger.info(traza + "[FIN] - PROXY: [" + OPERACION + "]");
    }
  }
}
