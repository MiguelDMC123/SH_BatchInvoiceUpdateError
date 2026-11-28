package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import java.util.Map;

import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;

public interface SodGeneralConfigurationsProxy {

  /**
   * Actividad 1: GET /api/v1/sod-general-configurations/configurations?configGroup=...
   * Retorna un mapa CONFIGKEY -> CONFIGVALUE con las configuraciones activas del grupo.
   */
  Map<String, String> obtenerConfiguraciones(String msjTrx, String executionId, String userKey)
      throws ActividadException;
}
