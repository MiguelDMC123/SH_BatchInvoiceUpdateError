package pe.com.claro.shell.batchinvoiceupdateerror.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser JSON minimal para las estructuras planas conocidas de este proceso
 * (configuraciones GENERALCONFIGURATION, politica SOVOS_RETRY_POLICY y
 * respuestas de los servicios REST). Sin dependencias externas, al estilo de
 * UtilArchivo.escaparJson del patron canonico.
 */
public class UtilJson {

  private UtilJson() {
  }

  private static final Pattern PATRON_CAMPO_TEXTO =
      Pattern.compile("\"" + "%s" + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

  private static final Pattern PATRON_CAMPO_NUMERICO = Pattern.compile("\"%s\"\\s*:\\s*(-?\\d+)");

  private static final Pattern PATRON_CAMPO_BOOLEANO = Pattern.compile("\"%s\"\\s*:\\s*(true|false)");

  /**
   * Valor de un campo String de un objeto JSON plano. Retorna null si no existe.
   * Deshace los escapes basicos (\", \\, \n, \r, \t).
   */
  public static String campoTexto(String json, String nombre) {
    if (json == null) {
      return null;
    }
    Matcher matcher = Pattern.compile(String.format(PATRON_CAMPO_TEXTO.pattern(), Pattern.quote(nombre))).matcher(json);
    if (!matcher.find()) {
      return null;
    }
    return desescapar(matcher.group(1));
  }

  /**
   * Valor de un campo numerico como Long. Retorna null si no existe.
   */
  public static Long campoNumerico(String json, String nombre) {
    if (json == null) {
      return null;
    }
    Matcher matcher = Pattern.compile(String.format(PATRON_CAMPO_NUMERICO.pattern(), Pattern.quote(nombre))).matcher(json);
    if (!matcher.find()) {
      return null;
    }
    return Long.valueOf(matcher.group(1));
  }

  /**
   * Valor de un campo booleano. Retorna null si no existe.
   */
  public static Boolean campoBooleano(String json, String nombre) {
    if (json == null) {
      return null;
    }
    Matcher matcher = Pattern.compile(String.format(PATRON_CAMPO_BOOLEANO.pattern(), Pattern.quote(nombre))).matcher(json);
    if (!matcher.find()) {
      return null;
    }
    return Boolean.valueOf(matcher.group(1));
  }

  /**
   * Elementos String de un array JSON de textos: "to": ["a@x.com","b@y.com"].
   * Retorna lista vacia si el campo no existe o es null.
   */
  public static List<String> campoArrayTextos(String json, String nombre) {
    List<String> valores = new ArrayList<String>();
    String contenido = extraerContenido(json, nombre, '[', ']');
    if (contenido == null) {
      return valores;
    }
    Matcher matcher = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(contenido);
    while (matcher.find()) {
      valores.add(desescapar(matcher.group(1)));
    }
    return valores;
  }

  /**
   * Elementos de un array JSON de objetos: "data": [ {...}, {...} ].
   * Retorna lista vacia si el campo no existe. Cada elemento es el texto del objeto (sin llaves).
   */
  public static List<String> campoArrayObjetos(String json, String nombre) {
    List<String> elementos = new ArrayList<String>();
    String contenido = extraerContenido(json, nombre, '[', ']');
    if (contenido == null) {
      return elementos;
    }
    int profundidad = 0;
    int inicioObjeto = -1;
    boolean enCadena = false;
    for (int i = 0; i < contenido.length(); i++) {
      char c = contenido.charAt(i);
      if (enCadena) {
        if (c == '\\') {
          i++;
        } else if (c == '"') {
          enCadena = false;
        }
        continue;
      }
      if (c == '"') {
        enCadena = true;
      } else if (c == '{') {
        if (profundidad == 0) {
          inicioObjeto = i + 1;
        }
        profundidad++;
      } else if (c == '}') {
        profundidad--;
        if (profundidad == 0 && inicioObjeto >= 0) {
          elementos.add(contenido.substring(inicioObjeto, i));
          inicioObjeto = -1;
        }
      }
    }
    return elementos;
  }

  /**
   * Texto de un campo objeto (JSON anidado): "retryDelaysMinutesByAttempt": {...}.
   * Retorna null si no existe.
   */
  public static String campoObjeto(String json, String nombre) {
    return extraerContenido(json, nombre, '{', '}');
  }

  /**
   * Escapa un texto para incluirlo como valor JSON (patron canonico).
   */
  public static String escaparJson(String valor) {
    if (valor == null) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (char c : valor.toCharArray()) {
      switch (c) {
        case '"':
          sb.append("\\\"");
          break;
        case '\\':
          sb.append("\\\\");
          break;
        case '\n':
          sb.append("\\n");
          break;
        case '\r':
          sb.append("\\r");
          break;
        case '\t':
          sb.append("\\t");
          break;
        default:
          if (c < 0x20) {
            sb.append(String.format("\\u%04x", (int) c));
          } else {
            sb.append(c);
          }
      }
    }
    return sb.toString();
  }

  /**
   * Extrae el contenido (sin delimitadores) del valor de un campo, balanceando
   * el delimitador indicado. Retorna null si el campo no existe o es null.
   */
  private static String extraerContenido(String json, String nombre, char apertura, char cierre) {
    if (json == null) {
      return null;
    }
    Matcher localizador = Pattern.compile(
        "\"" + Pattern.quote(nombre) + "\"\\s*:\\s*(null)").matcher(json);
    if (localizador.find()) {
      return null;
    }
    Matcher inicio = Pattern.compile(
        "\"" + Pattern.quote(nombre) + "\"\\s*:\\s*\\" + apertura).matcher(json);
    if (!inicio.find()) {
      return null;
    }
    int desde = inicio.end();
    int profundidad = 1;
    boolean enCadena = false;
    for (int i = desde; i < json.length(); i++) {
      char c = json.charAt(i);
      if (enCadena) {
        if (c == '\\') {
          i++;
        } else if (c == '"') {
          enCadena = false;
        }
        continue;
      }
      if (c == '"') {
        enCadena = true;
      } else if (c == apertura) {
        profundidad++;
      } else if (c == cierre) {
        profundidad--;
        if (profundidad == 0) {
          return json.substring(desde, i);
        }
      }
    }
    return null;
  }

  private static String desescapar(String valor) {
    return valor.replace("\\\\", "\\").replace("\\\"", "\"")
        .replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t");
  }
}
