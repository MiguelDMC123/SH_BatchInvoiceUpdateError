package pe.com.claro.shell.batchinvoiceupdateerror.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de la ejecucion: CPE procesados, omitidos (candidatos obsoletos) y
 * errores por solicitud. Un error por CPE no detiene el lote (Actividad 6 del diseno).
 */
public class ResultadoProceso {

  private final List<CpeElegible> procesados = new ArrayList<CpeElegible>();
  private final List<CpeElegible> omitidos = new ArrayList<CpeElegible>();
  private final List<String> errores = new ArrayList<String>();

  public List<CpeElegible> getProcesados() {
    return procesados;
  }

  public List<CpeElegible> getOmitidos() {
    return omitidos;
  }

  public List<String> getErrores() {
    return errores;
  }

  public boolean tieneErrores() {
    return !errores.isEmpty();
  }

  /**
   * {"total":N,"procesados":N,"omitidos":N,"errores":N}
   */
  public String toJson() {
    return "{\"total\":" + (procesados.size() + omitidos.size() + errores.size())
        + ",\"procesados\":" + procesados.size()
        + ",\"omitidos\":" + omitidos.size()
        + ",\"errores\":" + errores.size() + "}";
  }
}
