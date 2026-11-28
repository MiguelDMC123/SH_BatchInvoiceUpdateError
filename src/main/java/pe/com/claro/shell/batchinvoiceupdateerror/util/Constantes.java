package pe.com.claro.shell.batchinvoiceupdateerror.util;

/**
 * Constantes para SH_BatchInvoiceUpdateError (RF1.7 - Gestion de solicitudes CPE con error transitorio).
 * Nombres de actividades segun diagrama BPMN "Ejecuta actualizacion de estados CPE".
 */
public class Constantes {

  // Caracteres y separadores
  public final static String ESPACIO = " ";
  public final static String MILISEGUNDOS = "milisegundos";

  // Configuracion Spring
  public final static String CONFIG_PATH = "applicationContext.xml";

  // Mensajes de log (plantillas MessageFormat)
  public static final String INICIO_METODO = "{0} [INICIO] - METODO: [{1}]";
  public static final String FIN_METODO = "{0} [FIN] - METODO: [{1}]";
  public static final String ERROR = "{0} Error: ";
  public static final String TIPO_TOTAL_PROCESO = "{0} Tiempo TOTAL Proceso: [{1} milisegundos]";

  // Mensaje de error estandar: "Error en " + actividad + " - " + detalle + " [" + executionId + "]"
  public static final String MENSAJE_ERROR = "Error en {0} - {1} [{2}]";
  public static final String DETALLE_SERVICIO = "Servicio {0}. {1}";
  public static final String DETALLE_BD = "BD {0}. {1}";

  // Motivos de error
  public static final String MOTIVO_TIMEOUT = "Error de TimeOut";
  public static final String MOTIVO_DISPONIBILIDAD = "Error de disponibilidad";
  public static final String MOTIVO_NO_ENCONTRADO = "Datos no encontrados";
  public static final String MOTIVO_GENERAL = "Error: ";

  // Codigos de salida del proceso
  public static final int EXIT_OK = 0;
  public static final int EXIT_ERROR = 1;

  // Nombre del proceso (se usa en el mensaje de error global)
  public static final String NOMBRE_ACTIVIDAD = "Gestion de solicitudes CPE con error transitorio (RF1.7)";

  // Actividades (nombres segun BPMN)
  public static final String ACTIVIDAD_0 = "0. Obtener autenticacion ms";
  public static final String ACTIVIDAD_1 = "1. Obtener configuracion de notificaciones";
  public static final String ACTIVIDAD_1_1 = "1.1. Obtener autenticacion BaseDatos";
  public static final String ACTIVIDAD_2 = "2. Consultar CPE ERROR_TRANSITORIO vencidos";
  public static final String ACTIVIDAD_3 = "3. Obtener siguiente CPE del lote";
  public static final String ACTIVIDAD_4 = "4. Validar estado, vencimiento y limite de intentos";
  public static final String ACTIVIDAD_5 = "5. Preparar CPE como REGISTRADO";
  public static final String ACTIVIDAD_6 = "6. Registrar historial ERROR_TRANSITORIO a REGISTRADO";
  public static final String ACTIVIDAD_7 = "7. Marcar solicitud ERROR_NO_TRANSITORIO";
  public static final String ACTIVIDAD_8 = "8. Registrar historial ERROR_TRANSITORIO a ERROR_NO_TRANSITORIO";
  public static final String ACTIVIDAD_9 = "9. Registrar error no transitorio sin duplicarlo";
  public static final String ACTIVIDAD_10 = "10. Verificar configuracion RETRY_EXHAUSTED";
  public static final String ACTIVIDAD_11 = "11. Enviar notificacion de reintentos agotados";

  // Estados CPE
  public static final String ESTADO_ERROR_TRANSITORIO = "ERROR_TRANSITORIO";
  public static final String ESTADO_REGISTRADO = "REGISTRADO";
  public static final String ESTADO_ERROR_NO_TRANSITORIO = "ERROR_NO_TRANSITORIO";

  // ConfigKeys (ACT-1: sod-general-configurations)
  public static final String CONFIG_KEY_REMITENTE = "REMITENTE";
  public static final String CONFIG_KEY_DESTINATARIO = "DESTINATARIO";
  public static final String CONFIG_KEY_ASUNTO = "ASUNTO";
  public static final String CONFIG_KEY_MENSAJE = "MENSAJE";
  public static final String CONFIG_KEY_HTMLFLAG = "HTMLFLAG";

  // Placeholders de las plantillas de notificacion (subject/body)
  public static final String PH_SERIES = "{series}";
  public static final String PH_SEQUENTIAL = "{sequential}";
  public static final String PH_ATTEMPT_NUMBER = "{attemptNumber}";
  public static final String PH_MAX_ATTEMPTS = "{maxAttempts}";
  public static final String PH_STATUS = "{status}";
  public static final String PH_ERROR_MESSAGE = "{errorMessage}";

  // Placeholders para mensajes de error tecnico (idt1, idt2, idt3, correo idt3/idt4)
  public static final String PLACEHOLDER_RECURSO = "[RECURSO]";
  public static final String PLACEHOLDER_DETALLE = "[DETALLE]";

  // WS EbsConsultaClavesWS
  public static final String DESENCRIPTAR = "desencriptar";
  public static final String TRAZA = "[%s][%s] ";
  public static final String CODIGO_RESULTADO = "codigoResultado";
  public static final String MENSAJE_RESULTADO = "mensajeResultado";
  public static final String WS_EXITO = "0";

  // Nombres de recursos (se usan en el detalle del error)
  public static final String SERVICIO_CONSULTA_CLAVES = "EbsConsultaClavesWS";
  public static final String SERVICIO_SOD_GENERAL_CONFIGURATIONS = "sod-general-configurations";
  public static final String SERVICIO_SOD_CUSTOMER_BILL_STATUS = "sod-customerBillStatus";
  public static final String SERVICIO_EMISSION_CPEHIST = "emission-cpehist";
  public static final String SERVICIO_NON_TRANSIENT_ERROR = "nonTransientError";
  public static final String SERVICIO_ENVIO_CORREO = "claro-enterprise-enviocorreo";
  public static final String BD_FACEL = "FACEL";

  // HTTP
  public static final String METODO_GET = "GET";
  public static final String METODO_PATCH = "PATCH";
  public static final String METODO_POST = "POST";
  public static final int HTTP_OK_MIN = 200;
  public static final int HTTP_OK_MAX = 299;

  // Headers REST (datamapping ACT-5/6/7/8/9)
  public static final String HEADER_VERSION_ID = "x-client-version-id";
  public static final String HEADER_APP_ID = "x-app-id";
  public static final String HEADER_CHANNEL = "x-channel";
  public static final String HEADER_REQUEST_ID = "x-request-id";
  public static final String HEADER_USER_ID = "x-user-id";
  public static final String HEADER_USER_KEY = "user_key";

  // Headers envio de correo (datamapping ACT-11)
  public static final String HEADER_ID_TRANSACCION = "idTransaccion";
  public static final String HEADER_CODIGO_APLICACION = "codigoAplicacion";
  public static final String HEADER_IP_APLICACION = "ipAplicacion";
  public static final String HEADER_USR_APLICACION = "usrAplicacion";
}
