package programada.model;

import java.text.Collator;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

/**
 * Persona física o jurídica a cuyo nombre llegan los contenedores.
 *
 * <p>Los consignatarios solo se crean desde Terminal, que revisa antes que la
 * identificación no esté repetida. El código se genera de forma consecutiva
 * (CON-1, CON-2, ...).
 *
 * @author Bryan
 */
public class Consignatario implements Comparable<Consignatario> {

  private static int consecutivo = 1;

  /** Compara textos en español sin importar mayúsculas ni tildes. */
  private static final Collator COMPARADOR_ESPANOL = crearComparadorEspanol();

  private String codigo;
  private String identificacion;
  private String nombreRazonSocial;
  private String correoElectronico;
  private String telefono;
  private ArrayList<Contenedor> contenedores;

  /**
   * Crea un consignatario con datos ya validados y le asigna su código.
   *
   * @param identificacion número de identificación
   * @param nombreRazonSocial nombre o razón social
   * @param correoElectronico correo electrónico
   * @param telefono teléfono de ocho dígitos
   */
  Consignatario(String identificacion, String nombreRazonSocial,
      String correoElectronico, String telefono) {
    this.codigo = "CON-" + consecutivo;
    consecutivo = consecutivo + 1;
    this.identificacion = identificacion;
    this.nombreRazonSocial = nombreRazonSocial;
    this.correoElectronico = correoElectronico;
    this.telefono = telefono;
    this.contenedores = new ArrayList<Contenedor>();
  }

  private static Collator crearComparadorEspanol() {
    Collator comparador = Collator.getInstance(Locale.forLanguageTag("es-CR"));
    comparador.setStrength(Collator.PRIMARY);
    return comparador;
  }

  /**
   * Devuelve el código del consignatario.
   *
   * @return código, por ejemplo CON-1
   */
  public String getCodigo() {
    return codigo;
  }

  /**
   * Devuelve la identificación del consignatario.
   *
   * @return número de identificación
   */
  public String getIdentificacion() {
    return identificacion;
  }

  /**
   * Devuelve el nombre o razón social del consignatario.
   *
   * @return nombre o razón social
   */
  public String getNombreRazonSocial() {
    return nombreRazonSocial;
  }

  /**
   * Agrega un contenedor a la lista del consignatario. Terminal llama este método
   * después de que el contenedor aceptó al consignatario.
   *
   * @param contenedor contenedor asignado
   */
  void agregarContenedor(Contenedor contenedor) {
    if (contenedor != null && !contenedores.contains(contenedor)) {
      contenedores.add(contenedor);
    }
  }

  /**
   * Deja todos los contenedores del consignatario sin consignatario asignado
   * y vacía su lista. Se usa al eliminar el consignatario.
   */
  void liberarContenedores() {
    for (Contenedor contenedor : contenedores) {
      contenedor.quitarConsignatario();
    }
    contenedores.clear();
  }

  /**
   * Devuelve la cantidad de contenedores asignados.
   *
   * @return cantidad de contenedores
   */
  public int getCantidadContenedores() {
    return contenedores.size();
  }

  /**
   * Indica si alguno de sus contenedores ya fue despachado.
   *
   * @return true si tiene al menos un contenedor despachado
   */
  public boolean tieneContenedoresDespachados() {
    for (Contenedor contenedor : contenedores) {
      if (!contenedor.estaEnPatio()) {
        return true;
      }
    }
    return false;
  }

  /**
   * Genera el listado de sus contenedores ordenado por fecha de ingreso y, si empatan,
   * por número de contenedor. Cada contenedor incluye sus inspecciones.
   *
   * @return listado de contenedores listo para mostrar
   */
  public String generarListadoContenedores() {
    if (contenedores.isEmpty()) {
      return "El consignatario " + nombreRazonSocial + " no tiene contenedores asignados.";
    }

    String listado = "Contenedores de " + nombreRazonSocial + " ("
        + contenedores.size() + ")\n";
    int numeroEnLista = 1;
    for (Contenedor contenedor : obtenerContenedoresOrdenados()) {
      listado = listado + "\n" + numeroEnLista + ".\n"
          + contenedor.generarResumenConInspecciones();
      numeroEnLista = numeroEnLista + 1;
    }
    return listado;
  }

  /**
   * Genera el estado de cuenta a una fecha de corte. Incluye el almacenaje de cada
   * contenedor y, debajo de cada uno, sus inspecciones realizadas hasta esa fecha.
   *
   * @param corte fecha de corte
   * @return estado de cuenta listo para mostrar
   * @throws ReglaNegocioException si no se indica la fecha de corte
   */
  public String generarEstadoCuenta(LocalDate corte) throws ReglaNegocioException {
    if (corte == null) {
      throw new ReglaNegocioException("Debe indicar la fecha de corte del estado de cuenta.");
    }

    EstadoCuenta estadoCuenta = new EstadoCuenta(this, corte);
    for (Contenedor contenedor : obtenerContenedoresOrdenados()) {
      estadoCuenta.agregarCargo(contenedor);
      for (Inspeccion inspeccion : contenedor.obtenerInspeccionesOrdenadas()) {
        estadoCuenta.agregarCargo(inspeccion);
      }
    }
    return estadoCuenta.toString();
  }

  private ArrayList<Contenedor> obtenerContenedoresOrdenados() {
    ArrayList<Contenedor> copia = new ArrayList<Contenedor>(contenedores);
    Collections.sort(copia);
    return copia;
  }

  /**
   * Compara consignatarios alfabéticamente por nombre o razón social, sin importar
   * mayúsculas ni tildes. Si los nombres son iguales, desempata por código.
   *
   * @param otro consignatario con el que se compara
   * @return negativo, cero o positivo según el orden alfabético
   */
  @Override
  public int compareTo(Consignatario otro) {
    int comparacion = COMPARADOR_ESPANOL.compare(nombreRazonSocial, otro.nombreRazonSocial);
    if (comparacion == 0) {
      comparacion = codigo.compareTo(otro.codigo);
    }
    return comparacion;
  }

  /**
   * Devuelve la información general del consignatario.
   *
   * @return código, identificación, nombre, correo, teléfono y cantidad de contenedores
   */
  @Override
  public String toString() {
    return "Código: " + codigo + "\n"
        + "Identificación: " + identificacion + "\n"
        + "Nombre o razón social: " + nombreRazonSocial + "\n"
        + "Correo electrónico: " + correoElectronico + "\n"
        + "Teléfono: " + telefono + "\n"
        + "Contenedores asignados: " + contenedores.size();
  }
}
