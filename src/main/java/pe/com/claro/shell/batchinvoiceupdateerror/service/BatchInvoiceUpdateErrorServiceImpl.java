package pe.com.claro.shell.batchinvoiceupdateerror.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.stereotype.Service;

import pe.com.claro.eai.ebs.operaciones.consultaclaves.DesencriptarRequest;
import pe.com.claro.eai.ebs.operaciones.consultaclaves.DesencriptarResponse;
import pe.com.claro.shell.batchinvoiceupdateerror.bean.CpeElegible;
import pe.com.claro.shell.batchinvoiceupdateerror.bean.ConfiguracionNotificacion;
import pe.com.claro.shell.batchinvoiceupdateerror.bean.PoliticaReintento;
import pe.com.claro.shell.batchinvoiceupdateerror.bean.ResultadoProceso;
import pe.com.claro.shell.batchinvoiceupdateerror.dao.BatchInvoiceUpdateErrorDao;
import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;
import pe.com.claro.shell.batchinvoiceupdateerror.exception.BaseException;
import pe.com.claro.shell.batchinvoiceupdateerror.exception.WSException;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.EbsConsultaClavesWSService;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.EmissionCpeHistProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.EnvioCorreoProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.NonTransientErrorProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.SodCustomerBillStatusProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.SodGeneralConfigurationsProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.util.Constantes;
import pe.com.claro.shell.batchinvoiceupdateerror.util.PropertiesExterno;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilError;
import pe.com.claro.shell.batchinvoiceupdateerror.util.UtilJson;

@Service
public class BatchInvoiceUpdateErrorServiceImpl implements BatchInvoiceUpdateErrorService {

  private final Logger logger = Logger.getLogger(BatchInvoiceUpdateErrorServiceImpl.class);

  @Autowired
  private PropertiesExterno prop;

  @Autowired
  private EbsConsultaClavesWSService ebsConsultaClavesWSService;

  @Autowired
  private SodGeneralConfigurationsProxy sodGeneralConfigurationsProxy;

  @Autowired
  private SodCustomerBillStatusProxy sodCustomerBillStatusProxy;

  @Autowired
  private EmissionCpeHistProxy emissionCpeHistProxy;

  @Autowired
  private NonTransientErrorProxy nonTransientErrorProxy;

  @Autowired
  private EnvioCorreoProxy envioCorreoProxy;

  @Autowired
  private BatchInvoiceUpdateErrorDao dao;

  @Override
  public ResultadoProceso run(String messageTransaction, String executionId) throws BaseException {
    long tiempoInicio = System.currentTimeMillis();
    String nomMetodoActual = Thread.currentThread().getStackTrace()[1].getMethodName();
    String msjTrx = messageTransaction + "[" + nomMetodoActual + "] ";
    logger.info(MessageFormat.format(Constantes.INICIO_METODO, msjTrx, nomMetodoActual));
    logger.info(msjTrx + "ID Ejecucion: " + executionId);

    ResultadoProceso resultado = new ResultadoProceso();
    try {
      // ACTIVIDAD 0: desencriptar credenciales de aplicacion (user_key para headers REST)
      long inicioActividad0 = System.currentTimeMillis();
      logInicioActividad(msjTrx, Constantes.ACTIVIDAD_0);
      String userKey = desencriptarUserKey(msjTrx, executionId);
      logFinActividad(msjTrx, Constantes.ACTIVIDAD_0, true, inicioActividad0);

      // ACTIVIDAD 1: configuraciones de notificaciones y politica de reenvio SOVOS
      long inicioActividad1 = System.currentTimeMillis();
      logInicioActividad(msjTrx, Constantes.ACTIVIDAD_1);
      Map<String, String> configuraciones = sodGeneralConfigurationsProxy.obtenerConfiguraciones(
          msjTrx, executionId, userKey);
      ConfiguracionNotificacion notifReintento = cargarNotificacion(msjTrx, configuraciones);
      ConfiguracionNotificacion notifAgotado = notifReintento;
      PoliticaReintento politica = PoliticaReintento.porDefecto();
      logger.info(msjTrx + "Politica SOVOS: maxAttempts=" + politica.getMaxAttempts()
          + ", initialDelayMinutes=" + politica.getInitialDelayMinutes());
      logFinActividad(msjTrx, Constantes.ACTIVIDAD_1, true, inicioActividad1);

      // ACTIVIDAD 1.1: desencriptar credenciales BD y consultar candidatos vencidos
      List<CpeElegible> candidatos = consultarCandidatos(msjTrx, executionId, politica);

      // ACTIVIDAD 3: procesar cada CPE de forma independiente
      if (candidatos.isEmpty()) {
        logger.warn(msjTrx + "No hay solicitudes elegibles para reintento. Fin del proceso.");
      } else {
        procesarLote(msjTrx, executionId, userKey, candidatos, politica, notifReintento, notifAgotado, resultado);
      }
      return resultado;
    } catch (WSException e) {
      throw construirError(msjTrx, executionId,
          UtilError.detalleServicio(Constantes.SERVICIO_CONSULTA_CLAVES, e.getMensaje()), e);
    } catch (ActividadException e) {
      throw construirError(msjTrx, executionId, e.getDetalle(), e);
    } finally {
      logger.info(msjTrx + "Tiempo total: " + (System.currentTimeMillis() - tiempoInicio) + " "
          + "milisegundos");
      logger.info(MessageFormat.format(Constantes.FIN_METODO, msjTrx, nomMetodoActual));
    }
  }

  // -------------------------------------------------------
  // Actividades 1.1 y 2: credenciales BD + SELECT de candidatos
  // -------------------------------------------------------
  private List<CpeElegible> consultarCandidatos(String msjTrx, String executionId, PoliticaReintento politica)
      throws ActividadException, WSException {
    long inicioActividad11 = System.currentTimeMillis();
    logInicioActividad(msjTrx, Constantes.ACTIVIDAD_1_1);
    DesencriptarResponse credBd = desencriptarCredenciales(msjTrx, executionId,
        prop.DB_FACEL_USUARIO, prop.DB_FACEL_PASSWORD);
    Connection conn;
    try {
      conn = crearConexionBD(credBd.getUsuarioAplicacion(), credBd.getClave());
    } catch (Exception e) {
      logFinActividad(msjTrx, Constantes.ACTIVIDAD_1_1, false, inicioActividad11);
      throw new ActividadException("BD " + Constantes.BD_FACEL, UtilError.clasificarMotivo(e), e);
    }
    logFinActividad(msjTrx, Constantes.ACTIVIDAD_1_1, true, inicioActividad11);
    List<CpeElegible> candidatos;
    long inicioConsulta = System.currentTimeMillis();
    try {
      // ACTIVIDAD 2: SELECT de CPE ERROR_TRANSITORIO vencidos
      logInicioActividad(msjTrx, Constantes.ACTIVIDAD_2);
      candidatos = dao.consultarCpesVencidos(msjTrx, conn, politica.getInitialDelayMinutes());
      logger.info(msjTrx + "Solicitudes elegibles: " + candidatos.size());
      logFinActividad(msjTrx, Constantes.ACTIVIDAD_2, true, inicioConsulta);
    } catch (SQLException e) {
      logFinActividad(msjTrx, Constantes.ACTIVIDAD_2, false, inicioConsulta);
      throw UtilError.errorBd(Constantes.BD_FACEL, e);
    } finally {
      try {
        conn.close();
      } catch (SQLException e) {
        logger.error(msjTrx + "Error al cerrar conexion BD: " + e.getMessage(), e);
      }
    }
    return candidatos;
  }

  // -------------------------------------------------------
  // Actividad 3: recorrer el lote sin detenerse por errores individuales
  // -------------------------------------------------------
  private void procesarLote(String msjTrx, String executionId, String userKey, List<CpeElegible> candidatos,
      PoliticaReintento politica, ConfiguracionNotificacion notifReintento, ConfiguracionNotificacion notifAgotado,
      ResultadoProceso resultado) {

    int total = candidatos.size();
    int numero = 0;
    for (CpeElegible cpe : candidatos) {
      numero++;
      long inicioActividad3 = System.currentTimeMillis();
      logInicioActividad(msjTrx, Constantes.ACTIVIDAD_3);
      logger.info(msjTrx + "CPE " + numero + "/" + total + ": " + cpe.toJson());
      logFinActividad(msjTrx, Constantes.ACTIVIDAD_3, true, inicioActividad3);
      try {
        // ACTIVIDAD 4: validaciones bajo lock (lock delegado al servicio PATCH)
        long inicioActividad4 = System.currentTimeMillis();
        logInicioActividad(msjTrx, Constantes.ACTIVIDAD_4);
        logger.info(msjTrx + "status=" + cpe.getStatus() + ", totalAttempts="
            + cpe.getTotalAttempts() + ", maxAttempts=" + politica.getMaxAttempts() + " -> "
            + (cpe.getTotalAttempts() < politica.getMaxAttempts() ? "reintento (Actividad 5)"
                : "agotado (Actividad 7)"));
        logFinActividad(msjTrx, Constantes.ACTIVIDAD_4, true, inicioActividad4);
        if (!Constantes.ESTADO_ERROR_TRANSITORIO.equals(cpe.getStatus())) {
          // El estado cambio mientras se adquiria el lock: candidato obsoleto, no es agotamiento.
          logger.warn(msjTrx + "Candidato obsoleto: estado actual ["
              + cpe.getStatus() + "] != " + Constantes.ESTADO_ERROR_TRANSITORIO
              + ". Se omite sin tratarlo como agotamiento. epdRequestId=" + cpe.getEpdRequestId());
          resultado.getOmitidos().add(cpe);
          continue;
        }
        if (cpe.getTotalAttempts() < politica.getMaxAttempts()) {
          // Quedan reintentos disponibles: preparar el relanzamiento
          String error = prepararReintento(msjTrx, executionId, userKey, cpe, politica, notifReintento);
          registrar(resultado, cpe, error);
        } else {
          // Reintentos agotados: marcar ERROR_NO_TRANSITORIO
          String error = marcarAgotado(msjTrx, executionId, userKey, cpe, politica, notifAgotado);
          registrar(resultado, cpe, error);
        }
      } catch (Exception e) {
        // Un error en un CPE no debe detener el procesamiento de los demas.
        String mensaje = UtilError.construirMensaje(Constantes.ACTIVIDAD_3,
            UtilError.clasificarMotivo(e), executionId);
        logger.error(msjTrx + mensaje, e);
        resultado.getErrores().add(mensaje);
      }
    }
    logger.info(msjTrx + "========== RESUMEN LOTE - total: " + total + ", exitosos: " + resultado.getProcesados().size()
        + ", omitidos: " + resultado.getOmitidos().size() + ", con error: " + resultado.getErrores().size()
        + " ==========");
  }

  private void registrar(ResultadoProceso resultado, CpeElegible cpe, String error) {
    if (error == null) {
      resultado.getProcesados().add(cpe);
    } else {
      resultado.getErrores().add(error);
    }
  }

  // -------------------------------------------------------
  // Actividades 5 y 6 + notificacion RETRY_NOTIFICATION (notas del modelo, paso 4)
  // -------------------------------------------------------
  private String prepararReintento(String msjTrx, String executionId, String userKey, CpeElegible cpe,
      PoliticaReintento politica, ConfiguracionNotificacion notifReintento) {

    String actividad = Constantes.ACTIVIDAD_5;
    long inicio = System.currentTimeMillis();
    try {
      // ACTIVIDAD 5: PATCH sod-customerBillStatus -> estado REGISTRADO.
      // No incrementar ATTEMPTNUMBER ni insertar en ATTEMPTNUMBER (lo hace batch_invoiceResend).
      logInicioActividad(msjTrx, actividad);
      sodCustomerBillStatusProxy.actualizarEstado(msjTrx, executionId, userKey,
          cpe.getEpdRequestId(), prop.ESTADO_REGISTRADO_ID);
      logFinActividad(msjTrx, actividad, true, inicio);

      // ACTIVIDAD 6: POST emisioneshist -> historial ERROR_TRANSITORIO a REGISTRADO
      actividad = Constantes.ACTIVIDAD_6;
      inicio = System.currentTimeMillis();
      logInicioActividad(msjTrx, actividad);
      emissionCpeHistProxy.registrarHistorial(msjTrx, executionId, userKey, cpe.getEpdRequestId());
      logFinActividad(msjTrx, actividad, true, inicio);
    } catch (ActividadException e) {
      logFinActividad(msjTrx, actividad, false, inicio);
      String mensaje = UtilError.construirMensaje(actividad, e.getDetalle(), executionId);
      logger.error(msjTrx + mensaje, e);
      return mensaje;
    }

    // Notificacion de reintento (RETRY_NOTIFICATION). El fallo del correo no revierte
    // el estado ni el historial ya registrados: se registra en el log y continua.
    enviarNotificacion(msjTrx, executionId, notifReintento, cpe, politica,
        cpe.getTotalAttempts() + 1);
    return null;
  }

  // -------------------------------------------------------
  // Actividades 7 a 11: reintentos agotados
  // -------------------------------------------------------
  private String marcarAgotado(String msjTrx, String executionId, String userKey, CpeElegible cpe,
      PoliticaReintento politica, ConfiguracionNotificacion notifAgotado) {

    String actividad = Constantes.ACTIVIDAD_7;
    long inicio = System.currentTimeMillis();
    try {
      // ACTIVIDAD 7: PATCH sod-customerBillStatus -> estado ERROR_NO_TRANSITORIO
      logInicioActividad(msjTrx, actividad);
      sodCustomerBillStatusProxy.actualizarEstado(msjTrx, executionId, userKey,
          cpe.getEpdRequestId(), prop.ESTADO_ERROR_NO_TRANSITORIO_ID);
      logFinActividad(msjTrx, actividad, true, inicio);

      // ACTIVIDAD 8: POST emisioneshist -> historial ERROR_TRANSITORIO a ERROR_NO_TRANSITORIO
      actividad = Constantes.ACTIVIDAD_8;
      inicio = System.currentTimeMillis();
      logInicioActividad(msjTrx, actividad);
      emissionCpeHistProxy.registrarHistorial(msjTrx, executionId, userKey, cpe.getEpdRequestId());
      logFinActividad(msjTrx, actividad, true, inicio);

      // ACTIVIDAD 9: POST nonTransientError (idempotente por EPDREQUESTID)
      actividad = Constantes.ACTIVIDAD_9;
      inicio = System.currentTimeMillis();
      logInicioActividad(msjTrx, actividad);
      nonTransientErrorProxy.registrarErrorNoTransitorio(msjTrx, executionId, userKey,
          cpe.getEpdRequestId());
      logFinActividad(msjTrx, actividad, true, inicio);
    } catch (ActividadException e) {
      logFinActividad(msjTrx, actividad, false, inicio);
      String mensaje = UtilError.construirMensaje(actividad, e.getDetalle(), executionId);
      logger.error(msjTrx + mensaje, e);
      return mensaje;
    }

    // ACTIVIDAD 10: verificar configuracion RETRY_EXHAUSTED
    actividad = Constantes.ACTIVIDAD_10;
    inicio = System.currentTimeMillis();
    logInicioActividad(msjTrx, actividad);
    if (notifAgotado == null || !notifAgotado.esCompleta()) {
      logger.warn(msjTrx + "Configuracion de correo ausente o incompleta. Se omite el correo de reintentos agotados y se continua. epdRequestId="
          + cpe.getEpdRequestId());
      logFinActividad(msjTrx, actividad, false, inicio);
      return null;
    }
    logFinActividad(msjTrx, actividad, true, inicio);

    // ACTIVIDAD 11: enviar notificacion de reintentos agotados
    actividad = Constantes.ACTIVIDAD_11;
    inicio = System.currentTimeMillis();
    logInicioActividad(msjTrx, actividad);
    enviarNotificacion(msjTrx, executionId, notifAgotado, cpe, politica, politica.getMaxAttempts());
    logFinActividad(msjTrx, actividad, true, inicio);
    return null;
  }

  // -------------------------------------------------------
  // Notificaciones (RETRY_NOTIFICATION / RETRY_EXHAUSTED)
  // -------------------------------------------------------
  private void enviarNotificacion(String msjTrx, String executionId, ConfiguracionNotificacion notificacion,
      CpeElegible cpe, PoliticaReintento politica, long attemptNumber) {
    if (notificacion == null || !notificacion.esCompleta()) {
      logger.warn(msjTrx + "Configuracion de notificacion ausente o incompleta. Se continua sin enviar correo.");
      return;
    }
    String asunto = reemplazarPlaceholders(notificacion.getSubject(), cpe, politica, attemptNumber);
    String mensaje = reemplazarPlaceholders(notificacion.getBody(), cpe, politica, attemptNumber);
    boolean enviado = envioCorreoProxy.enviarCorreo(msjTrx, executionId, notificacion, asunto, mensaje);
    if (!enviado) {
      // Un fallo de correo no revierte el estado ni el historial ya registrados.
      logger.warn(msjTrx + "No se pudo enviar la notificacion. Se continua el proceso. epdRequestId="
          + cpe.getEpdRequestId());
    }
  }

  /**
   * Reemplaza los placeholders del datamapping: {series}, {sequential}, {attemptNumber},
   * {maxAttempts}, {status}, {errorMessage}. Series y sequential se extraen de la trama
   * (inputPayload); si no estan presentes se usa el referenceCode.
   */
  private String reemplazarPlaceholders(String plantilla, CpeElegible cpe, PoliticaReintento politica,
      long attemptNumber) {
    String series = UtilJson.campoTexto(cpe.getInputPayload(), "series");
    String sequential = UtilJson.campoTexto(cpe.getInputPayload(), "sequential");
    return plantilla
        .replace(Constantes.PH_SERIES, series != null ? series : "")
        .replace(Constantes.PH_SEQUENTIAL, sequential != null ? sequential : "")
        .replace(Constantes.PH_ATTEMPT_NUMBER, String.valueOf(attemptNumber))
        .replace(Constantes.PH_MAX_ATTEMPTS, String.valueOf(politica.getMaxAttempts()))
        .replace(Constantes.PH_STATUS, cpe.getStatus() != null ? cpe.getStatus() : "")
        .replace(Constantes.PH_ERROR_MESSAGE,
            cpe.getErrorMessage() != null ? cpe.getErrorMessage() : "");
  }

  // -------------------------------------------------------
  // Configuracion de notificaciones (ACTIVIDAD 1)
  // -------------------------------------------------------
  private ConfiguracionNotificacion cargarNotificacion(String msjTrx, Map<String, String> configuraciones) {
    ConfiguracionNotificacion notificacion = ConfiguracionNotificacion.desde(configuraciones);
    if (notificacion == null) {
      // La falta de configuracion no debe bloquear la evaluacion ni revertir cambios de estado.
      logger.warn(msjTrx + "No existe configuracion de correo activa (" + Constantes.CONFIG_KEY_REMITENTE
          + ", " + Constantes.CONFIG_KEY_DESTINATARIO + ", " + Constantes.CONFIG_KEY_ASUNTO + ", "
          + Constantes.CONFIG_KEY_MENSAJE + "). Se continua sin enviar notificaciones.");
    }
    return notificacion;
  }

  // -------------------------------------------------------
  // Credenciales (ACTIVIDADES 0 y 1.1)
  // -------------------------------------------------------
  private String desencriptarUserKey(String msjTrx, String executionId) throws WSException {
    DesencriptarResponse credencial = desencriptarCredenciales(msjTrx, executionId,
        prop.APLICACION_USUARIO_ENC, prop.APLICACION_PASSWORD_ENC);
    return credencial.getUsuarioAplicacion();
  }

  private DesencriptarResponse desencriptarCredenciales(String msjTrx, String executionId,
      String usuarioEncriptado, String claveEncriptada) throws WSException {
    DesencriptarRequest request = new DesencriptarRequest();
    request.setIdTransaccion(executionId);
    request.setCodigoAplicacion(prop.wsEbsConsultaClavesWSCodigoAplicacion);
    request.setUsuarioAplicacionEncriptado(usuarioEncriptado);
    request.setClaveEncriptado(claveEncriptada);
    return ebsConsultaClavesWSService.desencriptar(msjTrx, request);
  }

  // -------------------------------------------------------
  // Helpers de log de actividades (patron canonico)
  // -------------------------------------------------------
  private static final String SEPARADOR_ACTIVIDAD = "=========================================================";

  private void logInicioActividad(String msjTrx, String nombreActividad) {
    logger.info(msjTrx + SEPARADOR_ACTIVIDAD);
    logger.info(msjTrx + "===[INICIO] " + nombreActividad + " ===");
    logger.info(msjTrx + SEPARADOR_ACTIVIDAD);
  }

  private void logFinActividad(String msjTrx, String nombreActividad, boolean ok, long inicio) {
    logger.info(msjTrx + SEPARADOR_ACTIVIDAD);
    logger.info(msjTrx + "===[FIN" + (ok ? "" : " CON ERROR") + "] " + nombreActividad + " ("
        + (System.currentTimeMillis() - inicio) + " ms) ===");
    logger.info(msjTrx + SEPARADOR_ACTIVIDAD);
  }

  private BaseException construirError(String msjTrx, String executionId, String detalle, Exception causa) {
    String mensaje = UtilError.construirMensaje(Constantes.NOMBRE_ACTIVIDAD, detalle, executionId);
    logger.error(msjTrx + mensaje, causa);
    return new BaseException(prop.idf1Codigo, mensaje, causa);
  }

  // -------------------------------------------------------
  // Factory method para la conexion a BD FACEL (protected para tests)
  // -------------------------------------------------------
  protected Connection crearConexionBD(String usuario, String password) throws SQLException {
    DriverManagerDataSource dataSource = new DriverManagerDataSource();
    dataSource.setDriverClassName(prop.DB_FACEL_DRIVER);
    dataSource.setUrl(prop.DB_FACEL_CONEXION);
    dataSource.setUsername(usuario);
    dataSource.setPassword(password);
    Properties propiedades = new Properties();
    propiedades.setProperty("oracle.net.CONNECT_TIMEOUT",
        String.valueOf(Integer.parseInt(prop.DB_FACEL_CONEXION_TIMEOUT.trim()) * 1000));
    dataSource.setConnectionProperties(propiedades);
    return dataSource.getConnection();
  }
}
