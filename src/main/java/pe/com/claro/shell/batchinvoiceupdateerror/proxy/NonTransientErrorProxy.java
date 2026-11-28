package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;

public interface NonTransientErrorProxy {

  /**
   * Actividad 9: POST /api/v1/nonTransientError.
   * Registra en FACEL.NONTRANSIENTERROR el error no transitorio de la solicitud.
   * El servicio es idempotente por EPDREQUESTID (no crea mas de un registro).
   */
  void registrarErrorNoTransitorio(String msjTrx, String executionId, String userKey, long epdRequestId)
      throws ActividadException;
}
