package pe.com.claro.shell.batchinvoiceupdateerror.exception;

/**
 * Error de una actividad con el recurso involucrado ("Servicio Y", "BD Z") y el motivo.
 */
public class ActividadException extends Exception {

  private static final long serialVersionUID = 1L;

  private final String recurso;
  private final String motivo;

  public ActividadException(String recurso, String motivo, Throwable causa) {
    super(recurso + ". " + motivo, causa);
    this.recurso = recurso;
    this.motivo = motivo;
  }

  public String getRecurso() {
    return recurso;
  }

  public String getMotivo() {
    return motivo;
  }

  /**
   * [DetalleError]: "Servicio/BD Nombre. Motivo"
   */
  public String getDetalle() {
    return getMessage();
  }
}
