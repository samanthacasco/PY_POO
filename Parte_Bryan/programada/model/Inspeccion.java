package programada.model;

import java.time.LocalDate;
import programada.util.UtilFecha;
import programada.util.UtilFormato;

/**
 * Inspección realizada a un contenedor mientras está en el patio.
 *
 * <p>Las inspecciones solo se crean desde Contenedor, que revisa las reglas antes
 * de registrarlas. Cada inspección es un cargo para el consignatario del contenedor.
 *
 * @author Bryan
 */
public class Inspeccion implements Cargo {

  private String codigoContenedor;
  private TipoInspeccion tipo;
  private LocalDate fecha;
  private ResultadoInspeccion resultado;
  private String observaciones;

  /**
   * Crea una inspección con datos ya revisados por Contenedor.
   *
   * @param codigoContenedor código del contenedor inspeccionado, por ejemplo SEC-1
   * @param tipo tipo de inspección
   * @param fecha fecha en que se realizó la inspección
   * @param resultado resultado de la inspección
   * @param observaciones observaciones de la persona inspectora
   */
  Inspeccion(String codigoContenedor, TipoInspeccion tipo, LocalDate fecha,
      ResultadoInspeccion resultado, String observaciones) {
    this.codigoContenedor = codigoContenedor;
    this.tipo = tipo;
    this.fecha = fecha;
    this.resultado = resultado;
    this.observaciones = observaciones.trim();
  }

  /**
   * Devuelve el código del contenedor inspeccionado.
   *
   * @return código del contenedor
   */
  public String getCodigoContenedor() {
    return codigoContenedor;
  }

  /**
   * Devuelve el tipo de inspección.
   *
   * @return tipo de inspección
   */
  public TipoInspeccion getTipo() {
    return tipo;
  }

  /**
   * Devuelve la fecha de la inspección.
   *
   * @return fecha de la inspección
   */
  public LocalDate getFecha() {
    return fecha;
  }

  /**
   * Devuelve el resultado de la inspección.
   *
   * @return resultado de la inspección
   */
  public ResultadoInspeccion getResultado() {
    return resultado;
  }

  /**
   * Devuelve las observaciones de la inspección.
   *
   * @return observaciones
   */
  public String getObservaciones() {
    return observaciones;
  }

  /**
   * La inspección se cobra si se realizó en la fecha de corte o antes.
   *
   * @param fechaCorte fecha de corte del estado de cuenta
   * @return true si la inspección se realizó a más tardar en la fecha de corte
   */
  @Override
  public boolean generaCargoA(LocalDate fechaCorte) {
    return fechaCorte != null && !fecha.isAfter(fechaCorte);
  }

  /**
   * Describe la inspección como cargo.
   *
   * @param fechaCorte fecha de corte del estado de cuenta
   * @return descripción, por ejemplo "Inspección física del contenedor PEL-1 (05/03/2026)"
   */
  @Override
  public String obtenerDescripcion(LocalDate fechaCorte) {
    return "Inspección " + tipo.getTexto().toLowerCase() + " del contenedor "
        + codigoContenedor + " (" + UtilFecha.formatear(fecha) + ")";
  }

  /**
   * Calcula el monto de la inspección, que es el costo de su tipo.
   *
   * @param fechaCorte fecha de corte del estado de cuenta
   * @return costo del tipo de inspección, o 0 si todavía no se había realizado
   */
  @Override
  public double calcularMonto(LocalDate fechaCorte) {
    if (!generaCargoA(fechaCorte)) {
      return 0.0;
    }
    return tipo.getCosto();
  }

  /**
   * Devuelve una línea con los datos de la inspección.
   *
   * @return fecha, tipo, resultado, costo y observaciones separados por barras
   */
  @Override
  public String toString() {
    return UtilFecha.formatear(fecha) + " | " + tipo.getTexto() + " | "
        + resultado.getTexto() + " | " + UtilFormato.formatearMonto(tipo.getCosto())
        + " | " + observaciones;
  }
}
