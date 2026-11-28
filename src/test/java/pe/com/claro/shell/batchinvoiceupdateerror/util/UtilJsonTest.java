package pe.com.claro.shell.batchinvoiceupdateerror.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.Test;

public class UtilJsonTest {

  @Test
  public void extraeCampoTexto() {
    String json = "{\"subject\":\"[FACTURACION] Reintento F001-123\",\"body\":\"<p>hola</p>\"}";
    assertThat(UtilJson.campoTexto(json, "subject")).isEqualTo("[FACTURACION] Reintento F001-123");
    assertThat(UtilJson.campoTexto(json, "body")).isEqualTo("<p>hola</p>");
    assertThat(UtilJson.campoTexto(json, "inexistente")).isNull();
  }

  @Test
  public void extraeCamposNumericosYBooleanos() {
    String json = "{\"maxAttempts\":5,\"initialDelayMinutes\":10,\"enabled\":true,\"htmlflag\":1}";
    assertThat(UtilJson.campoNumerico(json, "maxAttempts")).isEqualTo(5L);
    assertThat(UtilJson.campoNumerico(json, "initialDelayMinutes")).isEqualTo(10L);
    assertThat(UtilJson.campoBooleano(json, "enabled")).isTrue();
    assertThat(UtilJson.campoNumerico(json, "htmlflag")).isEqualTo(1L);
    assertThat(UtilJson.campoBooleano(json, "inexistente")).isNull();
  }

  @Test
  public void extraeArrayDeTextos() {
    String json = "{\"to\":[\"a@x.com\",\"b@y.com\"],\"cc\":[],\"bcc\":null}";
    List<String> to = UtilJson.campoArrayTextos(json, "to");
    assertThat(to).containsExactly("a@x.com", "b@y.com");
    assertThat(UtilJson.campoArrayTextos(json, "cc")).isEmpty();
    assertThat(UtilJson.campoArrayTextos(json, "bcc")).isEmpty();
  }

  @Test
  public void extraeArrayDeObjetosDeRespuestaDeConfiguraciones() {
    String respuesta = "{\"data\":[{\"configKey\":\"RETRY_NOTIFICATION\",\"configValue\":\"{\\\"subject\\\":\\\"s1\\\"}\"},"
        + "{\"configKey\":\"SOVOS_RETRY_POLICY\",\"configValue\":\"{\\\"enabled\\\":true}\"}]}";
    List<String> elementos = UtilJson.campoArrayObjetos(respuesta, "data");
    assertThat(elementos).hasSize(2);
    assertThat(UtilJson.campoTexto(elementos.get(0), "configKey")).isEqualTo("RETRY_NOTIFICATION");
    assertThat(UtilJson.campoTexto(elementos.get(0), "configValue")).isEqualTo("{\"subject\":\"s1\"}");
    assertThat(UtilJson.campoTexto(elementos.get(1), "configKey")).isEqualTo("SOVOS_RETRY_POLICY");
  }

  @Test
  public void extraeObjetoAnidado() {
    String json = "{\"retryDelaysMinutesByAttempt\":{\"1\":5,\"2\":10},\"maxAttempts\":5}";
    String anidado = UtilJson.campoObjeto(json, "retryDelaysMinutesByAttempt");
    assertThat(anidado).isNotNull();
    assertThat(UtilJson.campoNumerico(anidado, "2")).isEqualTo(10L);
  }

  @Test
  public void respetaCadenasConLlavesInternas() {
    String json = "{\"body\":\"texto con } llave y [ corchete\",\"maxAttempts\":5}";
    assertThat(UtilJson.campoTexto(json, "body")).isEqualTo("texto con } llave y [ corchete");
    assertThat(UtilJson.campoNumerico(json, "maxAttempts")).isEqualTo(5L);
  }

  @Test
  public void escapaYDesescapaValores() {
    String escapado = UtilJson.escaparJson("linea1\nlinea2 \"comillas\" \\ diagonal");
    assertThat(escapado).doesNotContain("\n");
    String json = "{\"mensaje\":\"" + escapado + "\"}";
    assertThat(UtilJson.campoTexto(json, "mensaje")).isEqualTo("linea1\nlinea2 \"comillas\" \\ diagonal");
  }

  @Test
  public void jsonNuloOVacioRetornaNull() {
    assertThat(UtilJson.campoTexto(null, "subject")).isNull();
    assertThat(UtilJson.campoTexto("   ", "subject")).isNull();
    assertThat(UtilJson.campoNumerico("no json", "maxAttempts")).isNull();
  }
}
