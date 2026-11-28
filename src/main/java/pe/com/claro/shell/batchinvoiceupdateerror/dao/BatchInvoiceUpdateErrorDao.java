package pe.com.claro.shell.batchinvoiceupdateerror.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import pe.com.claro.shell.batchinvoiceupdateerror.bean.CpeElegible;

public interface BatchInvoiceUpdateErrorDao {

  /**
   * Actividad 2: consulta las solicitudes CPE en ERROR_TRANSITORIO cuyo plazo de
   * reintento esta vencido (ELIGIBLE_AT <= SYSTIMESTAMP). Si no existe intento
   * previo, aplica la demora inicial (initialDelayMinutes) sobre CREATIONDATE.
   */
  List<CpeElegible> consultarCpesVencidos(String msjTrx, Connection conn, long initialDelayMinutes)
      throws SQLException;
}
