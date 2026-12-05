
package programada.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import programada.util.UtilFecha;
import programada.util.UtilFormato;

/**
 * Guarda la información y las operaciones comunes de los contenedores.
 */
public abstract class Contenedor implements Cargo, Comparable<Contenedor> {

  private String codigo;
  private String numeroContenedor;
  private int tamanoPies;
  private double pesoBrutoKg;
  private String naviera;
  private String descripcionMercancia;
  private LocalDate fechaIngreso;
  private EstadoContenedor estado;
  private LocalDate fechaDespacho;
  private Consignatario consignatario;
  private ArrayList<Inspeccion> inspecciones;

  private static final int DIAS_LIBRES = 3;
  private static final int DIA_FIN_PRIMER_TRAMO = 10;
  private static final double PRIMER_TRAMO_20 = 15.00;
  private static final double SEGUNDO_TRAMO_20 = 30.00;

  /**
   * Crea un contenedor con sus datos iniciales.
   * @param numeroContenedor número internacional del contenedor
   * @param tamanoPies tamaño en pies
   * @param pesoBrutoKg peso bruto en kilogramos
   * @param naviera nombre de la naviera
   * @param descripcionMercancia descripción de la mercancía
   * @param fechaIngreso fecha de ingreso a la terminal
   */
  protected Contenedor(String numeroContenedor, int tamanoPies,
      double pesoBrutoKg, String naviera, String descripcionMercancia,
      LocalDate fechaIngreso) {
    this.numeroContenedor = numeroContenedor;
    this.tamanoPies = tamanoPies;
    this.pesoBrutoKg = pesoBrutoKg;
    this.naviera = naviera;
    this.descripcionMercancia = descripcionMercancia;
    this.fechaIngreso = fechaIngreso;
    this.estado = EstadoContenedor.EN_PATIO;
    this.fechaDespacho = null;
    this.consignatario = null;
    this.codigo = null;
    this.inspecciones = new ArrayList<>();
  }

  /**
   * Asigna el código generado por la subclase.
   */
  void asignarCodigo() {
    this.codigo = generarCodigo();
  }

  /**
   * Devuelve el código del contenedor.
   * @return código del contenedor
   */
  public String getCodigo() {
    return codigo;
  }

  /**
   * Devuelve el número del contenedor.
   * @return número del contenedor
   */
  public String getNumeroContenedor() {
    return numeroContenedor;
  }

  /**
   * Devuelve la fecha de ingreso del contenedor.
   * @return fecha de ingreso
   */
  public LocalDate getFechaIngreso() {
    return fechaIngreso;
  }

  /**
   * Devuelve la descripción de la mercancía.
   * @return descripción de la mercancía
   */
  public String getDescripcionMercancia() {
    return descripcionMercancia;
  }

  /**
   * Indica si el contenedor sigue en el patio.
   * @return true si está en patio
   */
  public boolean estaEnPatio() {
    return estado == EstadoContenedor.EN_PATIO;
  }

  /**
   * Asigna un consignatario al contenedor.
   * @param consignatario consignatario que se desea asignar
   * @throws ReglaNegocioException si está despachado o ya tiene dueño
   */
  void asignarConsignatario(Consignatario consignatario)
      throws ReglaNegocioException {
    if (!estaEnPatio()) {
      throw new ReglaNegocioException(
          "No se puede asignar un consignatario a un contenedor despachado.");
    }

    if (this.consignatario != null) {
      throw new ReglaNegocioException(
          "El contenedor ya está asignado a "
          + this.consignatario.getNombreRazonSocial() + ".");
    }

    this.consignatario = consignatario;
  }

  /**
   * Quita el consignatario asignado al contenedor.
   */
  void quitarConsignatario() {
    this.consignatario = null;
  }

  /**
   * Registra una inspección en el contenedor.
   * @param tipo tipo de inspección
   * @param fecha fecha de la inspección
   * @param resultado resultado de la inspección
   * @param observaciones observaciones de la inspección
   * @return información de la inspección registrada
   * @throws ReglaNegocioException si no se puede registrar la inspección
   */
  public String registrarInspeccion(TipoInspeccion tipo, LocalDate fecha,
      ResultadoInspeccion resultado, String observaciones)
      throws ReglaNegocioException {
    if (!estaEnPatio()) {
      throw new ReglaNegocioException(
          "No se pueden registrar inspecciones a un contenedor despachado.");
    }

    if (fecha == null || fecha.isBefore(fechaIngreso)) {
      throw new ReglaNegocioException(
          "La fecha de inspección no puede ser anterior a la fecha de ingreso.");
    }

    if (tipo == null || resultado == null) {
      throw new ReglaNegocioException(
          "El tipo y el resultado de la inspección son obligatorios.");
    }

    if (observaciones == null || observaciones.trim().isEmpty()) {
      throw new ReglaNegocioException(
          "Las observaciones de la inspección son obligatorias.");
    }

    Inspeccion inspeccion = new Inspeccion(
        codigo, tipo, fecha, resultado, observaciones);
    inspecciones.add(inspeccion);

    return "--- Registro de inspección ---\n"
        + "Inspección registrada exitosamente.\n"
        + "Código del contenedor: " + codigo + "\n"
        + "Número de contenedor: " + numeroContenedor + "\n"
        + "Tipo de inspección: " + tipo.getTexto() + "\n"
        + "Fecha: " + UtilFecha.formatear(fecha) + "\n"
        + "Resultado: " + resultado.getTexto() + "\n"
        + "Observaciones: " + observaciones + "\n"
        + "Costo de la inspección: "
        + UtilFormato.formatearMonto(tipo.getCosto());
  }

  /**
   * Devuelve una copia de las inspecciones ordenadas por fecha.
   * @return copia ordenada de las inspecciones
   */
  ArrayList<Inspeccion> obtenerInspeccionesOrdenadas() {
    ArrayList<Inspeccion> copia = new ArrayList<>(inspecciones);
    Collections.sort(copia, Comparator.comparing(Inspeccion::getFecha));
    return copia;
  }

  /**
   * Despacha el contenedor si cumple todas las reglas.
   * @param fecha fecha de despacho
   * @return información del despacho realizado
   * @throws ReglaNegocioException si una o más reglas no se cumplen
   */
  public String despachar(LocalDate fecha) throws ReglaNegocioException {
    String errores = "";

    if (!estaEnPatio()) {
      errores += "1. El contenedor ya fue despachado.\n";
    }

    if (consignatario == null) {
      errores += "2. El contenedor no tiene un consignatario asignado.\n";
    }

    Inspeccion ultimaInspeccion = null;

    for (Inspeccion inspeccion : inspecciones) {
      if (ultimaInspeccion == null
          || !inspeccion.getFecha().isBefore(ultimaInspeccion.getFecha())) {
        ultimaInspeccion = inspeccion;
      }
    }

    if (fecha == null || fecha.isBefore(fechaIngreso)
        || (ultimaInspeccion != null
        && fecha.isBefore(ultimaInspeccion.getFecha()))) {
      errores += "3. La fecha de despacho no puede ser anterior "
          + "a la fecha de ingreso ni a la inspección más reciente.\n";
    }

    if (ultimaInspeccion != null
        && ultimaInspeccion.getResultado()
        == ResultadoInspeccion.NO_CONFORME) {
      errores += "4. La inspección más reciente tiene resultado no conforme.\n";
    }

    errores += validarReglaEspecificaDespacho();

    if (!errores.isEmpty()) {
      throw new ReglaNegocioException(errores.trim());
    }

    estado = EstadoContenedor.DESPACHADO;
    fechaDespacho = fecha;

    return "--- Despacho de contenedor ---\n"
        + "El contenedor fue despachado exitosamente.\n"
        + "Código del contenedor: " + codigo + "\n"
        + "Número de contenedor: " + numeroContenedor + "\n"
        + "Tipo: " + obtenerTipo() + "\n"
        + "Consignatario: " + consignatario.getNombreRazonSocial() + "\n"
        + "Fecha de ingreso: " + UtilFecha.formatear(fechaIngreso) + "\n"
        + "Fecha de despacho: " + UtilFecha.formatear(fechaDespacho) + "\n"
        + "Días de permanencia: " + calcularDiasPermanencia(fechaDespacho)
        + "\n"
        + "Cobro total: "
        + UtilFormato.formatearMonto(calcularCobroTotal(fechaDespacho));
  }

  /**
   * Calcula los días de permanencia del contenedor.
   * @param corte fecha hasta la que se calcula
   * @return cantidad de días de permanencia
   */
  public int calcularDiasPermanencia(LocalDate corte) {
    if (corte == null) {
      return 0;
    }

    LocalDate ultimoDia = corte;

    if (estado == EstadoContenedor.DESPACHADO
        && fechaDespacho != null && fechaDespacho.isBefore(corte)) {
      ultimoDia = fechaDespacho;
    }

    if (ultimoDia.isBefore(fechaIngreso)) {
      return 0;
    }

    return (int) UtilFecha.contarDiasEntre(fechaIngreso, ultimoDia) + 1;
  }

  /**
   * Calcula el cobro total del contenedor.
   * @param corte fecha hasta la que se calcula el cobro
   * @return monto total del cobro
   */
  public final double calcularCobroTotal(LocalDate corte) {
    if (corte == null || corte.isBefore(fechaIngreso)) {
      return 0.0;
    }

    int dias = calcularDiasPermanencia(corte);
    double total = 0.0;

    for (int dia = 1; dia <= dias; dia++) {
      double almacenaje = calcularAlmacenajeDelDia(dia);
      total += calcularCobroDiario(dia, almacenaje);
    }

    return total;
  }

  /**
   * Genera la tabla de cobro del contenedor.
   * @param corte fecha hasta la que se calcula el cobro
   * @return tabla de cobro completa
   * @throws ReglaNegocioException si la fecha es anterior al ingreso
   */
  public String generarTablaCobro(LocalDate corte)
      throws ReglaNegocioException {
    if (corte == null || corte.isBefore(fechaIngreso)) {
      throw new ReglaNegocioException(
          "La fecha de corte no puede ser anterior a la fecha de ingreso.");
    }

    int dias = calcularDiasPermanencia(corte);
    double acumulado = 0.0;
    String tabla = obtenerEncabezadoTabla() + "\n";

    for (int dia = 1; dia <= dias; dia++) {
      LocalDate fecha = fechaIngreso.plusDays(dia - 1);
      String tramo = obtenerTramo(dia);
      double almacenaje = calcularAlmacenajeDelDia(dia);
      double cobroDiario = calcularCobroDiario(dia, almacenaje);

      acumulado += cobroDiario;

      tabla += generarFilaTabla(
          dia, fecha, tramo, almacenaje, acumulado) + "\n";
    }

    return tabla;
  }

  /**
   * Genera la información detallada del contenedor.
   * @param corte fecha hasta la que se calcula el cobro
   * @return información detallada del contenedor
   */
  public String generarInformacionDetallada(LocalDate corte) {
    String informacion = "--- Información detallada del contenedor ---\n"
        + "Código: " + codigo + "\n"
        + "Tipo: " + obtenerTipo() + "\n"
        + "Número de contenedor: " + numeroContenedor + "\n"
        + "Tamaño: " + tamanoPies + " pies\n"
        + "Peso bruto: " + pesoBrutoKg + " kg\n"
        + "Naviera: " + naviera + "\n"
        + "Descripción de la mercancía: " + descripcionMercancia + "\n"
        + "Fecha de ingreso: " + UtilFecha.formatear(fechaIngreso) + "\n"
        + "Datos específicos: " + obtenerDatosEspecificos() + "\n"
        + "Estado: " + estado.getTexto() + "\n";

    if (fechaDespacho != null) {
      informacion += "Fecha de despacho: "
          + UtilFecha.formatear(fechaDespacho) + "\n";
    }

    if (consignatario == null) {
      informacion += "Consignatario: Sin asignar\n";
    } else {
      informacion += "Consignatario: "
          + consignatario.getNombreRazonSocial() + "\n";
    }

    informacion += "\nInspecciones:\n";

    if (inspecciones.isEmpty()) {
      informacion += "No hay inspecciones registradas.\n";
    } else {
      for (Inspeccion inspeccion : obtenerInspeccionesOrdenadas()) {
        informacion += inspeccion.toString() + "\n";
      }
    }

    try {
      informacion += "\nTabla de cobro:\n" + generarTablaCobro(corte);
    } catch (ReglaNegocioException excepcion) {
      informacion += excepcion.getMessage();
    }

    return informacion;
  }

  /**
   * Genera una línea con los datos del contenedor.
   * @return línea con los datos del contenedor
   */
  public String generarLineaListado() {
    return codigo + " | " + obtenerTipo() + " | " + numeroContenedor
        + " | " + UtilFecha.formatear(fechaIngreso);
  }

  /**
   * Genera un resumen del contenedor y sus inspecciones.
   * @return resumen del contenedor
   */
  public String generarResumenConInspecciones() {
    String resumen = "Código: " + codigo + "\n"
        + "Tipo: " + obtenerTipo() + "\n"
        + "Número de contenedor: " + numeroContenedor + "\n"
        + "Tamaño: " + tamanoPies + " pies\n"
        + "Descripción: " + descripcionMercancia + "\n"
        + "Estado: " + estado.getTexto() + "\n"
        + "Fecha de ingreso: " + UtilFecha.formatear(fechaIngreso) + "\n"
        + "Inspecciones:\n";

    if (inspecciones.isEmpty()) {
      resumen += "No hay inspecciones registradas.\n";
    } else {
      for (Inspeccion inspeccion : obtenerInspeccionesOrdenadas()) {
        resumen += inspeccion.toString() + "\n";
      }
    }

    return resumen;
  }

  /**
   * Devuelve la información general del contenedor.
   * @return información del contenedor
   */
  @Override
  public String toString() {
    return "Código: " + codigo + "\n"
        + "Tipo: " + obtenerTipo() + "\n"
        + "Número de contenedor: " + numeroContenedor + "\n"
        + "Tamaño: " + tamanoPies + " pies\n"
        + "Peso bruto: " + pesoBrutoKg + " kg\n"
        + "Naviera: " + naviera + "\n"
        + "Descripción de la mercancía: " + descripcionMercancia + "\n"
        + "Fecha de ingreso: " + UtilFecha.formatear(fechaIngreso) + "\n"
        + "Datos específicos: " + obtenerDatosEspecificos() + "\n"
        + "Estado: " + estado.getTexto();
  }

  /**
   * Compara contenedores por fecha de ingreso y número.
   * @param otro contenedor con el que se compara
   * @return resultado de la comparación
   */
  @Override
  public int compareTo(Contenedor otro) {
    int comparacion = fechaIngreso.compareTo(otro.fechaIngreso);

    if (comparacion == 0) {
      comparacion = numeroContenedor.compareTo(otro.numeroContenedor);
    }

    return comparacion;
  }

  /**
   * Indica si el contenedor genera un cargo a la fecha de corte.
   * @param fechaCorte fecha de corte
   * @return true si genera un cargo
   */
  @Override
  public boolean generaCargoA(LocalDate fechaCorte) {
    return fechaCorte != null && !fechaIngreso.isAfter(fechaCorte);
  }

  /**
   * Devuelve la descripción del cargo del contenedor.
   * @param fechaCorte fecha de corte
   * @return descripción del cargo
   */
  @Override
  public String obtenerDescripcion(LocalDate fechaCorte) {
    return "Almacenaje del contenedor " + codigo;
  }

  /**
   * Calcula el monto del cargo del contenedor.
   * @param fechaCorte fecha de corte
   * @return monto del cargo
   */
  @Override
  public double calcularMonto(LocalDate fechaCorte) {
    return calcularCobroTotal(fechaCorte);
  }

  /**
   * Calcula el almacenaje de un día según el tamaño y el tramo.
   * @param dia día de permanencia
   * @return monto de almacenaje del día
   */
  protected final double calcularAlmacenajeDelDia(int dia) {
    if (dia <= DIAS_LIBRES) {
      return 0.0;
    }

    double tarifa;

    if (dia <= DIA_FIN_PRIMER_TRAMO) {
      tarifa = PRIMER_TRAMO_20;
    } else {
      tarifa = SEGUNDO_TRAMO_20;
    }

    if (tamanoPies == 40) {
      tarifa *= 2;
    }

    return tarifa;
  }

  /**
   * Devuelve el tramo correspondiente al día de permanencia.
   * @param dia día de permanencia
   * @return nombre del tramo
   */
  protected final String obtenerTramo(int dia) {
    if (dia <= DIAS_LIBRES) {
      return "Días libres";
    }

    if (dia <= DIA_FIN_PRIMER_TRAMO) {
      return "Tramo 1";
    }

    return "Tramo 2";
  }

  /**
   * Indica si existe una inspección física conforme.
   * @return true si existe una inspección física conforme
   */
  protected boolean tieneInspeccionFisicaConforme() {
    for (Inspeccion inspeccion : inspecciones) {
      if (inspeccion.getTipo() == TipoInspeccion.FISICA
          && inspeccion.getResultado() == ResultadoInspeccion.CONFORME) {
        return true;
      }
    }

    return false;
  }

  /**
   * Valida las reglas adicionales de despacho de cada tipo.
   * @return mensaje de error o texto vacío si no hay incumplimientos
   */
  protected String validarReglaEspecificaDespacho() {
    return "";
  }

  /**
   * Devuelve el tipo de contenedor.
   * @return tipo de contenedor
   */
  protected abstract String obtenerTipo();

  /**
   * Genera el código del contenedor.
   * @return código generado
   */
  protected abstract String generarCodigo();

  /**
   * Calcula el cobro diario según el tipo de contenedor.
   * @param dia día de permanencia
   * @param almacenaje monto de almacenaje del día
   * @return cobro total del día
   */
  protected abstract double calcularCobroDiario(int dia, double almacenaje);

  /**
   * Devuelve el encabezado de la tabla de cobro.
   * @return encabezado de la tabla
   */
  protected abstract String obtenerEncabezadoTabla();

  /**
   * Genera una fila de la tabla de cobro.
   * @param dia día de permanencia
   * @param fecha fecha correspondiente al día
   * @param tramo tramo de cobro
   * @param almacenaje monto de almacenaje
   * @param acumulado monto acumulado
   * @return fila de la tabla
   */
  protected abstract String generarFilaTabla(int dia, LocalDate fecha,
      String tramo, double almacenaje, double acumulado);

  /**
   * Devuelve los datos específicos del tipo de contenedor.
   * @return datos específicos
   */
  protected abstract String obtenerDatosEspecificos();
}
