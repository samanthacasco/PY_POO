package programada.model;

import java.time.LocalDate;
import java.util.ArrayList;
import programada.util.UtilFecha;
import programada.util.UtilFormato;

/**
 * Estado de cuenta de un consignatario a una fecha de corte.
 *
 * <p>Reúne los cargos de almacenaje de sus contenedores y los cargos de sus inspecciones.
 * Trabaja solo con la interfaz Cargo, sin preguntar de qué clase es cada uno.
 *
 * @author Bryan
 */
public class EstadoCuenta {

  private Consignatario consignatario;
  private LocalDate fechaCorte;
  private ArrayList<Cargo> cargos;

  /**
   * Crea un estado de cuenta vacío.
   *
   * @param consignatario consignatario dueño del estado de cuenta
   * @param fechaCorte fecha hasta la que se calculan los cargos
   */
  public EstadoCuenta(Consignatario consignatario, LocalDate fechaCorte) {
    this.consignatario = consignatario;
    this.fechaCorte = fechaCorte;
    this.cargos = new ArrayList<Cargo>();
  }

  /**
   * Agrega un cargo al estado de cuenta. Si el cargo todavía no existe a la fecha
   * de corte, por ejemplo una inspección posterior, no se agrega.
   *
   * @param cargo cargo que se desea agregar
   */
  public void agregarCargo(Cargo cargo) {
    if (cargo != null && cargo.generaCargoA(fechaCorte)) {
      cargos.add(cargo);
    }
  }

  /**
   * Suma los montos de todos los cargos a la fecha de corte.
   *
   * @return total a pagar
   */
  public double calcularTotal() {
    double total = 0.0;
    for (Cargo cargo : cargos) {
      total = total + cargo.calcularMonto(fechaCorte);
    }
    return total;
  }

  /**
   * Devuelve el estado de cuenta completo listo para mostrar.
   *
   * @return datos del consignatario, lista numerada de cargos y total
   */
  @Override
  public String toString() {
    String texto = "--- Estado de cuenta ---\n"
        + "Consignatario: " + consignatario.getNombreRazonSocial() + "\n"
        + "Código: " + consignatario.getCodigo() + "\n"
        + "Identificación: " + consignatario.getIdentificacion() + "\n"
        + "Fecha de corte: " + UtilFecha.formatear(fechaCorte) + "\n\n"
        + "Cargos:\n";

    if (cargos.isEmpty()) {
      texto = texto + "No hay cargos a la fecha de corte.\n";
    } else {
      int numeroCargo = 1;
      for (Cargo cargo : cargos) {
        texto = texto + numeroCargo + ". " + cargo.obtenerDescripcion(fechaCorte) + " | "
            + UtilFormato.formatearMonto(cargo.calcularMonto(fechaCorte)) + "\n";
        numeroCargo = numeroCargo + 1;
      }
    }

    return texto + "\nTotal a pagar: " + UtilFormato.formatearMonto(calcularTotal());
  }
}
