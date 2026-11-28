package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;

public interface SodCustomerBillStatusProxy {

  /**
   * Actividades 5 y 7: PATCH /api/v1/sod-customerBillStatus.
   * Actualiza EPDQUERYSTATUSID (estado destino), LASTMODIFIEDUSER y LASTMODIFIEDDATE
   * de la solicitud identificada por su ID. No modifica ATTEMPTNUMBER ni la trama.
   */
  void actualizarEstado(String msjTrx, String executionId, String userKey, long epdRequestId,
      String epdQueryStatusId) throws ActividadException;
}
