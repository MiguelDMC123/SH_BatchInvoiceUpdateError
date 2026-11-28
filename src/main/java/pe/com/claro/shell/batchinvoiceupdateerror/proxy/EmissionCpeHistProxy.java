package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;

public interface EmissionCpeHistProxy {

  /**
   * Actividades 6 y 8: POST /api/v1/emisioneshist.
   * Registra en FCTR_CST_HIST.EPDREQUESTHIST el snapshot y la transicion de estado
   * de la solicitud (id = EPDREQUEST.ID).
   */
  void registrarHistorial(String msjTrx, String executionId, String userKey, long epdRequestId)
      throws ActividadException;
}
