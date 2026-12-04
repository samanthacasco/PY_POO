package programada.view.cli;

import java.time.LocalDate;
import java.util.Scanner;
import programada.model.Contenedor;
import programada.model.ContenedorPeligroso;
import programada.model.ContenedorRefrigerado;
import programada.model.ContenedorSeco;
import programada.model.ReglaNegocioException;
import programada.model.ResultadoInspeccion;
import programada.model.Terminal;
import programada.model.TipoInspeccion;
import programada.util.UtilFecha;
import programada.validacion.ValidadorEntrada;

/**
 * Vista de consola (CLI) de la terminal portuaria.
 *
 * <p>Pide los datos, los revisa con ValidadorEntrada, llama un método de Terminal
 * y muestra el texto que Terminal devuelve.
 *
 * @author Samantha Casco Delgado
 */
public class CLIPrincipalTerminal {

  private static final int OPCION_SALIR = 16;
  private static final int TIPO_SECO = 3;
  private static final int TIPO_REFRIGERADO = 4;
  private static final int TIPO_PELIGROSO = 5;

  private Terminal terminal;
  private Scanner lector;

  /**
   * Crea la vista de consola con una terminal vacía.
   */
  public CLIPrincipalTerminal() {
    terminal = new Terminal();
    lector = new Scanner(System.in);
  }

  /**
   * Punto de entrada de la vista de consola.
   *
   * @param argumentos no se utilizan
   */
  public static void main(String[] argumentos) {
    CLIPrincipalTerminal vistaConsola = new CLIPrincipalTerminal();
    vistaConsola.iniciar();
  }

  /**
   * Muestra el menú y ejecuta opciones hasta que la persona usuaria elige Salir.
   */
  public void iniciar() {
    int opcionElegida = 0;
    while (opcionElegida != OPCION_SALIR) {
      mostrarMenu();
      opcionElegida = pedirOpcion("Elija una opción", OPCION_SALIR);
      try {
        ejecutarOpcion(opcionElegida);
      } catch (ReglaNegocioException error) {
        System.out.println();
        System.out.println(error.getMessage());
      }
    }
    System.out.println("Gracias por usar el sistema de la terminal portuaria.");
  }

  private void mostrarMenu() {
    System.out.println();
    System.out.println("===== Terminal portuaria =====");
    System.out.println("1. Registrar consignatario");
    System.out.println("2. Consultar consignatario por identificación");
    System.out.println("3. Registrar contenedor seco");
    System.out.println("4. Registrar contenedor refrigerado");
    System.out.println("5. Registrar contenedor de carga peligrosa");
    System.out.println("6. Asignar contenedor a consignatario");
    System.out.println("7. Registrar inspección a un contenedor");
    System.out.println("8. Consultar tabla de cobro de un contenedor");
    System.out.println("9. Consultar información detallada de un contenedor");
    System.out.println("10. Despachar contenedor");
    System.out.println("11. Consultar contenedores de un consignatario");
    System.out.println("12. Consultar estado de cuenta de un consignatario");
    System.out.println("13. Listar contenedores en patio");
    System.out.println("14. Listar consignatarios alfabéticamente");
    System.out.println("15. Eliminar consignatario");
    System.out.println("16. Salir");
  }

  private void ejecutarOpcion(int opcionElegida) throws ReglaNegocioException {
    if (opcionElegida == 1) {
      registrarConsignatario();
    } else if (opcionElegida == 2) {
      consultarConsignatario();
    } else if (opcionElegida == TIPO_SECO || opcionElegida == TIPO_REFRIGERADO
        || opcionElegida == TIPO_PELIGROSO) {
      registrarContenedor(opcionElegida);
    } else if (opcionElegida == 6) {
      asignarContenedor();
    } else if (opcionElegida == 7) {
      registrarInspeccion();
    } else if (opcionElegida == 8) {
      consultarTablaCobro();
    } else if (opcionElegida == 9) {
      consultarContenedor();
    } else if (opcionElegida == 10) {
      despacharContenedor();
    } else if (opcionElegida == 11) {
      consultarContenedoresDeConsignatario();
    } else if (opcionElegida == 12) {
      consultarEstadoCuenta();
    } else if (opcionElegida == 13) {
      mostrarTitulo("Contenedores en patio");
      System.out.println(terminal.listarContenedoresEnPatio());
    } else if (opcionElegida == 14) {
      mostrarTitulo("Consignatarios alfabéticamente");
      System.out.println(terminal.listarConsignatarios());
    } else if (opcionElegida == 15) {
      eliminarConsignatario();
    }
  }

  private void registrarConsignatario() throws ReglaNegocioException {
    mostrarTitulo("Registro de consignatario");
    String identificacion = pedirTextoObligatorio("Número de identificación");
    String nombreRazonSocial = pedirTextoObligatorio("Nombre o razón social");

    String correoElectronico = pedirDato("Correo electrónico");
    while (!ValidadorEntrada.esCorreoValido(correoElectronico)) {
      correoElectronico = pedirDeNuevo("Correo electrónico", ValidadorEntrada.MENSAJE_CORREO);
    }

    String telefono = pedirDato("Teléfono");
    while (!ValidadorEntrada.esTelefonoValido(telefono)) {
      telefono = pedirDeNuevo("Teléfono", ValidadorEntrada.MENSAJE_TELEFONO);
    }

    System.out.println(terminal.registrarConsignatario(
        identificacion, nombreRazonSocial, correoElectronico, telefono));
  }

  private void consultarConsignatario() throws ReglaNegocioException {
    mostrarTitulo("Consulta de consignatario");
    String identificacion = pedirTextoObligatorio("Número de identificación");
    System.out.println(terminal.consultarConsignatario(identificacion));
  }

  private void registrarContenedor(int tipoContenedor) throws ReglaNegocioException {
    if (tipoContenedor == TIPO_SECO) {
      mostrarTitulo("Registro de contenedor seco");
    } else if (tipoContenedor == TIPO_REFRIGERADO) {
      mostrarTitulo("Registro de contenedor refrigerado");
    } else {
      mostrarTitulo("Registro de contenedor de carga peligrosa");
    }

    String numeroContenedor = pedirDato("Número de contenedor");
    while (!ValidadorEntrada.esNumeroContenedorValido(numeroContenedor)) {
      numeroContenedor = pedirDeNuevo("Número de contenedor",
          ValidadorEntrada.MENSAJE_NUMERO_CONTENEDOR);
    }

    String tamanoEscrito = pedirDato("Tamaño en pies (20 o 40)");
    while (!ValidadorEntrada.esTamanoValido(tamanoEscrito)) {
      tamanoEscrito = pedirDeNuevo("Tamaño en pies (20 o 40)", ValidadorEntrada.MENSAJE_TAMANO);
    }
    int tamanoPies = Integer.parseInt(tamanoEscrito);

    String pesoBrutoEscrito = pedirDato("Peso bruto en kg");
    while (!ValidadorEntrada.esPesoValido(pesoBrutoEscrito, tamanoPies)) {
      pesoBrutoEscrito = pedirDeNuevo("Peso bruto en kg", ValidadorEntrada.MENSAJE_PESO);
    }
    double pesoBrutoKg = Double.parseDouble(pesoBrutoEscrito);

    String naviera = pedirTextoObligatorio("Naviera");
    String descripcionMercancia = pedirTextoObligatorio("Descripción de la mercancía");
    LocalDate fechaIngreso = pedirFecha("Fecha de ingreso");

    Contenedor nuevoContenedor;
    if (tipoContenedor == TIPO_SECO) {
      String cantidadBultosEscrita = pedirDato("Cantidad de bultos");
      while (!ValidadorEntrada.esEnteroPositivo(cantidadBultosEscrita)) {
        cantidadBultosEscrita = pedirDeNuevo("Cantidad de bultos", ValidadorEntrada.MENSAJE_BULTOS);
      }
      nuevoContenedor = new ContenedorSeco(numeroContenedor, tamanoPies, pesoBrutoKg,
          naviera, descripcionMercancia, fechaIngreso, Integer.parseInt(cantidadBultosEscrita));
    } else if (tipoContenedor == TIPO_REFRIGERADO) {
      String temperaturaEscrita = pedirDato("Temperatura de consigna en grados Celsius");
      while (!ValidadorEntrada.esTemperaturaValida(temperaturaEscrita)) {
        temperaturaEscrita = pedirDeNuevo("Temperatura de consigna en grados Celsius",
            ValidadorEntrada.MENSAJE_TEMPERATURA);
      }
      nuevoContenedor = new ContenedorRefrigerado(numeroContenedor, tamanoPies, pesoBrutoKg,
          naviera, descripcionMercancia, fechaIngreso, Double.parseDouble(temperaturaEscrita));
    } else {
      String claseImoEscrita = pedirDato("Clase IMO (1 a 9)");
      while (!ValidadorEntrada.esClaseImoValida(claseImoEscrita)) {
        claseImoEscrita = pedirDeNuevo("Clase IMO (1 a 9)", ValidadorEntrada.MENSAJE_CLASE_IMO);
      }
      String numeroOnu = pedirDato("Número ONU (4 dígitos)");
      while (!ValidadorEntrada.esNumeroOnuValido(numeroOnu)) {
        numeroOnu = pedirDeNuevo("Número ONU (4 dígitos)", ValidadorEntrada.MENSAJE_NUMERO_ONU);
      }
      nuevoContenedor = new ContenedorPeligroso(numeroContenedor, tamanoPies, pesoBrutoKg,
          naviera, descripcionMercancia, fechaIngreso, Integer.parseInt(claseImoEscrita),
          numeroOnu);
    }

    System.out.println(terminal.registrarContenedor(nuevoContenedor));
  }

  private void asignarContenedor() throws ReglaNegocioException {
    mostrarTitulo("Asignación de contenedor a consignatario");
    String identificacion = pedirTextoObligatorio("Identificación del consignatario");
    String codigoContenedor = pedirTextoObligatorio("Código del contenedor");
    System.out.println(terminal.asignarContenedor(identificacion, codigoContenedor));
  }

  private void registrarInspeccion() throws ReglaNegocioException {
    mostrarTitulo("Registro de inspección");
    String codigoContenedor = pedirTextoObligatorio("Código del contenedor");

    System.out.println("Tipos de inspección: 1. Documental  2. Física  3. Con escáner");
    int opcionTipoInspeccion = pedirOpcion("Tipo de inspección", 3);
    TipoInspeccion tipoInspeccion = TipoInspeccion.DOCUMENTAL;
    if (opcionTipoInspeccion == 2) {
      tipoInspeccion = TipoInspeccion.FISICA;
    } else if (opcionTipoInspeccion == 3) {
      tipoInspeccion = TipoInspeccion.ESCANER;
    }

    LocalDate fechaInspeccion = pedirFecha("Fecha de la inspección");

    System.out.println("Resultados: 1. Conforme  2. No conforme");
    int opcionResultado = pedirOpcion("Resultado", 2);
    ResultadoInspeccion resultadoInspeccion = ResultadoInspeccion.CONFORME;
    if (opcionResultado == 2) {
      resultadoInspeccion = ResultadoInspeccion.NO_CONFORME;
    }

    String observaciones = pedirTextoObligatorio("Observaciones");
    System.out.println(terminal.registrarInspeccion(
        codigoContenedor, tipoInspeccion, fechaInspeccion, resultadoInspeccion, observaciones));
  }

  private void consultarTablaCobro() throws ReglaNegocioException {
    mostrarTitulo("Tabla de cobro");
    String codigoContenedor = pedirTextoObligatorio("Código del contenedor");
    LocalDate fechaCorte = pedirFecha("Fecha de corte");
    System.out.println(terminal.consultarTablaCobro(codigoContenedor, fechaCorte));
  }

  private void consultarContenedor() throws ReglaNegocioException {
    mostrarTitulo("Información detallada de contenedor");
    String codigoContenedor = pedirTextoObligatorio("Código del contenedor");
    LocalDate fechaCorte = pedirFecha("Fecha de corte");
    System.out.println(terminal.consultarContenedor(codigoContenedor, fechaCorte));
  }

  private void despacharContenedor() throws ReglaNegocioException {
    mostrarTitulo("Despacho de contenedor");
    String codigoContenedor = pedirTextoObligatorio("Código del contenedor");
    LocalDate fechaDespacho = pedirFecha("Fecha de despacho");
    System.out.println(terminal.despacharContenedor(codigoContenedor, fechaDespacho));
  }

  private void consultarContenedoresDeConsignatario() throws ReglaNegocioException {
    mostrarTitulo("Contenedores de un consignatario");
    String identificacion = pedirTextoObligatorio("Identificación del consignatario");
    System.out.println(terminal.consultarConsignatario(identificacion));
    System.out.println();
    System.out.println(terminal.consultarContenedoresDeConsignatario(identificacion));
  }

  private void consultarEstadoCuenta() throws ReglaNegocioException {
    mostrarTitulo("Estado de cuenta");
    String identificacion = pedirTextoObligatorio("Identificación del consignatario");
    LocalDate fechaCorte = pedirFecha("Fecha de corte");
    System.out.println(terminal.consultarEstadoCuenta(identificacion, fechaCorte));
  }

  private void eliminarConsignatario() throws ReglaNegocioException {
    mostrarTitulo("Eliminación de consignatario");
    String identificacion = pedirTextoObligatorio("Identificación del consignatario");
    System.out.println(terminal.verificarEliminacion(identificacion));

    String respuestaConfirmacion = pedirDato("¿Desea eliminar este consignatario? (S/N)");
    while (!ValidadorEntrada.esConfirmacionValida(respuestaConfirmacion)) {
      respuestaConfirmacion = pedirDeNuevo("¿Desea eliminar este consignatario? (S/N)",
          ValidadorEntrada.MENSAJE_CONFIRMACION);
    }

    if (respuestaConfirmacion.equalsIgnoreCase("S")) {
      System.out.println(terminal.eliminarConsignatario(identificacion));
    } else {
      System.out.println("Eliminación cancelada. El consignatario no fue eliminado.");
    }
  }

  private String pedirDato(String nombreDato) {
    System.out.print(nombreDato + ": ");
    return lector.nextLine().trim();
  }

  private String pedirDeNuevo(String nombreDato, String mensajeError) {
    System.out.println("Dato inválido en " + nombreDato + ". " + mensajeError);
    return pedirDato(nombreDato);
  }

  private String pedirTextoObligatorio(String nombreDato) {
    String textoEscrito = pedirDato(nombreDato);
    while (!ValidadorEntrada.tieneContenido(textoEscrito)) {
      textoEscrito = pedirDeNuevo(nombreDato, ValidadorEntrada.MENSAJE_CONTENIDO);
    }
    return textoEscrito;
  }

  private LocalDate pedirFecha(String nombreFecha) {
    String fechaEscrita = pedirDato(nombreFecha + " (dd/mm/aaaa)");
    while (!ValidadorEntrada.esFechaValida(fechaEscrita)) {
      fechaEscrita = pedirDeNuevo(nombreFecha + " (dd/mm/aaaa)", ValidadorEntrada.MENSAJE_FECHA);
    }
    return UtilFecha.convertir(fechaEscrita);
  }

  private int pedirOpcion(String nombreDato, int ultimaOpcion) {
    String opcionEscrita = pedirDato(nombreDato);
    while (!ValidadorEntrada.esOpcionValida(opcionEscrita, 1, ultimaOpcion)) {
      opcionEscrita = pedirDeNuevo(nombreDato, ValidadorEntrada.MENSAJE_OPCION);
    }
    return Integer.parseInt(opcionEscrita);
  }

  private void mostrarTitulo(String titulo) {
    System.out.println();
    System.out.println("--- " + titulo + " ---");
    System.out.println();
  }
}
