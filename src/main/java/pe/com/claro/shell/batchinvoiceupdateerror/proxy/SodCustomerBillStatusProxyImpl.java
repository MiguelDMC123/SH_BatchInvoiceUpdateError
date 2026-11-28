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
public class SodCustomerBillStatusProxyImpl implements SodCustomerBillStatusProxy {

  private static final Logger logger = Logger.getLogger(SodCustomerBillStatusProxyImpl.class);

  private static final String OPERACION = "sod-customerBillStatus";

  @Autowired
  private PropertiesExterno prop;

  @Autowired
  private UtilHttp utilHttp;

  @Override
  public void actualizarEstado(String msjTrx, String executionId, String userKey, long epdRequestId,
      String epdQueryStatusId) throws ActividadException {
    long tiempoInicio = System.currentTimeMillis();
    String traza = msjTrx + String.format(Constantes.TRAZA, this.getClass().getSimpleName(), OPERACION);
    logger.info(traza + "[INICIO] - PROXY: [" + OPERACION + "] epdRequestId=" + epdRequestId
        + ", epdQueryStatusId=" + epdQueryStatusId);
    try {
      String cuerpo = "{\"id\":" + epdRequestId
          + ",\"epdQueryStatusId\":" + epdQueryStatusId
          + ",\"lastModifiedUser\":\"" + UtilJson.escaparJson(prop.USUARIO_PROCESO) + "\"}";
      utilHttp.ejecutar(traza, Constantes.METODO_PATCH, prop.wsSodCustomerBillStatusUrl, cuerpo,
          utilHttp.headersEstandar(executionId, userKey),
          Integer.parseInt(prop.wsSodCustomerBillStatusMaxConnectionTimeout.trim()),
          Integer.parseInt(prop.wsSodCustomerBillStatusMaxRequestTimeout.trim()));
    } catch (Exception e) {
      throw UtilError.errorServicio(Constantes.SERVICIO_SOD_CUSTOMER_BILL_STATUS, e);
    } finally {
      logger.info(traza + "Tiempo total: [" + (System.currentTimeMillis() - tiempoInicio) + " ms]");
      logger.info(traza + "[FIN] - PROXY: [" + OPERACION + "]");
    }
  }
}
