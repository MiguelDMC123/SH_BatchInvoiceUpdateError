package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import pe.com.claro.shell.batchinvoiceupdateerror.bean.ConfiguracionNotificacion;

public interface EnvioCorreoProxy {

  /**
   * Actividad 11: POST claro-enterprise-enviocorreo / enviarCorreo.
   * Segun datamapping: remitente = subject de la configuracion, destinatario = to,
   * asunto = subject, mensaje = body (con placeholders ya reemplazados), htmlFlag.
   * Respuesta codigoRespuesta 0 o 1 = envio aceptado.
   *
   * El fallo del correo NUNCA revierte el estado ni el historial ya registrados:
   * retorna false y registra el error tecnico (correo idt3 = timeout, correo idt4 = disponibilidad).
   */
  boolean enviarCorreo(String msjTrx, String executionId, ConfiguracionNotificacion configuracion,
      String asunto, String mensaje);
}
