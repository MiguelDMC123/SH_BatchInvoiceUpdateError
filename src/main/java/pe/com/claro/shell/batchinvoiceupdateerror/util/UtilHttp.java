package pe.com.claro.shell.batchinvoiceupdateerror.util;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Cliente HTTP compartido por los proxies REST. Timeouts configurables por servicio
 * y cierre seguro de recursos (patron canonico de DocumentBillingWSServiceImpl).
 *
 * Nota: HttpURLConnection (Java 8) no acepta el metodo PATCH de fabrica; el
 * inicializador estatico lo habilita via reflexion (tecnica estandar en Java 8).
 */
@Component
public class UtilHttp {

  private static final Logger logger = Logger.getLogger(UtilHttp.class);

  @Autowired
  private PropertiesExterno prop;

  private static final String METODO_PATCH_HABILITADO = "PATCH";

  static {
    try {
      Field campoMetodos = HttpURLConnection.class.getDeclaredField("methods");
      campoMetodos.setAccessible(true);
      Field campoModificadores = Field.class.getDeclaredField("modifiers");
      campoModificadores.setAccessible(true);
      campoModificadores.setInt(campoMetodos, campoMetodos.getModifiers() & ~Modifier.FINAL);
      String[] metodos = (String[]) campoMetodos.get(null);
      String[] metodosConPatch = new String[metodos.length + 1];
      System.arraycopy(metodos, 0, metodosConPatch, 0, metodos.length);
      metodosConPatch[metodos.length] = METODO_PATCH_HABILITADO;
      campoMetodos.set(null, metodosConPatch);
    } catch (Exception e) {
      logger.warn("No se pudo habilitar el metodo PATCH en HttpURLConnection: " + e.getMessage());
    }
  }

  /**
   * Ejecuta una llamada HTTP con cuerpo JSON. Retorna el cuerpo de la respuesta.
   * Lanza Exception si el codigo HTTP esta fuera del rango 2xx.
   */
  public String ejecutar(String trazabilidad, String metodo, String url, String cuerpo,
      Map<String, String> headers, int timeoutConexionMs, int timeoutLecturaMs) throws Exception {
    HttpURLConnection conexion = (HttpURLConnection) new URL(url).openConnection();
    try {
      conexion.setRequestMethod(metodo);
      conexion.setConnectTimeout(timeoutConexionMs);
      conexion.setReadTimeout(timeoutLecturaMs);
      conexion.setDoOutput(cuerpo != null);
      conexion.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
      conexion.setRequestProperty("Accept", "application/json");
      for (Map.Entry<String, String> header : headers.entrySet()) {
        conexion.setRequestProperty(header.getKey(), header.getValue());
      }
      if (cuerpo != null) {
        OutputStream salida = conexion.getOutputStream();
        try {
          salida.write(cuerpo.getBytes("UTF-8"));
        } finally {
          salida.close();
        }
      }
      logger.info(trazabilidad + "Request " + metodo + " " + url + " headers: " + headersEnmascarados(headers));
      logger.info(trazabilidad + "Request body: [" + (cuerpo != null ? cuerpo : "") + "]");
      int http = conexion.getResponseCode();
      InputStream entrada = http >= 400 ? conexion.getErrorStream() : conexion.getInputStream();
      String respuesta = leer(entrada);
      logger.info(trazabilidad + "Response HTTP -> codigo: [" + http + "]");
      logger.info(trazabilidad + "Response body: [" + respuesta + "]");
      if (http < Constantes.HTTP_OK_MIN || http > Constantes.HTTP_OK_MAX) {
        throw new Exception("HTTP " + http + ": " + respuesta);
      }
      return respuesta;
    } finally {
      conexion.disconnect();
    }
  }

  /**
   * Headers estandar de los servicios REST segun datamapping (ACT-1/5/6/7/8/9):
   * x-client-version-id, x-app-id, x-channel, x-request-id (= executionId), x-user-id y user_key.
   */
  public Map<String, String> headersEstandar(String executionId, String userKey) {
    Map<String, String> headers = new LinkedHashMap<String, String>();
    headers.put(Constantes.HEADER_VERSION_ID, prop.headerVersionId);
    headers.put(Constantes.HEADER_APP_ID, prop.headerAppId);
    headers.put(Constantes.HEADER_CHANNEL, prop.headerChannel);
    headers.put(Constantes.HEADER_REQUEST_ID, executionId);
    headers.put(Constantes.HEADER_USER_ID, prop.headerUserId);
    headers.put(Constantes.HEADER_USER_KEY, userKey);
    return headers;
  }

  private Map<String, String> headersEnmascarados(Map<String, String> headers) {
    Map<String, String> copia = new LinkedHashMap<String, String>(headers);
    if (copia.containsKey(Constantes.HEADER_USER_KEY)) {
      copia.put(Constantes.HEADER_USER_KEY, "****");
    }
    return copia;
  }

  private String leer(InputStream entrada) throws Exception {
    if (entrada == null) {
      return "";
    }
    try {
      ByteArrayOutputStream bos = new ByteArrayOutputStream();
      byte[] buffer = new byte[4096];
      int n;
      while ((n = entrada.read(buffer)) != -1) {
        bos.write(buffer, 0, n);
      }
      return bos.toString("UTF-8");
    } finally {
      entrada.close();
    }
  }
}
