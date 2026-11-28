package pe.com.claro.shell.batchinvoiceupdateerror.proxy;

import pe.com.claro.eai.ebs.operaciones.consultaclaves.DesencriptarRequest;
import pe.com.claro.eai.ebs.operaciones.consultaclaves.DesencriptarResponse;
import pe.com.claro.shell.batchinvoiceupdateerror.exception.WSException;

public interface EbsConsultaClavesWSService {

  DesencriptarResponse desencriptar(String mensajeTransaccion, DesencriptarRequest request) throws WSException;
}
