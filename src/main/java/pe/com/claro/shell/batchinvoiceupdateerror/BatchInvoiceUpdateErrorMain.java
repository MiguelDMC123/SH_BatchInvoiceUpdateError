package pe.com.claro.shell.batchinvoiceupdateerror;

import java.text.MessageFormat;
import java.util.UUID;

import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.stereotype.Component;

import pe.com.claro.shell.batchinvoiceupdateerror.bean.ResultadoProceso;
import pe.com.claro.shell.batchinvoiceupdateerror.exception.BaseException;
import pe.com.claro.shell.batchinvoiceupdateerror.service.BatchInvoiceUpdateErrorService;
import pe.com.claro.shell.batchinvoiceupdateerror.util.Constantes;
import pe.com.claro.shell.batchinvoiceupdateerror.util.PropertiesExterno;

/**
 * RF1.7 - Gestion de solicitudes CPE con error transitorio.
 * Proceso batch programado (cada 5 minutos, configurable por el orquestador).
 */
@Component
public class BatchInvoiceUpdateErrorMain {

  private static Logger logger = Logger.getLogger(BatchInvoiceUpdateErrorMain.class);

  private static ApplicationContext objContextoSpring;

  @Autowired
  private PropertiesExterno externalProperties;

  @Autowired
  private BatchInvoiceUpdateErrorService batchInvoiceUpdateErrorService;

  /**
   * Uso: java -Dproperties=/ruta/BatchInvoiceUpdateError.properties -jar SH_BatchInvoiceUpdateError-1.0.0.jar [executionId]
   * Si no se envia executionId se genera un UUID.
   * Salida estandar: resumen JSON del lote. Error: mensaje por stderr y codigo de salida 1.
   */
  public static void main(String[] args) {
    String nomMetodoActual = Thread.currentThread().getStackTrace()[1].getMethodName();
    long tiempoInicio = System.currentTimeMillis();
    String executionId = (args != null && args.length > 0 && args[0] != null && !args[0].trim().isEmpty())
        ? args[0].trim() : UUID.randomUUID().toString();
    String msjTrx = "[idTx=" + executionId + "]";
    int codigoSalida = Constantes.EXIT_OK;
    try {

      objContextoSpring = new ClassPathXmlApplicationContext(Constantes.CONFIG_PATH);
      BatchInvoiceUpdateErrorMain mainClass = objContextoSpring.getBean(BatchInvoiceUpdateErrorMain.class);
      mainClass.loadLog4J();
      logger.info(MessageFormat.format(Constantes.INICIO_METODO, msjTrx, nomMetodoActual));
      codigoSalida = mainClass.start(msjTrx, executionId);
      logger.info(
          MessageFormat.format(Constantes.TIPO_TOTAL_PROCESO, msjTrx, (System.currentTimeMillis() - tiempoInicio)));
      logger.info(MessageFormat.format(Constantes.FIN_METODO, msjTrx, nomMetodoActual));

    } catch (Exception e) {
      codigoSalida = Constantes.EXIT_ERROR;
      System.err.println("Error al inicializar el contexto spring [" + executionId + "]: " + e.getMessage());
      logger.error(msjTrx + "Error al inicializar el contexto spring:", e);
    } finally {
      try {
        logger.info(msjTrx + "[FIN de metodo: " + nomMetodoActual + "] Tiempo total de proceso(ms): "
            + (System.currentTimeMillis() - tiempoInicio) + Constantes.ESPACIO + Constantes.MILISEGUNDOS);
        ((ConfigurableApplicationContext) objContextoSpring).close();
      } catch (Exception e) {
        logger.error(msjTrx + "Error al cerrar el contexto spring: ", e);
      }
    }
    System.exit(codigoSalida);
  }

  private void loadLog4J() {
    PropertyConfigurator.configure(externalProperties.log4jDir);
  }

  /**
   * Ejecuta el proceso. Retorna el codigo de salida (0 ok, 1 error).
   */
  public int start(String messageTransaction, String executionId) {
    String nomMetodoActual = Thread.currentThread().getStackTrace()[1].getMethodName();
    long tiempoInicio = System.currentTimeMillis();
    String msjTrx = messageTransaction + "[" + nomMetodoActual + "] ";
    logger.info(MessageFormat.format(Constantes.INICIO_METODO, msjTrx, nomMetodoActual));

    int codigoSalida = Constantes.EXIT_OK;
    try {
      ResultadoProceso resultado = batchInvoiceUpdateErrorService.run(msjTrx, executionId);
      System.out.println(resultado.toJson());
      System.out.flush();
      for (String error : resultado.getErrores()) {
        System.err.println(error);
      }
      if (resultado.tieneErrores()) {
        codigoSalida = Constantes.EXIT_ERROR;
      }
    } catch (BaseException e) {
      codigoSalida = Constantes.EXIT_ERROR;
      System.err.println(e.getMessage());
    } catch (Exception e) {
      codigoSalida = Constantes.EXIT_ERROR;
      logger.error(MessageFormat.format(Constantes.ERROR, msjTrx), e);
      System.err.println("Error en " + Constantes.NOMBRE_ACTIVIDAD + " - "
          + e.getClass().getSimpleName() + " [" + executionId + "]");
    } finally {
      logger.info(
          MessageFormat.format(Constantes.TIPO_TOTAL_PROCESO, msjTrx, (System.currentTimeMillis() - tiempoInicio)));
      logger.info(MessageFormat.format(Constantes.FIN_METODO, msjTrx, nomMetodoActual));
    }
    return codigoSalida;
  }

}
