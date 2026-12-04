package programada.validacion;

import java.time.format.DateTimeParseException;
import programada.util.UtilFecha;

/**
 * Capa de validación de datos de entrada: el "guarda del portón".
 *
 * <p>Solo revisa que cada dato venga bien escrito (presencia, formato, tipo y rango).
 * No consulta los objetos registrados en el sistema; eso lo hace la capa de modelo.
 * La vista CLI y la vista GUI usan estos mismos métodos y mensajes, para que un dato
 * aceptado en una vista también sea aceptado en la otra.
 *
 * @author Samantha Casco Delgado
 */
public final class ValidadorEntrada {

  /** Mensaje para datos de texto obligatorios. */
  public static final String MENSAJE_CONTENIDO =
      "Debe tener contenido escrito; no se aceptan valores vacíos ni solo espacios.";
  /** Mensaje para el correo electrónico. */
  public static final String MENSAJE_CORREO =
      "Debe tener un único @, al menos un carácter antes del @, un dominio con al menos "
      + "un punto después del @ y ningún espacio. Ejemplo: compras@caribeverde.cr";
  /** Mensaje para el teléfono. */
  public static final String MENSAJE_TELEFONO =
      "Debe tener exactamente 8 dígitos. Ejemplo: 27581234";
  /** Mensaje para el número de contenedor. */
  public static final String MENSAJE_NUMERO_CONTENEDOR =
      "Debe tener 4 letras mayúsculas (la última debe ser U) seguidas de 7 dígitos. "
      + "Ejemplo: MSCU4821736";
  /** Mensaje para el tamaño del contenedor. */
  public static final String MENSAJE_TAMANO = "El tamaño solo puede ser 20 o 40 pies.";
  /** Mensaje para el peso bruto. */
  public static final String MENSAJE_PESO =
      "Debe ser un número mayor que 0. Máximo 30480 kg para 20 pies y 32500 kg para 40 pies.";
  /** Mensaje para las fechas. */
  public static final String MENSAJE_FECHA =
      "Debe ser una fecha real con el formato " + UtilFecha.FORMATO_VISIBLE
      + ". Ejemplo: 02/03/2026";
  /** Mensaje para la cantidad de bultos. */
  public static final String MENSAJE_BULTOS = "Debe ser un número entero mayor que 0.";
  /** Mensaje para la temperatura de consigna. */
  public static final String MENSAJE_TEMPERATURA =
      "Debe ser un número entre -30 y 30 grados Celsius, ambos inclusive.";
  /** Mensaje para la clase IMO. */
  public static final String MENSAJE_CLASE_IMO =
      "Debe ser un número entero entre 1 y 9, ambos inclusive.";
  /** Mensaje para el número ONU. */
  public static final String MENSAJE_NUMERO_ONU = "Debe tener exactamente 4 dígitos. Ejemplo: 1263";
  /** Mensaje para las opciones de un menú o lista. */
  public static final String MENSAJE_OPCION =
      "Debe ser el número de una de las opciones mostradas.";
  /** Mensaje para las confirmaciones. */
  public static final String MENSAJE_CONFIRMACION = "Debe responder S (sí) o N (no).";

  private static final String PATRON_CORREO = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
  private static final String PATRON_TELEFONO = "\\d{8}";
  private static final String PATRON_NUMERO_CONTENEDOR = "[A-Z]{3}U\\d{7}";
  private static final String PATRON_NUMERO_ONU = "\\d{4}";
  private static final String PATRON_NUMERO_DECIMAL = "-?\\d+(\\.\\d+)?";
  private static final String PATRON_NUMERO_ENTERO = "-?\\d{1,9}";

  private static final int TAMANO_PEQUENO_PIES = 20;
  private static final int TAMANO_GRANDE_PIES = 40;
  private static final double PESO_MAXIMO_PEQUENO_KG = 30480;
  private static final double PESO_MAXIMO_GRANDE_KG = 32500;
  private static final double TEMPERATURA_MINIMA = -30;
  private static final double TEMPERATURA_MAXIMA = 30;
  private static final int CLASE_IMO_MINIMA = 1;
  private static final int CLASE_IMO_MAXIMA = 9;

  private ValidadorEntrada() {
  }

  /**
   * Revisa que un texto no sea nulo, vacío ni compuesto solo por espacios.
   * Se usa para identificación, nombre, naviera, descripción y observaciones.
   *
   * @param texto dato escrito por la persona usuaria
   * @return true si el texto tiene contenido escrito
   */
  public static boolean tieneContenido(String texto) {
    return texto != null && !texto.trim().isEmpty();
  }

  /**
   * Revisa el formato del correo electrónico.
   *
   * @param correo correo escrito por la persona usuaria
   * @return true si el correo tiene un formato válido
   */
  public static boolean esCorreoValido(String correo) {
    return cumplePatron(correo, PATRON_CORREO);
  }

  /**
   * Revisa que el teléfono tenga exactamente ocho dígitos.
   *
   * @param telefono teléfono escrito por la persona usuaria
   * @return true si el teléfono es válido
   */
  public static boolean esTelefonoValido(String telefono) {
    return cumplePatron(telefono, PATRON_TELEFONO);
  }

  /**
   * Revisa el número de contenedor: cuatro letras mayúsculas terminadas en U y siete dígitos.
   *
   * @param numeroContenedor número escrito por la persona usuaria
   * @return true si el número de contenedor es válido
   */
  public static boolean esNumeroContenedorValido(String numeroContenedor) {
    return cumplePatron(numeroContenedor, PATRON_NUMERO_CONTENEDOR);
  }

  /**
   * Revisa que el tamaño sea 20 o 40 pies.
   *
   * @param tamano tamaño escrito por la persona usuaria
   * @return true si el tamaño es 20 o 40
   */
  public static boolean esTamanoValido(String tamano) {
    if (!esNumeroEntero(tamano)) {
      return false;
    }
    int tamanoPies = Integer.parseInt(tamano.trim());
    return tamanoPies == TAMANO_PEQUENO_PIES || tamanoPies == TAMANO_GRANDE_PIES;
  }

  /**
   * Revisa que el peso bruto sea un número mayor que cero y que no supere el máximo
   * permitido para el tamaño del contenedor.
   *
   * @param pesoBruto peso escrito por la persona usuaria, en kilogramos
   * @param tamanoPies tamaño del contenedor, ya validado (20 o 40)
   * @return true si el peso es válido para ese tamaño
   */
  public static boolean esPesoValido(String pesoBruto, int tamanoPies) {
    if (!esNumeroDecimal(pesoBruto)) {
      return false;
    }
    double pesoBrutoKg = Double.parseDouble(pesoBruto.trim());
    double pesoMaximoKg = PESO_MAXIMO_GRANDE_KG;
    if (tamanoPies == TAMANO_PEQUENO_PIES) {
      pesoMaximoKg = PESO_MAXIMO_PEQUENO_KG;
    }
    return pesoBrutoKg > 0 && pesoBrutoKg <= pesoMaximoKg;
  }

  /**
   * Revisa que el texto sea una fecha real con el formato dd/MM/aaaa.
   *
   * @param fecha fecha escrita por la persona usuaria
   * @return true si la fecha es válida
   */
  public static boolean esFechaValida(String fecha) {
    if (!tieneContenido(fecha)) {
      return false;
    }
    try {
      UtilFecha.convertir(fecha);
      return true;
    } catch (DateTimeParseException error) {
      return false;
    }
  }

  /**
   * Revisa que el texto sea un número entero mayor que cero (cantidad de bultos).
   *
   * @param cantidad cantidad escrita por la persona usuaria
   * @return true si es un entero positivo
   */
  public static boolean esEnteroPositivo(String cantidad) {
    return esNumeroEntero(cantidad) && Integer.parseInt(cantidad.trim()) > 0;
  }

  /**
   * Revisa que la temperatura de consigna esté entre -30 y 30 grados Celsius.
   *
   * @param temperatura temperatura escrita por la persona usuaria
   * @return true si la temperatura es válida
   */
  public static boolean esTemperaturaValida(String temperatura) {
    if (!esNumeroDecimal(temperatura)) {
      return false;
    }
    double temperaturaCelsius = Double.parseDouble(temperatura.trim());
    return temperaturaCelsius >= TEMPERATURA_MINIMA && temperaturaCelsius <= TEMPERATURA_MAXIMA;
  }

  /**
   * Revisa que la clase IMO sea un entero entre 1 y 9.
   *
   * @param claseImo clase IMO escrita por la persona usuaria
   * @return true si la clase IMO es válida
   */
  public static boolean esClaseImoValida(String claseImo) {
    return esEnteroEnRango(claseImo, CLASE_IMO_MINIMA, CLASE_IMO_MAXIMA);
  }

  /**
   * Revisa que el número ONU tenga exactamente cuatro dígitos.
   *
   * @param numeroOnu número ONU escrito por la persona usuaria
   * @return true si el número ONU es válido
   */
  public static boolean esNumeroOnuValido(String numeroOnu) {
    return cumplePatron(numeroOnu, PATRON_NUMERO_ONU);
  }

  /**
   * Revisa que la opción elegida en un menú o lista sea un entero dentro del rango.
   *
   * @param opcion opción escrita por la persona usuaria
   * @param opcionMinima primera opción permitida
   * @param opcionMaxima última opción permitida
   * @return true si la opción está dentro del rango
   */
  public static boolean esOpcionValida(String opcion, int opcionMinima, int opcionMaxima) {
    return esEnteroEnRango(opcion, opcionMinima, opcionMaxima);
  }

  /**
   * Revisa que la respuesta de una confirmación sea S o N, en mayúscula o minúscula.
   *
   * @param respuesta respuesta escrita por la persona usuaria
   * @return true si la respuesta es S o N
   */
  public static boolean esConfirmacionValida(String respuesta) {
    return tieneContenido(respuesta)
        && (respuesta.trim().equalsIgnoreCase("S") || respuesta.trim().equalsIgnoreCase("N"));
  }

  private static boolean cumplePatron(String texto, String patron) {
    return tieneContenido(texto) && texto.trim().matches(patron);
  }

  private static boolean esNumeroDecimal(String texto) {
    return cumplePatron(texto, PATRON_NUMERO_DECIMAL);
  }

  private static boolean esNumeroEntero(String texto) {
    return cumplePatron(texto, PATRON_NUMERO_ENTERO);
  }

  private static boolean esEnteroEnRango(String texto, int minimo, int maximo) {
    if (!esNumeroEntero(texto)) {
      return false;
    }
    int numeroConvertido = Integer.parseInt(texto.trim());
    return numeroConvertido >= minimo && numeroConvertido <= maximo;
  }
}
