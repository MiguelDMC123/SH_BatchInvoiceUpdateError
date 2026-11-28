package pe.com.claro.shell.batchinvoiceupdateerror.service;

import pe.com.claro.shell.batchinvoiceupdateerror.bean.ResultadoProceso;
import pe.com.claro.shell.batchinvoiceupdateerror.exception.BaseException;

public interface BatchInvoiceUpdateErrorService {

  /**
   * RF1.7 - Gestion de solicitudes CPE con error transitorio.
   * Identifica CPE con error transitorio, determina si aun tienen reintentos
   * disponibles y prepara el siguiente relanzamiento. Este batch no invoca
   * directamente a SOVOS: el envio real lo realiza batch_invoiceResend via orq-invoice.
   */
  ResultadoProceso run(String messageTransaction, String executionId) throws BaseException;
}
