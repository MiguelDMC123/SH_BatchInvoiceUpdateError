package pe.com.claro.shell.batchinvoiceupdateerror.bean;

/**
 * Politica de reenvio SOVOS. No se lee de configuracion: usa los valores por defecto del
 * datamapping (maxAttempts=5, initialDelayMinutes=10). El limite de reintentos NO se obtiene
 * de la tabla RETRYDELAY.
 */
public class PoliticaReintento {

  private final boolean enabled;
  private final String provider;
  private final long maxAttempts;
  private final long initialDelayMinutes;

  private PoliticaReintento(boolean enabled, String provider, long maxAttempts, long initialDelayMinutes) {
    this.enabled = enabled;
    this.provider = provider;
    this.maxAttempts = maxAttempts;
    this.initialDelayMinutes = initialDelayMinutes;
  }

  public static PoliticaReintento porDefecto() {
    return new PoliticaReintento(true, "SOVOS", 5L, 10L);
  }

  public boolean isEnabled() {
    return enabled;
  }

  public String getProvider() {
    return provider;
  }

  public long getMaxAttempts() {
    return maxAttempts;
  }

  public long getInitialDelayMinutes() {
    return initialDelayMinutes;
  }
}
