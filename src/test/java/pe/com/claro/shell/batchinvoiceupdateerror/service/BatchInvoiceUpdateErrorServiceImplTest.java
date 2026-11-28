package pe.com.claro.shell.batchinvoiceupdateerror.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import pe.com.claro.eai.ebs.operaciones.consultaclaves.DesencriptarResponse;
import pe.com.claro.shell.batchinvoiceupdateerror.bean.CpeElegible;
import pe.com.claro.shell.batchinvoiceupdateerror.bean.PoliticaReintento;
import pe.com.claro.shell.batchinvoiceupdateerror.bean.ResultadoProceso;
import pe.com.claro.shell.batchinvoiceupdateerror.dao.BatchInvoiceUpdateErrorDao;
import pe.com.claro.shell.batchinvoiceupdateerror.exception.ActividadException;
import pe.com.claro.shell.batchinvoiceupdateerror.exception.BaseException;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.EbsConsultaClavesWSService;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.EmissionCpeHistProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.EnvioCorreoProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.NonTransientErrorProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.SodCustomerBillStatusProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.proxy.SodGeneralConfigurationsProxy;
import pe.com.claro.shell.batchinvoiceupdateerror.util.Constantes;
import pe.com.claro.shell.batchinvoiceupdateerror.util.PropertiesExterno;

@RunWith(MockitoJUnitRunner.Silent.class)
public class BatchInvoiceUpdateErrorServiceImplTest {

  private static final String ID = "exec-1";

  private static final String JSON_NOTIFICACION =
      "{\"subject\":\"[FACTURACION] Reintento {series}-{sequential}\",\"to\":[\"equipo@dominio.com\"],"
      + "\"cc\":[],\"bcc\":[],\"bodyFormat\":\"HTML\",\"body\":\"<p>intento {attemptNumber} de {maxAttempts}</p>\","
      + "\"htmlflag\":1}";

  private static final String JSON_POLITICA =
      "{\"enabled\":true,\"provider\":\"SOVOS\",\"maxAttempts\":5,\"initialDelayMinutes\":10}";

  @Spy
  private PropertiesExterno prop = new PropertiesExterno();

  @Mock
  private EbsConsultaClavesWSService ebsConsultaClavesWSService;

  @Mock
  private SodGeneralConfigurationsProxy sodGeneralConfigurationsProxy;

  @Mock
  private SodCustomerBillStatusProxy sodCustomerBillStatusProxy;

  @Mock
  private EmissionCpeHistProxy emissionCpeHistProxy;

  @Mock
  private NonTransientErrorProxy nonTransientErrorProxy;

  @Mock
  private EnvioCorreoProxy envioCorreoProxy;

  @Mock
  private BatchInvoiceUpdateErrorDao dao;

  @Mock
  private Connection conexion;

  @InjectMocks
  @Spy
  private BatchInvoiceUpdateErrorServiceImpl service;

  @Before
  public void setUp() throws Exception {
    prop.ESTADO_REGISTRADO_ID = "1";
    prop.ESTADO_ERROR_NO_TRANSITORIO_ID = "4";
    prop.USUARIO_PROCESO = "BATCH_INVOICEUPDATEERROR";
    prop.MENSAJE_ERROR_AGOTADO = "Se agoto el maximo de reintentos configurado.";
    prop.idf1Codigo = "1";

    DesencriptarResponse credencial = new DesencriptarResponse();
    credencial.setCodigoResultado("0");
    credencial.setUsuarioAplicacion("USR_APP");
    credencial.setClave("CLAVE");
    when(ebsConsultaClavesWSService.desencriptar(anyString(), any())).thenReturn(credencial);

    doReturn(conexion).when(service).crearConexionBD(anyString(), anyString());

    when(sodGeneralConfigurationsProxy.obtenerConfiguraciones(anyString(), anyString(), anyString()))
        .thenReturn(configuracionesCompletas());
  }

  private Map<String, String> configuracionesCompletas() {
    Map<String, String> configuraciones = new HashMap<String, String>();
    configuraciones.put(Constantes.CONFIG_KEY_REMITENTE, "no-reply@claro.com.pe");
    configuraciones.put(Constantes.CONFIG_KEY_DESTINATARIO, "equipo@dominio.com");
    configuraciones.put(Constantes.CONFIG_KEY_ASUNTO, "[FACTURACION] Reintento {series}-{sequential}");
    configuraciones.put(Constantes.CONFIG_KEY_MENSAJE, "<p>intento {attemptNumber} de {maxAttempts}</p>");
    configuraciones.put(Constantes.CONFIG_KEY_HTMLFLAG, "1");
    return configuraciones;
  }

  private CpeElegible cpe(long id, long totalAttempts, String status) {
    return new CpeElegible(id, "{\"series\":\"F001\",\"sequential\":123}", "REF-1", totalAttempts,
        3L, status, totalAttempts, null, "error previo", null);
  }

  // -------------------------------------------------------
  // Casos del flujo principal
  // -------------------------------------------------------

  @Test
  public void sinCandidatosFinalizaExitosamenteSinInvocarServicios() throws Exception {
    when(dao.consultarCpesVencidos(anyString(), eq(conexion), eq(10L))).thenReturn(new ArrayList<CpeElegible>());

    ResultadoProceso resultado = service.run("[idTx=" + ID + "]", ID);

    assertThat(resultado.getErrores()).isEmpty();
    assertThat(resultado.getProcesados()).isEmpty();
    verify(sodCustomerBillStatusProxy, never()).actualizarEstado(anyString(), anyString(), anyString(),
        anyLong(), anyString());
    verify(emissionCpeHistProxy, never()).registrarHistorial(anyString(), anyString(), anyString(), anyLong());
  }

  @Test
  public void preparaReintentoCuandoQuedanIntentosDisponibles() throws Exception {
    List<CpeElegible> candidatos = new ArrayList<CpeElegible>();
    candidatos.add(cpe(100L, 2L, Constantes.ESTADO_ERROR_TRANSITORIO));
    when(dao.consultarCpesVencidos(anyString(), eq(conexion), eq(10L))).thenReturn(candidatos);

    ResultadoProceso resultado = service.run("[idTx=" + ID + "]", ID);

    assertThat(resultado.getErrores()).isEmpty();
    assertThat(resultado.getProcesados()).hasSize(1);
    // ACTIVIDAD 5: PATCH a REGISTRADO
    verify(sodCustomerBillStatusProxy).actualizarEstado(anyString(), anyString(), anyString(), eq(100L),
        eq("1"));
    // ACTIVIDAD 6: historial
    verify(emissionCpeHistProxy).registrarHistorial(anyString(), anyString(), anyString(), eq(100L));
    // Notificacion RETRY_NOTIFICATION
    verify(envioCorreoProxy).enviarCorreo(anyString(), anyString(), any(),
        anyString(), anyString());
    // Nunca debe marcar ERROR_NO_TRANSITORIO
    verify(nonTransientErrorProxy, never()).registrarErrorNoTransitorio(anyString(), anyString(), anyString(),
        anyLong());
  }

  @Test
  public void marcaAgotadoCuandoAlcanzaElMaximoDeIntentos() throws Exception {
    List<CpeElegible> candidatos = new ArrayList<CpeElegible>();
    candidatos.add(cpe(200L, 5L, Constantes.ESTADO_ERROR_TRANSITORIO));
    when(dao.consultarCpesVencidos(anyString(), eq(conexion), eq(10L))).thenReturn(candidatos);

    ResultadoProceso resultado = service.run("[idTx=" + ID + "]", ID);

    assertThat(resultado.getErrores()).isEmpty();
    assertThat(resultado.getProcesados()).hasSize(1);
    // ACTIVIDAD 7: PATCH a ERROR_NO_TRANSITORIO
    verify(sodCustomerBillStatusProxy).actualizarEstado(anyString(), anyString(), anyString(), eq(200L),
        eq("4"));
    // ACTIVIDAD 8: historial
    verify(emissionCpeHistProxy).registrarHistorial(anyString(), anyString(), anyString(), eq(200L));
    // ACTIVIDAD 9: error no transitorio
    verify(nonTransientErrorProxy).registrarErrorNoTransitorio(anyString(), anyString(), anyString(), eq(200L));
    // ACTIVIDAD 11: notificacion RETRY_EXHAUSTED
    verify(envioCorreoProxy).enviarCorreo(anyString(), anyString(), any(), anyString(), anyString());
  }

  @Test
  public void errorIndividualNoDetieneElLote() throws Exception {
    List<CpeElegible> candidatos = new ArrayList<CpeElegible>();
    candidatos.add(cpe(300L, 2L, Constantes.ESTADO_ERROR_TRANSITORIO));
    candidatos.add(cpe(301L, 2L, Constantes.ESTADO_ERROR_TRANSITORIO));
    when(dao.consultarCpesVencidos(anyString(), eq(conexion), eq(10L))).thenReturn(candidatos);
    doThrow(new ActividadException("Servicio sod-customerBillStatus", "Error de TimeOut", null))
        .when(sodCustomerBillStatusProxy).actualizarEstado(anyString(), anyString(), anyString(), eq(300L),
            anyString());

    ResultadoProceso resultado = service.run("[idTx=" + ID + "]", ID);

    // El primer CPE falla pero el segundo se procesa
    assertThat(resultado.getErrores()).hasSize(1);
    assertThat(resultado.getProcesados()).hasSize(1);
    verify(sodCustomerBillStatusProxy).actualizarEstado(anyString(), anyString(), anyString(), eq(301L),
        eq("1"));
  }

  @Test
  public void candidatoObsoletoSeOmiteSinTratarloComoAgotamiento() throws Exception {
    List<CpeElegible> candidatos = new ArrayList<CpeElegible>();
    candidatos.add(cpe(400L, 2L, "REGISTRADO"));
    when(dao.consultarCpesVencidos(anyString(), eq(conexion), eq(10L))).thenReturn(candidatos);

    ResultadoProceso resultado = service.run("[idTx=" + ID + "]", ID);

    assertThat(resultado.getErrores()).isEmpty();
    assertThat(resultado.getOmitidos()).hasSize(1);
    assertThat(resultado.getProcesados()).isEmpty();
    verify(sodCustomerBillStatusProxy, never()).actualizarEstado(anyString(), anyString(), anyString(),
        anyLong(), anyString());
  }

  @Test
  public void faltaConfiguracionNotificacionContinuaSinCorreoYConError() throws Exception {
    List<CpeElegible> candidatos = new ArrayList<CpeElegible>();
    candidatos.add(cpe(500L, 2L, Constantes.ESTADO_ERROR_TRANSITORIO));
    when(dao.consultarCpesVencidos(anyString(), eq(conexion), eq(10L))).thenReturn(candidatos);
    Map<String, String> sinNotificaciones = new HashMap<String, String>();
    when(sodGeneralConfigurationsProxy.obtenerConfiguraciones(anyString(), anyString(), anyString()))
        .thenReturn(sinNotificaciones);

    ResultadoProceso resultado = service.run("[idTx=" + ID + "]", ID);

    // El CPE se procesa normalmente; solo se omite el correo
    assertThat(resultado.getErrores()).isEmpty();
    assertThat(resultado.getProcesados()).hasSize(1);
    verify(envioCorreoProxy, never()).enviarCorreo(anyString(), anyString(), any(), anyString(), anyString());
  }

  @Test
  public void faltaPoliticaSovosContinuaConValoresPorDefecto() throws Exception {
    Map<String, String> sinPolitica = configuracionesCompletas();
    when(sodGeneralConfigurationsProxy.obtenerConfiguraciones(anyString(), anyString(), anyString()))
        .thenReturn(sinPolitica);

    ResultadoProceso resultado = service.run("[idTx=" + ID + "]", ID);

    assertThat(resultado.getErrores()).isEmpty();
    verify(dao).consultarCpesVencidos(anyString(), eq(conexion), eq(10L));
  }

  @Test
  public void errorDeBdAbortaConBaseException() throws Exception {
    when(dao.consultarCpesVencidos(anyString(), eq(conexion), eq(10L))).thenThrow(new SQLException("ORA-01017"));

    assertThatThrownBy(() -> service.run("[idTx=" + ID + "]", ID))
        .isInstanceOf(BaseException.class);
  }
}

