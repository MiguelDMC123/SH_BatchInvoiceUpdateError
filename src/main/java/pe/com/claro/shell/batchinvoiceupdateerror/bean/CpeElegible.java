package pe.com.claro.shell.batchinvoiceupdateerror.bean;

import java.sql.Timestamp;

/**
 * Solicitud CPE elegible para evaluacion de reintento (salida de la Actividad 2).
 * Todos los datos provienen del SELECT sobre FACEL.EPDREQUEST / ATTEMPTNUMBER / EPDQUERYSTATUS.
 * La trama (inputPayload) se conserva solo para trazabilidad: el batch no debe modificarla.
 */
public class CpeElegible {

  private final long epdRequestId;
  private final String inputPayload;
  private final String referenceCode;
  private final long totalAttempts;
  private final long statusId;
  private final String status;
  private final Long lastAttemptNumber;
  private final Timestamp nextAttemptDate;
  private final String errorMessage;
  private final Timestamp eligibleAt;

  public CpeElegible(long epdRequestId, String inputPayload, String referenceCode, long totalAttempts,
      long statusId, String status, Long lastAttemptNumber, Timestamp nextAttemptDate, String errorMessage,
      Timestamp eligibleAt) {
    this.epdRequestId = epdRequestId;
    this.inputPayload = inputPayload;
    this.referenceCode = referenceCode;
    this.totalAttempts = totalAttempts;
    this.statusId = statusId;
    this.status = status;
    this.lastAttemptNumber = lastAttemptNumber;
    this.nextAttemptDate = nextAttemptDate;
    this.errorMessage = errorMessage;
    this.eligibleAt = eligibleAt;
  }

  public long getEpdRequestId() {
    return epdRequestId;
  }

  public String getInputPayload() {
    return inputPayload;
  }

  public String getReferenceCode() {
    return referenceCode;
  }

  public long getTotalAttempts() {
    return totalAttempts;
  }

  public long getStatusId() {
    return statusId;
  }

  public String getStatus() {
    return status;
  }

  public Long getLastAttemptNumber() {
    return lastAttemptNumber;
  }

  public Timestamp getNextAttemptDate() {
    return nextAttemptDate;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public Timestamp getEligibleAt() {
    return eligibleAt;
  }

  /**
   * {"epdRequestId":123,"referenceCode":"...","totalAttempts":2,"status":"ERROR_TRANSITORIO"}
   */
  public String toJson() {
    return "{\"epdRequestId\":" + epdRequestId
        + ",\"referenceCode\":\"" + pe.com.claro.shell.batchinvoiceupdateerror.util.UtilJson.escaparJson(referenceCode)
        + "\",\"totalAttempts\":" + totalAttempts
        + ",\"status\":\"" + pe.com.claro.shell.batchinvoiceupdateerror.util.UtilJson.escaparJson(status) + "\"}";
  }
}
