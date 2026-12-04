package programada.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Oficina central de la terminal portuaria.
 *
 * <p>Es la única clase del modelo que usan las vistas. Guarda la lista global de
 * contenedores y la lista de consignatarios, busca los objetos, garantiza las reglas
 * del negocio y devuelve el texto listo para mostrar. Cuando una regla no se cumple,
 * lanza una ReglaNegocioException con el mensaje para la persona usuaria.
 *
 * <p>Recibe cualquier tipo de Contenedor, por eso un tipo nuevo de contenedor
 * no obliga a modificar esta clase.
 *
 * @author Samantha Casco Delgado
 */
public class Terminal {

  private ArrayList<Consignatario> consignatarios;
  private ArrayList<Contenedor> contenedores;

  /**
   * Crea la terminal sin consignatarios ni contenedores registrados.
   */
  public Terminal() {
    consignatarios = new ArrayList<Consignatario>();
    contenedores = new ArrayList<Contenedor>();
  }

  /**
   * Funcionalidad 1: registra un consignatario nuevo.
   *
   * @param identificacion número de identificación del consignatario
   * @param nombreRazonSocial nombre o razón social
   * @param correoElectronico correo electrónico con formato ya validado
   * @param telefono teléfono de ocho dígitos ya validado
   * @return mensaje de éxito con el código asignado
   * @throws ReglaNegocioException si ya existe un consignatario con esa identificación
   */
  public String registrarConsignatario(String identificacion, String nombreRazonSocial,
      String correoElectronico, String telefono) throws ReglaNegocioException {
    if (buscarConsignatario(identificacion) != null) {
      throw new ReglaNegocioException("Ya existe un consignatario registrado con la identificación "
          + identificacion + ".");
    }
    Consignatario nuevoConsignatario =
        new Consignatario(identificacion, nombreRazonSocial, correoElectronico, telefono);
    consignatarios.add(nuevoConsignatario);
    return "Consignatario registrado exitosamente y se ha asignado el siguiente código:\n"
        + nuevoConsignatario.getCodigo();
  }

  /**
   * Funcionalidad 2: consulta un consignatario por su identificación.
   *
   * @param identificacion número de identificación del consignatario
   * @return la información del consignatario
   * @throws ReglaNegocioException si no existe un consignatario con esa identificación
   */
  public String consultarConsignatario(String identificacion) throws ReglaNegocioException {
    return obtenerConsignatarioRegistrado(identificacion).toString();
  }

  /**
   * Funcionalidades 3, 4 y 5: registra un contenedor de cualquier tipo en la lista global.
   * El código se asigna solo después de revisar que el número no esté repetido,
   * para no gastar consecutivos.
   *
   * @param nuevoContenedor contenedor creado por la vista con datos ya validados
   * @return mensaje de éxito con la información completa del contenedor
   * @throws ReglaNegocioException si el número de contenedor ya existe
   */
  public String registrarContenedor(Contenedor nuevoContenedor) throws ReglaNegocioException {
    if (existeNumeroContenedor(nuevoContenedor.getNumeroContenedor())) {
      throw new ReglaNegocioException("Ya existe un contenedor registrado con el número "
          + nuevoContenedor.getNumeroContenedor() + ".");
    }
    nuevoContenedor.asignarCodigo();
    contenedores.add(nuevoContenedor);
    return nuevoContenedor.obtenerTipo() + " registrado exitosamente.\n" + nuevoContenedor;
  }

  /**
   * Funcionalidad 6: asigna un contenedor a un consignatario.
   *
   * @param identificacion identificación del consignatario
   * @param codigoContenedor código del contenedor, por ejemplo SEC-1
   * @return resumen de la asignación
   * @throws ReglaNegocioException si alguno no existe, si el contenedor ya tiene
   *     consignatario o si ya fue despachado
   */
  public String asignarContenedor(String identificacion, String codigoContenedor)
      throws ReglaNegocioException {
    Consignatario consignatario = buscarConsignatario(identificacion);
    Contenedor contenedor = buscarContenedor(codigoContenedor);
    if (consignatario == null && contenedor == null) {
      throw new ReglaNegocioException("No existe un consignatario con la identificación "
          + identificacion + " ni un contenedor con el código " + codigoContenedor + ".");
    }
    if (consignatario == null) {
      throw new ReglaNegocioException(crearMensajeConsignatarioInexistente(identificacion));
    }
    if (contenedor == null) {
      throw new ReglaNegocioException(crearMensajeContenedorInexistente(codigoContenedor));
    }
    contenedor.asignarConsignatario(consignatario);
    consignatario.agregarContenedor(contenedor);
    return "El contenedor fue asignado exitosamente.\n"
        + "Consignatario: " + consignatario.getNombreRazonSocial() + "\n"
        + "Código del consignatario: " + consignatario.getCodigo() + "\n\n"
        + "Contenedor asignado: " + contenedor.getCodigo() + "\n"
        + "Tipo: " + contenedor.obtenerTipo() + "\n"
        + "Número de contenedor: " + contenedor.getNumeroContenedor() + "\n"
        + "Descripción de la mercancía: " + contenedor.getDescripcionMercancia();
  }

  /**
   * Funcionalidad 7: registra una inspección en un contenedor.
   *
   * @param codigoContenedor código del contenedor inspeccionado
   * @param tipo tipo de inspección
   * @param fechaInspeccion fecha de la inspección
   * @param resultado resultado de la inspección
   * @param observaciones observaciones de la inspección
   * @return información de la inspección registrada, con su costo
   * @throws ReglaNegocioException si el contenedor no existe, ya fue despachado
   *     o la fecha es anterior a su ingreso
   */
  public String registrarInspeccion(String codigoContenedor, TipoInspeccion tipo,
      LocalDate fechaInspeccion, ResultadoInspeccion resultado, String observaciones)
      throws ReglaNegocioException {
    Contenedor contenedor = obtenerContenedorRegistrado(codigoContenedor);
    return contenedor.registrarInspeccion(tipo, fechaInspeccion, resultado, observaciones);
  }

  /**
   * Funcionalidad 8: consulta la tabla de cobro de un contenedor a una fecha de corte.
   *
   * @param codigoContenedor código del contenedor
   * @param fechaCorte fecha hasta la que se calcula el cobro
   * @return la tabla de cobro completa
   * @throws ReglaNegocioException si el contenedor no existe
   *     o la fecha de corte es anterior a su ingreso
   */
  public String consultarTablaCobro(String codigoContenedor, LocalDate fechaCorte)
      throws ReglaNegocioException {
    return obtenerContenedorRegistrado(codigoContenedor).generarTablaCobro(fechaCorte);
  }

  /**
   * Funcionalidad 9: consulta la información detallada de un contenedor.
   *
   * @param codigoContenedor código del contenedor
   * @param fechaCorte fecha de corte para la tabla de cobro
   * @return la información detallada del contenedor
   * @throws ReglaNegocioException si el contenedor no existe
   */
  public String consultarContenedor(String codigoContenedor, LocalDate fechaCorte)
      throws ReglaNegocioException {
    return obtenerContenedorRegistrado(codigoContenedor).generarInformacionDetallada(fechaCorte);
  }

  /**
   * Funcionalidad 10: despacha un contenedor.
   *
   * @param codigoContenedor código del contenedor
   * @param fechaDespacho fecha en que sale de la terminal
   * @return resumen del despacho
   * @throws ReglaNegocioException si el contenedor no existe o no cumple las reglas de despacho
   */
  public String despacharContenedor(String codigoContenedor, LocalDate fechaDespacho)
      throws ReglaNegocioException {
    return obtenerContenedorRegistrado(codigoContenedor).despachar(fechaDespacho);
  }

  /**
   * Funcionalidad 11: consulta los contenedores asignados a un consignatario.
   *
   * @param identificacion identificación del consignatario
   * @return listado de contenedores ordenado por fecha de ingreso
   * @throws ReglaNegocioException si el consignatario no existe
   */
  public String consultarContenedoresDeConsignatario(String identificacion)
      throws ReglaNegocioException {
    return obtenerConsignatarioRegistrado(identificacion).generarListadoContenedores();
  }

  /**
   * Funcionalidad 12: consulta el estado de cuenta de un consignatario.
   *
   * @param identificacion identificación del consignatario
   * @param fechaCorte fecha de corte del estado de cuenta
   * @return el estado de cuenta con todos sus cargos
   * @throws ReglaNegocioException si el consignatario no existe
   */
  public String consultarEstadoCuenta(String identificacion, LocalDate fechaCorte)
      throws ReglaNegocioException {
    return obtenerConsignatarioRegistrado(identificacion).generarEstadoCuenta(fechaCorte);
  }

  /**
   * Funcionalidad 13: lista los contenedores en patio por fecha de ingreso y,
   * si empatan, por número de contenedor.
   *
   * @return el listado de contenedores en patio
   */
  public String listarContenedoresEnPatio() {
    ArrayList<Contenedor> contenedoresEnPatio = new ArrayList<Contenedor>();
    for (Contenedor contenedor : contenedores) {
      if (contenedor.estaEnPatio()) {
        contenedoresEnPatio.add(contenedor);
      }
    }
    if (contenedoresEnPatio.isEmpty()) {
      return "No hay contenedores en patio.";
    }
    Collections.sort(contenedoresEnPatio);
    String listado = "Contenedores en patio\n";
    int numeroEnLista = 1;
    for (Contenedor contenedor : contenedoresEnPatio) {
      listado = listado + "\n" + numeroEnLista + ". " + contenedor.generarLineaListado() + "\n";
      numeroEnLista = numeroEnLista + 1;
    }
    return listado;
  }

  /**
   * Funcionalidad 14: lista los consignatarios en orden alfabético por nombre o razón social.
   *
   * @return el listado de consignatarios
   */
  public String listarConsignatarios() {
    if (consignatarios.isEmpty()) {
      return "No hay consignatarios registrados.";
    }
    ArrayList<Consignatario> consignatariosOrdenados = new ArrayList<Consignatario>(consignatarios);
    Collections.sort(consignatariosOrdenados);
    String listado = "Consignatarios registrados\n";
    int numeroEnLista = 1;
    for (Consignatario consignatario : consignatariosOrdenados) {
      listado = listado + "\n" + numeroEnLista + ".\n" + consignatario + "\n";
      numeroEnLista = numeroEnLista + 1;
    }
    return listado;
  }

  /**
   * Funcionalidad 15, primer paso: revisa si un consignatario se puede eliminar y devuelve
   * su información para que la vista pida la confirmación.
   *
   * @param identificacion identificación del consignatario
   * @return la información del consignatario que se desea eliminar
   * @throws ReglaNegocioException si no existe o si tiene contenedores despachados
   */
  public String verificarEliminacion(String identificacion) throws ReglaNegocioException {
    Consignatario consignatario = obtenerConsignatarioRegistrado(identificacion);
    exigirQueSePuedaEliminar(consignatario);
    return consignatario.toString();
  }

  /**
   * Funcionalidad 15, segundo paso: elimina el consignatario ya confirmado. Sus contenedores
   * en patio siguen en la lista global, pero quedan sin consignatario asignado.
   *
   * @param identificacion identificación del consignatario
   * @return mensaje que confirma la eliminación
   * @throws ReglaNegocioException si no existe o si tiene contenedores despachados
   */
  public String eliminarConsignatario(String identificacion) throws ReglaNegocioException {
    Consignatario consignatario = obtenerConsignatarioRegistrado(identificacion);
    exigirQueSePuedaEliminar(consignatario);
    consignatario.liberarContenedores();
    consignatarios.remove(consignatario);
    return "El consignatario " + consignatario.getNombreRazonSocial() + " ("
        + consignatario.getCodigo() + ") fue eliminado.\n"
        + "Sus contenedores permanecen registrados en el sistema sin consignatario asignado.";
  }

  private void exigirQueSePuedaEliminar(Consignatario consignatario)
      throws ReglaNegocioException {
    if (consignatario.tieneContenedoresDespachados()) {
      throw new ReglaNegocioException("No se puede eliminar al consignatario "
          + consignatario.getNombreRazonSocial() + " (" + consignatario.getCodigo()
          + ") porque tiene contenedores despachados,"
          + " que forman parte del historial de la terminal.");
    }
  }

  private Consignatario obtenerConsignatarioRegistrado(String identificacion)
      throws ReglaNegocioException {
    Consignatario consignatario = buscarConsignatario(identificacion);
    if (consignatario == null) {
      throw new ReglaNegocioException(crearMensajeConsignatarioInexistente(identificacion));
    }
    return consignatario;
  }

  private Contenedor obtenerContenedorRegistrado(String codigoContenedor)
      throws ReglaNegocioException {
    Contenedor contenedor = buscarContenedor(codigoContenedor);
    if (contenedor == null) {
      throw new ReglaNegocioException(crearMensajeContenedorInexistente(codigoContenedor));
    }
    return contenedor;
  }

  private Consignatario buscarConsignatario(String identificacion) {
    for (Consignatario consignatario : consignatarios) {
      if (consignatario.getIdentificacion().equals(identificacion)) {
        return consignatario;
      }
    }
    return null;
  }

  private Contenedor buscarContenedor(String codigoContenedor) {
    for (Contenedor contenedor : contenedores) {
      if (contenedor.getCodigo().equalsIgnoreCase(codigoContenedor)) {
        return contenedor;
      }
    }
    return null;
  }

  private boolean existeNumeroContenedor(String numeroContenedor) {
    for (Contenedor contenedor : contenedores) {
      if (contenedor.getNumeroContenedor().equals(numeroContenedor)) {
        return true;
      }
    }
    return false;
  }

  private String crearMensajeConsignatarioInexistente(String identificacion) {
    return "No existe un consignatario registrado con la identificación " + identificacion + ".";
  }

  private String crearMensajeContenedorInexistente(String codigoContenedor) {
    return "No existe un contenedor registrado con el código " + codigoContenedor + ".";
  }
}
