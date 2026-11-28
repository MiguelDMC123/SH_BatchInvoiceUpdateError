package pe.com.claro.shell.batchinvoiceupdateerror.dao;

import java.io.Reader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Repository;

import pe.com.claro.shell.batchinvoiceupdateerror.bean.CpeElegible;
import pe.com.claro.shell.batchinvoiceupdateerror.util.Constantes;

@Repository
public class BatchInvoiceUpdateErrorDaoImpl implements BatchInvoiceUpdateErrorDao {

  private static final Logger logger = Logger.getLogger(BatchInvoiceUpdateErrorDaoImpl.class);

  /**
   * Sentencia SQL del datamapping de la Actividad 2 (schema FACEL).
   * ? = P_INITIAL_DELAY_MINUTES (demora inicial de la politica SOVOS_RETRY_POLICY).
   */
  private static final String SQL_CONSULTAR_CPES_VENCIDOS =
      "WITH LAST_ATTEMPT AS ( "
      + "  SELECT A.EPDREQUESTID, A.ATTEMPTNUMBER, A.NEXTATTEMPTDATE, A.ERRORMESSAGE, "
      + "    ROW_NUMBER() OVER (PARTITION BY A.EPDREQUESTID ORDER BY A.ATTEMPTNUMBER DESC) AS RN "
      + "  FROM ATTEMPTNUMBER A "
      + "), CANDIDATES AS ( "
      + "  SELECT ER.ID AS EPDREQUESTID, ER.INPUTPAYLOAD, ER.UNIQUEREFERENCECOD AS REFERENCECODE, "
      + "    ER.ATTEMPTNUMBER AS TOTAL_ATTEMPTS, ER.CREATIONDATE, "
      + "    ST.ID AS STATUS_ID, ST.VALUE AS STATUS, "
      + "    LA.ATTEMPTNUMBER AS LAST_ATTEMPT_NUMBER, LA.NEXTATTEMPTDATE, LA.ERRORMESSAGE, "
      + "    CASE WHEN LA.EPDREQUESTID IS NULL THEN "
      + "        ER.CREATIONDATE + NUMTODSINTERVAL(?, 'MINUTE') "
      + "      ELSE LA.NEXTATTEMPTDATE END AS ELIGIBLE_AT "
      + "  FROM EPDREQUEST ER "
      + "  JOIN EPDQUERYSTATUS ST ON ST.ID = ER.EPDQUERYSTATUSID "
      + "  LEFT JOIN LAST_ATTEMPT LA ON LA.EPDREQUESTID = ER.ID AND LA.RN = 1 "
      + "  WHERE ST.VALUE = '" + Constantes.ESTADO_ERROR_TRANSITORIO + "' "
      + ") "
      + "SELECT EPDREQUESTID, INPUTPAYLOAD, REFERENCECODE, TOTAL_ATTEMPTS, STATUS_ID, STATUS, "
      + "  LAST_ATTEMPT_NUMBER, NEXTATTEMPTDATE, ERRORMESSAGE, ELIGIBLE_AT "
      + "FROM CANDIDATES "
      + "WHERE ELIGIBLE_AT <= SYSTIMESTAMP "
      + "ORDER BY ELIGIBLE_AT ASC, EPDREQUESTID ASC";

  @Override
  public List<CpeElegible> consultarCpesVencidos(String msjTrx, Connection conn, long initialDelayMinutes)
      throws SQLException {
    List<CpeElegible> candidatos = new ArrayList<CpeElegible>();
    logger.info(msjTrx + "Ejecutando query: " + SQL_CONSULTAR_CPES_VENCIDOS);
    logger.info(msjTrx + "Parametros query: [1] P_INITIAL_DELAY_MINUTES=" + initialDelayMinutes);
    try (PreparedStatement ps = conn.prepareStatement(SQL_CONSULTAR_CPES_VENCIDOS)) {
      ps.setLong(1, initialDelayMinutes);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          CpeElegible cpe = mapear(rs);
          logger.info(msjTrx + "Fila obtenida: epdRequestId=" + cpe.getEpdRequestId()
              + ", referenceCode=" + cpe.getReferenceCode() + ", totalAttempts=" + cpe.getTotalAttempts()
              + ", statusId=" + cpe.getStatusId() + ", status=" + cpe.getStatus()
              + ", lastAttemptNumber=" + cpe.getLastAttemptNumber()
              + ", nextAttemptDate=" + cpe.getNextAttemptDate()
              + ", errorMessage=" + cpe.getErrorMessage() + ", eligibleAt=" + cpe.getEligibleAt()
              + ", inputPayload=" + cpe.getInputPayload());
          candidatos.add(cpe);
        }
      }
    }
    logger.info(msjTrx + "Filas obtenidas: " + candidatos.size());
    return candidatos;
  }

  private CpeElegible mapear(ResultSet rs) throws SQLException {
    long epdRequestId = rs.getLong("EPDREQUESTID");
    String inputPayload = leerClob(rs, "INPUTPAYLOAD");
    String referenceCode = rs.getString("REFERENCECODE");
    long totalAttempts = rs.getLong("TOTAL_ATTEMPTS");
    long statusId = rs.getLong("STATUS_ID");
    String status = rs.getString("STATUS");
    Long lastAttemptNumber = rs.getLong("LAST_ATTEMPT_NUMBER");
    if (rs.wasNull()) {
      lastAttemptNumber = null;
    }
    Timestamp nextAttemptDate = rs.getTimestamp("NEXTATTEMPTDATE");
    String errorMessage = rs.getString("ERRORMESSAGE");
    Timestamp eligibleAt = rs.getTimestamp("ELIGIBLE_AT");
    return new CpeElegible(epdRequestId, inputPayload, referenceCode, totalAttempts, statusId, status,
        lastAttemptNumber, nextAttemptDate, errorMessage, eligibleAt);
  }

  /**
   * Lectura de un CLOB como String (INPUTPAYLOAD es CLOB en el datamapping).
   */
  private String leerClob(ResultSet rs, String columna) throws SQLException {
    Reader reader = rs.getCharacterStream(columna);
    if (reader == null) {
      return null;
    }
    try {
      StringBuilder sb = new StringBuilder();
      char[] buffer = new char[4096];
      int n;
      while ((n = reader.read(buffer)) != -1) {
        sb.append(buffer, 0, n);
      }
      return sb.toString();
    } catch (java.io.IOException e) {
      throw new SQLException("Error al leer el CLOB " + columna, e);
    } finally {
      try {
        reader.close();
      } catch (java.io.IOException e) {
        // cierre best-effort
      }
    }
  }
}
