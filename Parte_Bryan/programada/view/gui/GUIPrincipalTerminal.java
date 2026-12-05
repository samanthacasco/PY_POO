package programada.view.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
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
 * Vista gráfica (GUI) de la terminal portuaria.
 *
 * <p>A la izquierda se elige la funcionalidad, arriba se llenan los datos y abajo se
 * muestra el texto que devuelve Terminal. La vista solo revisa el formato de los datos
 * con ValidadorEntrada. Las reglas del negocio y los mensajes los genera el modelo.
 *
 * @author Bryan
 */
public class GUIPrincipalTerminal extends JFrame {

  private static final long serialVersionUID = 1L;

  private static final String[] FUNCIONALIDADES = {
    "1. Registrar consignatario",
    "2. Consultar consignatario",
    "3-5. Registrar contenedor",
    "6. Asignar contenedor a consignatario",
    "7. Registrar inspección",
    "8. Consultar tabla de cobro",
    "9. Consultar información de contenedor",
    "10. Despachar contenedor",
    "11. Contenedores de un consignatario",
    "12. Estado de cuenta",
    "13. Contenedores en patio",
    "14. Consignatarios alfabéticamente",
    "15. Eliminar consignatario"
  };

  private static final String TIPO_SECO = "Seco";
  private static final String TIPO_REFRIGERADO = "Refrigerado";
  private static final String TIPO_PELIGROSO = "Carga peligrosa";

  private Terminal terminal;
  private JPanel panelFormularios;
  private CardLayout tarjetasFormularios;
  private JTextArea areaResultado;

  /**
   * Crea la ventana principal con una terminal vacía.
   */
  public GUIPrincipalTerminal() {
    super("Terminal portuaria, Los Imparables");
    terminal = new Terminal();
    construirVentana();
  }

  /**
   * Punto de entrada de la vista gráfica.
   *
   * @param argumentos no se utilizan
   */
  public static void main(String[] argumentos) {
    SwingUtilities.invokeLater(() -> new GUIPrincipalTerminal().setVisible(true));
  }

  private void construirVentana() {
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setMinimumSize(new Dimension(1000, 650));

    tarjetasFormularios = new CardLayout();
    panelFormularios = new JPanel(tarjetasFormularios);
    panelFormularios.add(crearFormularioRegistrarConsignatario(), FUNCIONALIDADES[0]);
    panelFormularios.add(crearFormularioConsultarConsignatario(), FUNCIONALIDADES[1]);
    panelFormularios.add(crearFormularioRegistrarContenedor(), FUNCIONALIDADES[2]);
    panelFormularios.add(crearFormularioAsignarContenedor(), FUNCIONALIDADES[3]);
    panelFormularios.add(crearFormularioRegistrarInspeccion(), FUNCIONALIDADES[4]);
    panelFormularios.add(crearFormularioTablaCobro(), FUNCIONALIDADES[5]);
    panelFormularios.add(crearFormularioConsultarContenedor(), FUNCIONALIDADES[6]);
    panelFormularios.add(crearFormularioDespachar(), FUNCIONALIDADES[7]);
    panelFormularios.add(crearFormularioContenedoresDeConsignatario(), FUNCIONALIDADES[8]);
    panelFormularios.add(crearFormularioEstadoCuenta(), FUNCIONALIDADES[9]);
    panelFormularios.add(crearFormularioListarContenedores(), FUNCIONALIDADES[10]);
    panelFormularios.add(crearFormularioListarConsignatarios(), FUNCIONALIDADES[11]);
    panelFormularios.add(crearFormularioEliminarConsignatario(), FUNCIONALIDADES[12]);

    JList<String> listaFuncionalidades = new JList<String>(FUNCIONALIDADES);
    listaFuncionalidades.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    listaFuncionalidades.setSelectedIndex(0);
    listaFuncionalidades.addListSelectionListener(evento -> {
      String elegida = listaFuncionalidades.getSelectedValue();
      if (elegida != null) {
        tarjetasFormularios.show(panelFormularios, elegida);
      }
    });
    JScrollPane panelLista = new JScrollPane(listaFuncionalidades);
    panelLista.setBorder(BorderFactory.createTitledBorder("Funcionalidades"));
    panelLista.setPreferredSize(new Dimension(280, 600));

    areaResultado = new JTextArea();
    areaResultado.setEditable(false);
    areaResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
    JScrollPane panelResultado = new JScrollPane(areaResultado);
    panelResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));

    JButton botonLimpiar = new JButton("Limpiar resultado");
    botonLimpiar.addActionListener(evento -> areaResultado.setText(""));
    JPanel panelInferior = new JPanel(new BorderLayout());
    panelInferior.add(panelResultado, BorderLayout.CENTER);
    JPanel panelBotonLimpiar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    panelBotonLimpiar.add(botonLimpiar);
    panelInferior.add(panelBotonLimpiar, BorderLayout.SOUTH);

    JSplitPane divisionDerecha = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
        new JScrollPane(panelFormularios), panelInferior);
    divisionDerecha.setResizeWeight(0.4);

    JSplitPane divisionPrincipal =
        new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelLista, divisionDerecha);
    add(divisionPrincipal, BorderLayout.CENTER);

    pack();
    setLocationRelativeTo(null);
  }

  private JPanel crearFormularioRegistrarConsignatario() {
    JTextField campoIdentificacion = new JTextField(20);
    JTextField campoNombre = new JTextField(30);
    JTextField campoCorreo = new JTextField(30);
    JTextField campoTelefono = new JTextField(10);
    return crearFormulario("Registro de consignatario",
        new String[] {"Número de identificación", "Nombre o razón social",
            "Correo electrónico", "Teléfono"},
        new JComponent[] {campoIdentificacion, campoNombre, campoCorreo, campoTelefono},
        "Registrar", () -> {
          String identificacion =
              leerObligatorio(campoIdentificacion, "Número de identificación");
          String nombre = leerObligatorio(campoNombre, "Nombre o razón social");
          String correo = campoCorreo.getText().trim();
          exigir(ValidadorEntrada.esCorreoValido(correo), "Correo electrónico",
              ValidadorEntrada.MENSAJE_CORREO);
          String telefono = campoTelefono.getText().trim();
          exigir(ValidadorEntrada.esTelefonoValido(telefono), "Teléfono",
              ValidadorEntrada.MENSAJE_TELEFONO);
          return terminal.registrarConsignatario(identificacion, nombre, correo, telefono);
        });
  }

  private JPanel crearFormularioConsultarConsignatario() {
    JTextField campoIdentificacion = new JTextField(20);
    return crearFormulario("Consulta de consignatario",
        new String[] {"Número de identificación"}, new JComponent[] {campoIdentificacion},
        "Consultar", () -> terminal.consultarConsignatario(
            leerObligatorio(campoIdentificacion, "Número de identificación")));
  }

  private JPanel crearFormularioRegistrarContenedor() {
    JComboBox<String> comboTipo =
        new JComboBox<String>(new String[] {TIPO_SECO, TIPO_REFRIGERADO, TIPO_PELIGROSO});
    JTextField campoNumero = new JTextField(12);
    JComboBox<String> comboTamano = new JComboBox<String>(new String[] {"20", "40"});
    JTextField campoPeso = new JTextField(10);
    JTextField campoNaviera = new JTextField(20);
    JTextField campoDescripcion = new JTextField(30);
    JTextField campoFechaIngreso = crearCampoFecha();
    JTextField campoBultos = new JTextField(8);
    JTextField campoTemperatura = new JTextField(8);
    JTextField campoClaseImo = new JTextField(4);
    JTextField campoNumeroOnu = new JTextField(6);

    CardLayout tarjetasEspecificas = new CardLayout();
    JPanel panelEspecifico = new JPanel(tarjetasEspecificas);
    panelEspecifico.add(crearFila("Cantidad de bultos", campoBultos), TIPO_SECO);
    panelEspecifico.add(crearFila("Temperatura de consigna (°C)", campoTemperatura),
        TIPO_REFRIGERADO);
    JPanel panelPeligroso = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    panelPeligroso.add(crearFila("Clase IMO (1 a 9)", campoClaseImo));
    panelPeligroso.add(crearFila("Número ONU (4 dígitos)", campoNumeroOnu));
    panelEspecifico.add(panelPeligroso, TIPO_PELIGROSO);
    comboTipo.addActionListener(evento -> tarjetasEspecificas.show(
        panelEspecifico, (String) comboTipo.getSelectedItem()));

    return crearFormulario("Registro de contenedor",
        new String[] {"Tipo de contenedor", "Número de contenedor", "Tamaño en pies",
            "Peso bruto en kg", "Naviera", "Descripción de la mercancía",
            "Fecha de ingreso (dd/mm/aaaa)", "Datos específicos"},
        new JComponent[] {comboTipo, campoNumero, comboTamano, campoPeso, campoNaviera,
            campoDescripcion, campoFechaIngreso, panelEspecifico},
        "Registrar", () -> {
          String numero = campoNumero.getText().trim();
          exigir(ValidadorEntrada.esNumeroContenedorValido(numero), "Número de contenedor",
              ValidadorEntrada.MENSAJE_NUMERO_CONTENEDOR);
          int tamano = Integer.parseInt((String) comboTamano.getSelectedItem());
          String pesoEscrito = campoPeso.getText().trim();
          exigir(ValidadorEntrada.esPesoValido(pesoEscrito, tamano), "Peso bruto en kg",
              ValidadorEntrada.MENSAJE_PESO);
          double peso = Double.parseDouble(pesoEscrito);
          String naviera = leerObligatorio(campoNaviera, "Naviera");
          String descripcion = leerObligatorio(campoDescripcion, "Descripción de la mercancía");
          LocalDate fechaIngreso = leerFecha(campoFechaIngreso, "Fecha de ingreso");
          String tipo = (String) comboTipo.getSelectedItem();

          Contenedor nuevoContenedor;
          if (TIPO_SECO.equals(tipo)) {
            String bultos = campoBultos.getText().trim();
            exigir(ValidadorEntrada.esEnteroPositivo(bultos), "Cantidad de bultos",
                ValidadorEntrada.MENSAJE_BULTOS);
            nuevoContenedor = new ContenedorSeco(numero, tamano, peso, naviera, descripcion,
                fechaIngreso, Integer.parseInt(bultos));
          } else if (TIPO_REFRIGERADO.equals(tipo)) {
            String temperatura = campoTemperatura.getText().trim();
            exigir(ValidadorEntrada.esTemperaturaValida(temperatura), "Temperatura de consigna",
                ValidadorEntrada.MENSAJE_TEMPERATURA);
            nuevoContenedor = new ContenedorRefrigerado(numero, tamano, peso, naviera,
                descripcion, fechaIngreso, Double.parseDouble(temperatura));
          } else {
            String claseImo = campoClaseImo.getText().trim();
            exigir(ValidadorEntrada.esClaseImoValida(claseImo), "Clase IMO",
                ValidadorEntrada.MENSAJE_CLASE_IMO);
            String numeroOnu = campoNumeroOnu.getText().trim();
            exigir(ValidadorEntrada.esNumeroOnuValido(numeroOnu), "Número ONU",
                ValidadorEntrada.MENSAJE_NUMERO_ONU);
            nuevoContenedor = new ContenedorPeligroso(numero, tamano, peso, naviera,
                descripcion, fechaIngreso, Integer.parseInt(claseImo), numeroOnu);
          }
          return terminal.registrarContenedor(nuevoContenedor);
        });
  }

  private JPanel crearFormularioAsignarContenedor() {
    JTextField campoIdentificacion = new JTextField(20);
    JTextField campoCodigo = new JTextField(10);
    return crearFormulario("Asignación de contenedor a consignatario",
        new String[] {"Identificación del consignatario", "Código del contenedor"},
        new JComponent[] {campoIdentificacion, campoCodigo},
        "Asignar", () -> terminal.asignarContenedor(
            leerObligatorio(campoIdentificacion, "Identificación del consignatario"),
            leerObligatorio(campoCodigo, "Código del contenedor")));
  }

  private JPanel crearFormularioRegistrarInspeccion() {
    TipoInspeccion[] tipos = TipoInspeccion.values();
    String[] textosTipos = new String[tipos.length];
    for (int indice = 0; indice < tipos.length; indice++) {
      textosTipos[indice] = tipos[indice].getTexto();
    }
    ResultadoInspeccion[] resultados = ResultadoInspeccion.values();
    String[] textosResultados = new String[resultados.length];
    for (int indice = 0; indice < resultados.length; indice++) {
      textosResultados[indice] = resultados[indice].getTexto();
    }

    JTextField campoCodigo = new JTextField(10);
    JComboBox<String> comboTipo = new JComboBox<String>(textosTipos);
    JTextField campoFecha = crearCampoFecha();
    JComboBox<String> comboResultado = new JComboBox<String>(textosResultados);
    JTextField campoObservaciones = new JTextField(30);
    return crearFormulario("Registro de inspección",
        new String[] {"Código del contenedor", "Tipo de inspección",
            "Fecha de la inspección (dd/mm/aaaa)", "Resultado", "Observaciones"},
        new JComponent[] {campoCodigo, comboTipo, campoFecha, comboResultado,
            campoObservaciones},
        "Registrar", () -> {
          String codigo = leerObligatorio(campoCodigo, "Código del contenedor");
          LocalDate fecha = leerFecha(campoFecha, "Fecha de la inspección");
          String observaciones = leerObligatorio(campoObservaciones, "Observaciones");
          return terminal.registrarInspeccion(codigo, tipos[comboTipo.getSelectedIndex()],
              fecha, resultados[comboResultado.getSelectedIndex()], observaciones);
        });
  }

  private JPanel crearFormularioTablaCobro() {
    JTextField campoCodigo = new JTextField(10);
    JTextField campoFecha = crearCampoFecha();
    return crearFormulario("Tabla de cobro",
        new String[] {"Código del contenedor", "Fecha de corte (dd/mm/aaaa)"},
        new JComponent[] {campoCodigo, campoFecha},
        "Consultar", () -> terminal.consultarTablaCobro(
            leerObligatorio(campoCodigo, "Código del contenedor"),
            leerFecha(campoFecha, "Fecha de corte")));
  }

  private JPanel crearFormularioConsultarContenedor() {
    JTextField campoCodigo = new JTextField(10);
    JTextField campoFecha = crearCampoFecha();
    return crearFormulario("Información detallada de contenedor",
        new String[] {"Código del contenedor", "Fecha de corte (dd/mm/aaaa)"},
        new JComponent[] {campoCodigo, campoFecha},
        "Consultar", () -> terminal.consultarContenedor(
            leerObligatorio(campoCodigo, "Código del contenedor"),
            leerFecha(campoFecha, "Fecha de corte")));
  }

  private JPanel crearFormularioDespachar() {
    JTextField campoCodigo = new JTextField(10);
    JTextField campoFecha = crearCampoFecha();
    return crearFormulario("Despacho de contenedor",
        new String[] {"Código del contenedor", "Fecha de despacho (dd/mm/aaaa)"},
        new JComponent[] {campoCodigo, campoFecha},
        "Despachar", () -> terminal.despacharContenedor(
            leerObligatorio(campoCodigo, "Código del contenedor"),
            leerFecha(campoFecha, "Fecha de despacho")));
  }

  private JPanel crearFormularioContenedoresDeConsignatario() {
    JTextField campoIdentificacion = new JTextField(20);
    return crearFormulario("Contenedores de un consignatario",
        new String[] {"Identificación del consignatario"},
        new JComponent[] {campoIdentificacion},
        "Consultar", () -> {
          String identificacion =
              leerObligatorio(campoIdentificacion, "Identificación del consignatario");
          return terminal.consultarConsignatario(identificacion) + "\n\n"
              + terminal.consultarContenedoresDeConsignatario(identificacion);
        });
  }

  private JPanel crearFormularioEstadoCuenta() {
    JTextField campoIdentificacion = new JTextField(20);
    JTextField campoFecha = crearCampoFecha();
    return crearFormulario("Estado de cuenta",
        new String[] {"Identificación del consignatario", "Fecha de corte (dd/mm/aaaa)"},
        new JComponent[] {campoIdentificacion, campoFecha},
        "Consultar", () -> terminal.consultarEstadoCuenta(
            leerObligatorio(campoIdentificacion, "Identificación del consignatario"),
            leerFecha(campoFecha, "Fecha de corte")));
  }

  private JPanel crearFormularioListarContenedores() {
    return crearFormulario("Contenedores en patio", new String[0], new JComponent[0],
        "Mostrar listado", () -> terminal.listarContenedoresEnPatio());
  }

  private JPanel crearFormularioListarConsignatarios() {
    return crearFormulario("Consignatarios alfabéticamente", new String[0],
        new JComponent[0], "Mostrar listado", () -> terminal.listarConsignatarios());
  }

  private JPanel crearFormularioEliminarConsignatario() {
    JTextField campoIdentificacion = new JTextField(20);
    return crearFormulario("Eliminación de consignatario",
        new String[] {"Identificación del consignatario"},
        new JComponent[] {campoIdentificacion},
        "Eliminar", () -> {
          String identificacion =
              leerObligatorio(campoIdentificacion, "Identificación del consignatario");
          String informacion = terminal.verificarEliminacion(identificacion);
          JTextArea areaInformacion = new JTextArea(informacion);
          areaInformacion.setEditable(false);
          int respuesta = JOptionPane.showConfirmDialog(this,
              new Object[] {areaInformacion, "¿Desea eliminar este consignatario?"},
              "Confirmar eliminación", JOptionPane.YES_NO_OPTION,
              JOptionPane.WARNING_MESSAGE);
          if (respuesta == JOptionPane.YES_OPTION) {
            return terminal.eliminarConsignatario(identificacion);
          }
          return "Eliminación cancelada. El consignatario no fue eliminado.";
        });
  }

  /**
   * Arma un formulario con una etiqueta por campo y un botón que ejecuta la acción.
   */
  private JPanel crearFormulario(String titulo, String[] etiquetas, JComponent[] campos,
      String textoBoton, AccionVista accion) {
    JPanel formulario = new JPanel(new GridBagLayout());
    formulario.setBorder(BorderFactory.createTitledBorder(titulo));
    GridBagConstraints posicion = new GridBagConstraints();
    posicion.insets = new Insets(4, 8, 4, 8);
    posicion.anchor = GridBagConstraints.WEST;

    for (int fila = 0; fila < campos.length; fila++) {
      posicion.gridx = 0;
      posicion.gridy = fila;
      posicion.weightx = 0;
      formulario.add(new JLabel(etiquetas[fila]), posicion);
      posicion.gridx = 1;
      posicion.weightx = 1;
      formulario.add(campos[fila], posicion);
    }

    JButton boton = new JButton(textoBoton);
    boton.addActionListener(evento -> ejecutar(accion));
    posicion.gridx = 1;
    posicion.gridy = campos.length;
    posicion.weighty = 1;
    posicion.anchor = GridBagConstraints.NORTHWEST;
    formulario.add(boton, posicion);
    return formulario;
  }

  private JPanel crearFila(String etiqueta, JComponent campo) {
    JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    fila.add(new JLabel(etiqueta));
    fila.add(campo);
    return fila;
  }

  private JTextField crearCampoFecha() {
    return new JTextField(UtilFecha.formatear(LocalDate.now()), 10);
  }

  /**
   * Ejecuta la acción y muestra el texto que devuelve el modelo. Si el modelo rechaza
   * la operación, muestra su mensaje en una ventana de error y en el área de resultado.
   */
  private void ejecutar(AccionVista accion) {
    try {
      mostrarResultado(accion.ejecutar());
    } catch (DatoInvalidoException error) {
      JOptionPane.showMessageDialog(this, error.getMessage(), "Dato inválido",
          JOptionPane.WARNING_MESSAGE);
    } catch (ReglaNegocioException error) {
      mostrarResultado(error.getMessage());
      JOptionPane.showMessageDialog(this, error.getMessage(), "Operación no realizada",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void mostrarResultado(String texto) {
    areaResultado.setText(texto);
    areaResultado.setCaretPosition(0);
  }

  private String leerObligatorio(JTextField campo, String nombreDato)
      throws DatoInvalidoException {
    String texto = campo.getText().trim();
    exigir(ValidadorEntrada.tieneContenido(texto), nombreDato,
        ValidadorEntrada.MENSAJE_CONTENIDO);
    return texto;
  }

  private LocalDate leerFecha(JTextField campo, String nombreDato)
      throws DatoInvalidoException {
    String texto = campo.getText().trim();
    exigir(ValidadorEntrada.esFechaValida(texto), nombreDato, ValidadorEntrada.MENSAJE_FECHA);
    return UtilFecha.convertir(texto);
  }

  private void exigir(boolean condicion, String nombreDato, String mensaje)
      throws DatoInvalidoException {
    if (!condicion) {
      throw new DatoInvalidoException("Dato inválido en " + nombreDato + ". " + mensaje);
    }
  }

  /**
   * Acción de un botón que llama a Terminal y devuelve el texto para mostrar.
   */
  private interface AccionVista {
    String ejecutar() throws ReglaNegocioException, DatoInvalidoException;
  }

  /**
   * Error de formato en un dato escrito en la ventana. Lo detecta la vista
   * con ValidadorEntrada antes de llamar al modelo.
   */
  private static class DatoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    DatoInvalidoException(String mensaje) {
      super(mensaje);
    }
  }
}
