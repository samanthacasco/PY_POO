package programada.model;
import java.time.LocalDate;
import programada.util.UtilFecha;
import programada.util.UtilFormato;
/**
 * Representa un contenedor que transporta carga general.
 */
public class ContenedorSeco extends Contenedor {

  private static int consecutivo = 1;

  private int cantidadBultos;

  /**
   * Crea un contenedor seco.
   * @param numeroContenedor número internacional del contenedor
   * @param tamanoPies tamaño en pies
   * @param pesoBrutoKg peso bruto en kilogramos
   * @param naviera nombre de la naviera
   * @param descripcionMercancia descripción de la mercancía
   * @param fechaIngreso fecha de ingreso a la terminal
   * @param cantidadBultos cantidad de bultos transportados
   */
  public ContenedorSeco(String numeroContenedor, int tamanoPies,
      double pesoBrutoKg, String naviera, String descripcionMercancia,
      LocalDate fechaIngreso, int cantidadBultos) {
    super(numeroContenedor, tamanoPies, pesoBrutoKg, naviera,
        descripcionMercancia, fechaIngreso);
    this.cantidadBultos = cantidadBultos;
  }

  /**
   * Devuelve el tipo de contenedor.
   * @return tipo de contenedor
   */
  @Override
  protected String obtenerTipo() {
    return "Contenedor seco";
  }

  /**
   * Genera el código del contenedor seco.
   * @return código generado
   */
  @Override
  protected String generarCodigo() {
    return "SEC-" + consecutivo++;
  }

  /**
   * Calcula el cobro diario del contenedor seco.
   * @param dia día de permanencia
   * @param almacenaje monto de almacenaje del día
   * @return monto de almacenaje del día
   */
  @Override
  protected double calcularCobroDiario(int dia, double almacenaje) {
    return almacenaje;
  }

  /**
   * Devuelve el encabezado de la tabla de cobro.
   * @return encabezado de la tabla
   */
  @Override
  protected String obtenerEncabezadoTabla() {
    return "Día | Fecha | Tramo | Almacenaje | Acumulado";
  }

  /**
   * Genera una fila de la tabla de cobro.
   * @param dia día de permanencia
   * @param fecha fecha correspondiente al día
   * @param tramo tramo de cobro
   * @param almacenaje monto de almacenaje
   * @param acumulado monto acumulado
   * @return fila de la tabla
   */
  @Override
  protected String generarFilaTabla(int dia, LocalDate fecha,
      String tramo, double almacenaje, double acumulado) {
    return dia + " | " + UtilFecha.formatear(fecha)
        + " | " + tramo
        + " | " + UtilFormato.formatearMonto(almacenaje)
        + " | " + UtilFormato.formatearMonto(acumulado);
  }

  /**
   * Devuelve los datos específicos del contenedor seco.
   * @return cantidad de bultos
   */
  @Override
  protected String obtenerDatosEspecificos() {
    return "Cantidad de bultos: " + cantidadBultos;
  }
}
