package pe.com.claro.shell.batchinvoiceupdateerror.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Propiedades externas para SH_BatchInvoiceUpdateError.
 * Usuario y password de aplicacion y BD llegan ENCRIPTADOS y se desencriptan via EbsConsultaClavesWS.
 */
@Component
public class PropertiesExterno {

  @Value("${log4j.file.dir}")
  public String log4jDir;

  // ACTIVIDAD 0: credenciales de aplicacion (ENCRIPTADAS) para headers REST
  @Value("${aplicacion.usuario.encriptado}")
  public String APLICACION_USUARIO_ENC;

  @Value("${aplicacion.password.encriptado}")
  public String APLICACION_PASSWORD_ENC;

  // ACTIVIDAD 1.1: BD FACEL (usuario y password ENCRIPTADOS)
  @Value("${db.facel.jdbc.driver}")
  public String DB_FACEL_DRIVER;

  @Value("${db.facel.jdbc.conexion}")
  public String DB_FACEL_CONEXION;

  @Value("${db.facel.jdbc.usuario}")
  public String DB_FACEL_USUARIO;

  @Value("${db.facel.jdbc.password}")
  public String DB_FACEL_PASSWORD;

  @Value("${db.facel.jdbc.conexion.timeout}")
  public String DB_FACEL_CONEXION_TIMEOUT;

  // Headers REST (datamapping)
  @Value("${header.version.id}")
  public String headerVersionId;

  @Value("${header.app.id}")
  public String headerAppId;

  @Value("${header.channel}")
  public String headerChannel;

  @Value("${header.user.id}")
  public String headerUserId;

  // ACTIVIDAD 1: grupo de configuracion
  @Value("${config.group}")
  public String CONFIG_GROUP;

  // SERVICIO sod-general-configurations
  @Value("${ws.sodGeneralConfigurations.url}")
  public String wsSodGeneralConfigurationsUrl;

  @Value("${ws.sodGeneralConfigurations.max.request.timeout}")
  public String wsSodGeneralConfigurationsMaxRequestTimeout;

  @Value("${ws.sodGeneralConfigurations.max.connection.timeout}")
  public String wsSodGeneralConfigurationsMaxConnectionTimeout;

  // SERVICIO sod-customerBillStatus
  @Value("${ws.sodCustomerBillStatus.url}")
  public String wsSodCustomerBillStatusUrl;

  @Value("${ws.sodCustomerBillStatus.max.request.timeout}")
  public String wsSodCustomerBillStatusMaxRequestTimeout;

  @Value("${ws.sodCustomerBillStatus.max.connection.timeout}")
  public String wsSodCustomerBillStatusMaxConnectionTimeout;

  // SERVICIO emission-cpehist
  @Value("${ws.emissionCpeHist.url}")
  public String wsEmissionCpeHistUrl;

  @Value("${ws.emissionCpeHist.max.request.timeout}")
  public String wsEmissionCpeHistMaxRequestTimeout;

  @Value("${ws.emissionCpeHist.max.connection.timeout}")
  public String wsEmissionCpeHistMaxConnectionTimeout;

  // SERVICIO nonTransientError
  @Value("${ws.nonTransientError.url}")
  public String wsNonTransientErrorUrl;

  @Value("${ws.nonTransientError.max.request.timeout}")
  public String wsNonTransientErrorMaxRequestTimeout;

  @Value("${ws.nonTransientError.max.connection.timeout}")
  public String wsNonTransientErrorMaxConnectionTimeout;

  // SERVICIO claro-enterprise-enviocorreo (ACT-11)
  @Value("${ws.envioCorreo.url}")
  public String wsEnvioCorreoUrl;

  @Value("${ws.envioCorreo.max.request.timeout}")
  public String wsEnvioCorreoMaxRequestTimeout;

  @Value("${ws.envioCorreo.max.connection.timeout}")
  public String wsEnvioCorreoMaxConnectionTimeout;

  @Value("${ws.envioCorreo.codigo.aplicacion}")
  public String wsEnvioCorreoCodigoAplicacion;

  @Value("${ws.envioCorreo.ip.aplicacion}")
  public String wsEnvioCorreoIpAplicacion;

  @Value("${ws.envioCorreo.usr.aplicacion}")
  public String wsEnvioCorreoUsrAplicacion;

  // Estados CPE (IDs segun datamapping: REGISTRADO=1, ERROR_NO_TRANSITORIO=4)
  @Value("${estado.registrado.id}")
  public String ESTADO_REGISTRADO_ID;

  @Value("${estado.errorNoTransitorio.id}")
  public String ESTADO_ERROR_NO_TRANSITORIO_ID;

  @Value("${usuario.proceso}")
  public String USUARIO_PROCESO;

  @Value("${mensaje.error.agotado}")
  public String MENSAJE_ERROR_AGOTADO;

  // WS EbsConsultaClavesWS
  @Value("${ws.ebsConsultaClavesWS.url}")
  public String wsEbsConsultaClavesWSUrl;

  @Value("${ws.ebsConsultaClavesWS.max.request.timeout}")
  public String wsEbsConsultaClavesWSMaxRequestTimeout;

  @Value("${ws.ebsConsultaClavesWS.max.connection.timeout}")
  public String wsEbsConsultaClavesWSMaxConnectionTimeout;

  @Value("${ws.ebsConsultaClavesWS.codigo.aplicacion}")
  public String wsEbsConsultaClavesWSCodigoAplicacion;

  // CODIGOS DE RESPUESTA
  @Value("${idf0.codigo}")
  public String idf0Codigo;

  @Value("${idf0.mensaje}")
  public String idf0Mensaje;

  @Value("${idf1.codigo}")
  public String idf1Codigo;

  @Value("${idf1.mensaje}")
  public String idf1Mensaje;

  // CODIGOS DE ERROR TECNICO
  @Value("${idt1.codigo}")
  public String idt1Codigo;

  @Value("${idt1.mensaje}")
  public String idt1Mensaje;

  @Value("${idt2.codigo}")
  public String idt2Codigo;

  @Value("${idt2.mensaje}")
  public String idt2Mensaje;

  @Value("${idt3.codigo}")
  public String idt3Codigo;

  @Value("${idt3.mensaje}")
  public String idt3Mensaje;

  // CODIGOS DE ERROR TECNICO DEL CORREO (datamapping ACT-11: timeout=IDT3, disponibilidad=IDT4)
  @Value("${correo.idt3.codigo}")
  public String correoIdt3Codigo;

  @Value("${correo.idt3.mensaje}")
  public String correoIdt3Mensaje;

  @Value("${correo.idt4.codigo}")
  public String correoIdt4Codigo;

  @Value("${correo.idt4.mensaje}")
  public String correoIdt4Mensaje;
}
