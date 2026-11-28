package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;
import pe.com.claro.shell.batchinvoiceupdateerror.util.Constantes;
import pe.com.claro.shell.batchinvoiceupdateerror.util.PropertiesExterno;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilError;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilHttp;

@Service
public class EmissionCpeHistProxyImpl implements EmissionCpeHistProxy {

  private static final Logger logger = Logger.getLogger(EmissionCpeHistProxyImpl.class);

  private static final String OPERACION = "emisioneshist";

  @Autowired
  private PropertiesExterno prop;

  @Autowired
  private UtilHttp utilHttp;

  @Override
  public void registrarHistorial(String msjTrx, String executionId, String userKey, long epdRequestId)
      throws ActividadException {
    long tiempoInicio = System.currentTimeMillis();
    String traza = msjTrx + String.format(Constantes.TRAZA, this.getClass().getSimpleName(), OPERACION);
    logger.info(traza + "[INICIO] - PROXY: [" + OPERACION + "] epdRequestId=" + epdRequestId);
    try {
      String cuerpo = "{\"id\":" + epdRequestId + "}";
      utilHttp.ejecutar(traza, Constantes.METODO_POST, prop.wsEmissionCpeHistUrl, cuerpo,
          utilHttp.headersEstandar(executionId, userKey),
          Integer.parseInt(prop.wsEmissionCpeHistMaxConnectionTimeout.trim()),
          Integer.parseInt(prop.wsEmissionCpeHistMaxRequestTimeout.trim()));
    } catch (Exception e) {
      throw UtilError.errorServicio(Constantes.SERVICIO_EMISSION_CPEHIST, e);
    } finally {
      logger.info(traza + "Tiempo total: [" + (System.currentTimeMillis() - tiempoInicio) + " ms]");
      logger.info(traza + "[FIN] - PROXY: [" + OPERACION + "]");
    }
  }
}
