package es.medac.sandtrolilol14.gymfit;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AltaSocioController {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_FECHA_SALIDA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final List<String> CLASES = List.of(
            "Abdominales", "Aquagym", "Bachata", "Baile latino", "Barre", "Body Balance",
            "Body Combat", "Body Pump", "Boxeo", "Calistenia", "Ciclismo virtual", "Core",
            "CrossFit", "Entrenamiento funcional", "Entrenamiento senior", "Estiramientos", "GAP",
            "HIIT", "Hipopresivos", "Judo", "Karate", "Kickboxing", "Natación", "Pilates",
            "Power Yoga", "Running club", "Salsa", "Spinning", "Step", "Tai Chi", "Taekwondo",
            "TRX", "Yoga", "Zumba");

    // ---------- Campos de la vista ----------
    @FXML private BorderPane raiz;
    @FXML private ToggleGroup grupoSexo;
    @FXML private ToggleGroup grupoCuota;

    @FXML private HBox bannerError;
    @FXML private Label lblTituloError;
    @FXML private Label lblTextoError;

    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido1;
    @FXML private TextField txtApellido2;
    @FXML private DatePicker dpFechaNacimiento;
    @FXML private HBox boxSexo;
    @FXML private ComboBox<String> cbProvincia;
    @FXML private RadioButton rbBasica;
    @FXML private RadioButton rbJoven;
    @FXML private RadioButton rbSenior;
    @FXML private TextField txtFiltroClases;
    @FXML private ListView<String> lvClases;
    @FXML private Label lblClasesElegidas;
    @FXML private TextField txtIban;
    @FXML private CheckBox chkBienvenida;
    @FXML private CheckBox chkNovedades;

    @FXML private TextField txtBuscarSocio;
    @FXML private TableView<Socio> tablaSocios;
    @FXML private Label lblEstado;

    // ---------- Estado ----------
    private final Map<String, BooleanProperty> clasesMarcadas = new LinkedHashMap<>();
    /** Mensaje de error de cada campo marcado en rojo (se ve al pasar el raton). */
    private final Map<Node, Tooltip> tooltipsError = new HashMap<>();
    private final ObservableList<Socio> socios = FXCollections.observableArrayList();
    /** Socio que se esta editando desde la tabla (null si es un alta nueva). */
    private Socio socioEnEdicion;

    @FXML
    private void initialize() {
        configurarFecha();
        configurarClases();
        configurarTabla();
        limpiarMarcasDeErrorAlEscribir();
        Platform.runLater(txtNombre::requestFocus);
    }

    // =====================================================================
    // Configuracion
    // =====================================================================

    private void configurarFecha() {
        dpFechaNacimiento.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : fecha.format(FORMATO_FECHA_SALIDA);
            }

            @Override
            public LocalDate fromString(String texto) {
                try {
                    return parsearFecha(texto);
                } catch (DateTimeParseException e) {
                    return null; // el error se explica al pulsar Guardar
                }
            }
        });
    }

    private void configurarClases() {
        for (String clase : CLASES) {
            BooleanProperty marcada = new SimpleBooleanProperty(false);
            marcada.addListener((obs, antes, ahora) -> actualizarResumenClases());
            clasesMarcadas.put(clase, marcada);
        }
        FilteredList<String> filtradas = new FilteredList<>(FXCollections.observableArrayList(CLASES));
        txtFiltroClases.textProperty().addListener((obs, antes, texto) -> {
            String filtro = normalizar(texto);
            filtradas.setPredicate(clase -> filtro.isEmpty() || normalizar(clase).contains(filtro));
        });
        lvClases.setItems(filtradas);
        lvClases.setCellFactory(CheckBoxListCell.forListView(clasesMarcadas::get));
    }

    private void configurarTabla() {
        socios.addAll(
                new Socio("Ana", "Martín", "López", LocalDate.of(1999, 3, 12), "Mujer", "Sevilla",
                        "Premium", List.of("Yoga"), ""),
                new Socio("Luis", "Pérez", "Ortega", LocalDate.of(2001, 7, 21), "Hombre", "Sevilla",
                        "Básica", List.of(), ""),
                new Socio("Marta", "Ruiz", "Díaz", LocalDate.of(1988, 11, 30), "Mujer", "Huelva",
                        "Plus", List.of("Pilates", "Zumba"), ""),
                new Socio("José", "Navarro", "Gil", LocalDate.of(2005, 2, 2), "Hombre", "Málaga",
                        "Joven", List.of("Spinning"), ""));

        FilteredList<Socio> filtrados = new FilteredList<>(socios);
        txtBuscarSocio.textProperty().addListener((obs, antes, texto) -> {
            String filtro = normalizar(texto);
            filtrados.setPredicate(s -> filtro.isEmpty() || normalizar(s.getNombreCompleto()).contains(filtro));
        });
        SortedList<Socio> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaSocios.comparatorProperty());
        tablaSocios.setItems(ordenados);

        // Doble clic sobre un socio = editar su ficha
        tablaSocios.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && tablaSocios.getSelectionModel().getSelectedItem() != null) {
                editarSeleccionado();
            }
        });
        actualizarEstado("Listo · " + socios.size() + " socios en la lista.", false);
    }

    private void limpiarMarcasDeErrorAlEscribir() {
        txtNombre.textProperty().addListener((o, a, b) -> quitarError(txtNombre));
        txtApellido1.textProperty().addListener((o, a, b) -> quitarError(txtApellido1));
        txtIban.textProperty().addListener((o, a, b) -> quitarError(txtIban));
        dpFechaNacimiento.getEditor().textProperty().addListener((o, a, b) -> quitarError(dpFechaNacimiento));
        dpFechaNacimiento.valueProperty().addListener((o, a, b) -> quitarError(dpFechaNacimiento));
        grupoSexo.selectedToggleProperty().addListener((o, a, b) -> quitarError(boxSexo));
        cbProvincia.valueProperty().addListener((o, a, b) -> quitarError(cbProvincia));
        grupoCuota.selectedToggleProperty().addListener((o, a, b) -> quitarError(rbBasica.getParent()));
    }

    // =====================================================================
    // Guardar y validar
    // =====================================================================

    @FXML
    private void guardar() {
        List<String> errores = new ArrayList<>();
        Node primerCampoConError = null;

        String nombre = txtNombre.getText().trim();
        String apellido1 = txtApellido1.getText().trim();
        String apellido2 = txtApellido2.getText().trim();

        if (nombre.isEmpty()) {
            String error = "Falta el nombre. Escríbelo como en el DNI (por ejemplo, Laura).";
            errores.add(error);
            primerCampoConError = marcarError(txtNombre, primerCampoConError, error);
        }
        if (apellido1.isEmpty()) {
            String error = "Falta el primer apellido (por ejemplo, Gómez).";
            errores.add(error);
            primerCampoConError = marcarError(txtApellido1, primerCampoConError, error);
        }

        LocalDate fecha = null;
        String textoFecha = textoFecha();
        if (textoFecha.isEmpty()) {
            String error = "Falta la fecha de nacimiento. Elígela en el calendario o escríbela "
                    + "como dd/mm/aaaa (por ejemplo, 14/05/2003).";
            errores.add(error);
            primerCampoConError = marcarError(dpFechaNacimiento, primerCampoConError, error);
        } else {
            try {
                fecha = parsearFecha(textoFecha);
                if (fecha.isAfter(LocalDate.now())) {
                    String error = "La fecha de nacimiento es posterior a hoy. Revisa el año.";
                    errores.add(error);
                    primerCampoConError = marcarError(dpFechaNacimiento, primerCampoConError, error);
                    fecha = null;
                }
            } catch (DateTimeParseException e) {
                String error = "La fecha «" + textoFecha + "» no es válida. Escríbela como dd/mm/aaaa "
                        + "(por ejemplo, 14/05/2003) o elígela en el calendario.";
                errores.add(error);
                primerCampoConError = marcarError(dpFechaNacimiento, primerCampoConError, error);
            }
        }

        Toggle sexo = grupoSexo.getSelectedToggle();
        if (sexo == null) {
            String error = "Marca el sexo: Hombre, Mujer u Otro.";
            errores.add(error);
            primerCampoConError = marcarError(boxSexo, primerCampoConError, error);
        }

        String provincia = cbProvincia.getValue();
        if (provincia == null) {
            String error = "Elige la provincia en la lista desplegable.";
            errores.add(error);
            primerCampoConError = marcarError(cbProvincia, primerCampoConError, error);
        }

        RadioButton cuota = (RadioButton) grupoCuota.getSelectedToggle();
        if (fecha != null && cuota != null) {
            int edad = Period.between(fecha, LocalDate.now()).getYears();
            if (cuota == rbJoven && edad >= 26) {
                String errorCuota = "La cuota Joven es para menores de 26 años y este socio tiene " + edad
                        + ". Elige otra cuota.";
                errores.add(errorCuota);
                primerCampoConError = marcarError(rbBasica.getParent(), primerCampoConError, errorCuota);
            } else if (cuota == rbSenior && edad < 65) {
                String errorCuota = "La cuota Senior es a partir de 65 años y este socio tiene " + edad
                        + ". Elige otra cuota.";
                errores.add(errorCuota);
                primerCampoConError = marcarError(rbBasica.getParent(), primerCampoConError, errorCuota);
            }
        }

        String iban = txtIban.getText().replace(" ", "").toUpperCase();
        if (!iban.isEmpty() && !ibanValido(iban)) {
            String errorIban = "El IBAN no es válido: debe empezar por ES y tener 24 caracteres "
                    + "(por ejemplo, ES91 2100 0418 4502 0005 1332). Si no lo tienes, déjalo vacío.";
            errores.add(errorIban);
            primerCampoConError = marcarError(txtIban, primerCampoConError, errorIban);
        }

        if (!errores.isEmpty()) {
            mostrarErrores(errores);
            if (primerCampoConError != null) {
                primerCampoConError.requestFocus();
            }
            actualizarEstado("No se ha guardado: corrige los datos indicados.", true);
            return;
        }

        Socio socio = new Socio(nombre, apellido1, apellido2, fecha, ((RadioButton) sexo).getText(),
                provincia, cuota == null ? "Básica" : cuota.getText(), clasesElegidas(), iban);

        int posicion = socioEnEdicion == null ? -1 : socios.indexOf(socioEnEdicion);
        if (posicion >= 0) {
            socios.set(posicion, socio);
            actualizarEstado("✔ Ficha de " + socio.getNombreCompleto() + " actualizada.", false);
        } else {
            socios.add(0, socio);
            actualizarEstado("✔ " + socio.getNombreCompleto() + " dado/a de alta correctamente.", false);
        }
        tablaSocios.getSelectionModel().select(socio);
        tablaSocios.scrollTo(socio);
        resetearFormulario();
    }

    private void mostrarErrores(List<String> errores) {
        lblTituloError.setText(errores.size() == 1
                ? "No se ha podido guardar el socio: falta corregir 1 dato"
                : "No se ha podido guardar el socio: falta corregir " + errores.size() + " datos");
        String texto = errores.get(0);
        if (errores.size() > 1) {
            int resto = errores.size() - 1;
            texto += "\n" + (resto == 1 ? "Hay 1 dato más" : "Hay " + resto + " datos más")
                    + " marcado" + (resto == 1 ? "" : "s") + " en rojo: pasa el ratón por encima para ver qué falta.";
        }
        lblTextoError.setText(texto);
        bannerError.setVisible(true);
        bannerError.setManaged(true);
    }

    private void ocultarErrores() {
        bannerError.setVisible(false);
        bannerError.setManaged(false);
    }

    private Node marcarError(Node campo, Node primero, String mensaje) {
        if (!campo.getStyleClass().contains("campo-error")) {
            campo.getStyleClass().add("campo-error");
        }
        quitarTooltipError(campo);
        Tooltip ayuda = new Tooltip(mensaje);
        ayuda.setWrapText(true);
        ayuda.setMaxWidth(360);
        ayuda.setShowDelay(Duration.millis(150));
        ayuda.getStyleClass().add("tooltip-error");
        Tooltip.install(campo, ayuda);
        tooltipsError.put(campo, ayuda);
        return primero == null ? campo : primero;
    }

    private void quitarError(Node campo) {
        campo.getStyleClass().remove("campo-error");
        quitarTooltipError(campo);
    }

    private void quitarTooltipError(Node campo) {
        Tooltip anterior = tooltipsError.remove(campo);
        if (anterior != null) {
            Tooltip.uninstall(campo, anterior);
        }
    }

    private static boolean ibanValido(String iban) {
        if (!iban.matches("ES\\d{22}")) {
            return false;
        }
        String reordenado = iban.substring(4) + iban.substring(0, 4);
        StringBuilder numerico = new StringBuilder();
        for (char c : reordenado.toCharArray()) {
            numerico.append(Character.isLetter(c) ? String.valueOf(c - 'A' + 10) : String.valueOf(c));
        }
        return new BigInteger(numerico.toString()).mod(BigInteger.valueOf(97)).intValue() == 1;
    }

    // =====================================================================
    // Acciones destructivas (siempre con confirmacion)
    // =====================================================================

    @FXML
    private void limpiarFormulario() {
        if (formularioVacio()) {
            actualizarEstado("El formulario ya está vacío.", false);
            return;
        }
        boolean confirmado = confirmar(
                "¿Limpiar el formulario?",
                "Se borrará todo lo que has escrito en este alta. Los socios ya guardados no se tocan.",
                "Limpiar", "Seguir editando");
        if (confirmado) {
            resetearFormulario();
            actualizarEstado("Formulario limpio.", false);
        }
    }

    @FXML
    private void darDeBaja() {
        Socio socio = socioSeleccionado();
        if (socio == null) {
            return;
        }
        boolean confirmado = confirmar(
                "¿Dar de baja a " + socio.getNombreCompleto() + "?",
                "Su ficha dejará de aparecer en la lista de socios y se cancelarán sus cobros. "
                        + "Esta acción no se puede deshacer.",
                "Dar de baja", "Cancelar");
        if (confirmado) {
            socios.remove(socio);
            actualizarEstado(socio.getNombreCompleto() + " ha sido dado/a de baja.", false);
        }
    }

    private boolean confirmar(String pregunta, String explicacion, String textoSi, String textoNo) {
        ButtonType si = new ButtonType(textoSi, ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType(textoNo, ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = crearAlerta(Alert.AlertType.CONFIRMATION, pregunta, explicacion, si, no);
        Button botonSi = (Button) alerta.getDialogPane().lookupButton(si);
        Button botonNo = (Button) alerta.getDialogPane().lookupButton(no);
        botonSi.setDefaultButton(false);
        botonSi.getStyleClass().add("boton-peligro-solido");
        botonNo.setDefaultButton(true);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == si;
    }

    // =====================================================================
    // Menus, barra de herramientas y menu contextual
    // =====================================================================

    @FXML
    private void nuevoSocio() {
        if (!formularioVacio()) {
            limpiarFormulario();
        } else {
            resetearFormulario();
        }
        if (formularioVacio()) {
            txtNombre.requestFocus();
            actualizarEstado("Nuevo socio: empieza por el nombre.", false);
        }
    }

    @FXML
    private void editarSeleccionado() {
        Socio socio = socioSeleccionado();
        if (socio == null) {
            return;
        }
        cargarEnFormulario(socio, true);
        socioEnEdicion = socio;
        actualizarEstado("Editando la ficha de " + socio.getNombreCompleto()
                + ". Pulsa «Guardar socio» para aplicar los cambios.", false);
    }

    @FXML
    private void duplicarSeleccionado() {
        Socio socio = socioSeleccionado();
        if (socio == null) {
            return;
        }
        cargarEnFormulario(socio, false);
        socioEnEdicion = null;
        txtNombre.requestFocus();
        actualizarEstado("Copiados provincia, cuota y clases de " + socio.getNombreCompleto()
                + ". Completa los datos personales del nuevo socio.", false);
    }

    @FXML
    private void renovarCuota() {
        Socio socio = socioSeleccionado();
        if (socio != null) {
            actualizarEstado("Cuota " + socio.getCuota() + " de " + socio.getNombreCompleto()
                    + " renovada hasta el " + LocalDate.now().plusMonths(1).format(FORMATO_FECHA_SALIDA) + ".", false);
        }
    }

    @FXML
    private void congelarCuota() {
        Socio socio = socioSeleccionado();
        if (socio != null) {
            actualizarEstado("Cuota de " + socio.getNombreCompleto()
                    + " congelada. No se le cobrará hasta que la reactives.", false);
        }
    }

    @FXML
    private void verHistorialPagos() {
        Socio socio = socioSeleccionado();
        if (socio != null) {
            crearAlerta(Alert.AlertType.INFORMATION, "Historial de pagos de " + socio.getNombreCompleto(),
                    "Este prototipo no tiene pagos registrados todavía.", ButtonType.OK).showAndWait();
        }
    }

    @FXML
    private void buscarSocio() {
        txtBuscarSocio.requestFocus();
        txtBuscarSocio.selectAll();
    }

    @FXML
    private void imprimir() {
        actualizarEstado("La impresión no está disponible en este prototipo.", false);
    }

    @FXML
    private void noDisponible() {
        actualizarEstado("Esta opción no está disponible en este prototipo.", false);
    }

    @FXML
    private void mostrarAtajos() {
        crearAlerta(Alert.AlertType.INFORMATION, "Atajos de teclado",
                "Ctrl+N    Nuevo socio\n"
                        + "Ctrl+S    Guardar socio (también Intro)\n"
                        + "Ctrl+F    Buscar socio\n"
                        + "Ctrl+E    Editar el socio seleccionado (o doble clic)\n"
                        + "Ctrl+D    Duplicar el socio seleccionado\n"
                        + "Ctrl+P    Imprimir ficha\n"
                        + "Ctrl+Q    Salir\n"
                        + "F1          Esta ayuda\n\n"
                        + "Clic derecho sobre un socio de la tabla para ver sus acciones.",
                ButtonType.OK).showAndWait();
    }

    @FXML
    private void acercaDe() {
        crearAlerta(Alert.AlertType.INFORMATION, "GymFit Manager 3.0",
                "Rediseño de la pantalla de alta de socio.\nDesarrollo de Interfaces · Sandro Sanvicente Sánchez",
                ButtonType.OK).showAndWait();
    }

    @FXML
    private void salir() {
        if (formularioVacio() || confirmar("¿Salir sin guardar?",
                "Hay datos escritos en el formulario que todavía no se han guardado.",
                "Salir sin guardar", "Volver")) {
            Platform.exit();
        }
    }

    // =====================================================================
    // Utilidades
    // =====================================================================

    private Socio socioSeleccionado() {
        Socio socio = tablaSocios.getSelectionModel().getSelectedItem();
        if (socio == null) {
            actualizarEstado("Selecciona primero un socio en la tabla.", true);
        }
        return socio;
    }

    private void cargarEnFormulario(Socio socio, boolean datosPersonales) {
        resetearFormulario();
        if (datosPersonales) {
            txtNombre.setText(socio.getNombre());
            txtApellido1.setText(socio.getApellido1());
            txtApellido2.setText(socio.getApellido2());
            dpFechaNacimiento.setValue(socio.getFechaNacimiento());
            for (Toggle t : grupoSexo.getToggles()) {
                if (((RadioButton) t).getText().equals(socio.getSexo())) {
                    t.setSelected(true);
                }
            }
            txtIban.setText(socio.getIban());
        }
        cbProvincia.setValue(socio.getProvincia());
        for (Toggle t : grupoCuota.getToggles()) {
            if (((RadioButton) t).getText().equals(socio.getCuota())) {
                t.setSelected(true);
            }
        }
        for (String clase : socio.getClases()) {
            BooleanProperty marcada = clasesMarcadas.get(clase);
            if (marcada != null) {
                marcada.set(true);
            }
        }
    }

    private void resetearFormulario() {
        socioEnEdicion = null;
        txtNombre.clear();
        txtApellido1.clear();
        txtApellido2.clear();
        dpFechaNacimiento.setValue(null);
        dpFechaNacimiento.getEditor().clear();
        grupoSexo.selectToggle(null);
        cbProvincia.getSelectionModel().clearSelection();
        cbProvincia.setValue(null);
        rbBasica.setSelected(true);
        txtFiltroClases.clear();
        clasesMarcadas.values().forEach(p -> p.set(false));
        txtIban.clear();
        chkBienvenida.setSelected(true);
        chkNovedades.setSelected(false);
        for (Node campo : List.of(txtNombre, txtApellido1, dpFechaNacimiento, boxSexo, cbProvincia, txtIban,
                rbBasica.getParent())) {
            quitarError(campo);
        }
        ocultarErrores();
    }

    private boolean formularioVacio() {
        return txtNombre.getText().isBlank()
                && txtApellido1.getText().isBlank()
                && txtApellido2.getText().isBlank()
                && textoFecha().isEmpty()
                && grupoSexo.getSelectedToggle() == null
                && cbProvincia.getValue() == null
                && rbBasica.isSelected()
                && clasesElegidas().isEmpty()
                && txtIban.getText().isBlank();
    }

    private List<String> clasesElegidas() {
        List<String> elegidas = new ArrayList<>();
        clasesMarcadas.forEach((clase, marcada) -> {
            if (marcada.get()) {
                elegidas.add(clase);
            }
        });
        return elegidas;
    }

    private void actualizarResumenClases() {
        List<String> elegidas = clasesElegidas();
        lblClasesElegidas.setText(elegidas.isEmpty()
                ? "Ninguna clase marcada. Puedes marcar varias."
                : "Marcadas (" + elegidas.size() + "): " + String.join(", ", elegidas));
    }

    private String textoFecha() {
        String texto = dpFechaNacimiento.getEditor().getText();
        return texto == null ? "" : texto.trim();
    }

    private static LocalDate parsearFecha(String texto) {
        String limpio = texto.trim().replace('-', '/').replace('.', '/');
        return LocalDate.parse(limpio, FORMATO_FECHA);
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }

    private void actualizarEstado(String mensaje, boolean esAviso) {
        lblEstado.setText(mensaje);
        lblEstado.getStyleClass().removeAll("estado-ok", "estado-aviso");
        lblEstado.getStyleClass().add(esAviso ? "estado-aviso" : "estado-ok");
    }

    private Alert crearAlerta(Alert.AlertType tipo, String cabecera, String contenido, ButtonType... botones) {
        Alert alerta = new Alert(tipo, contenido, botones);
        alerta.setTitle("GymFit Manager");
        alerta.setHeaderText(cabecera);
        if (raiz.getScene() != null) {
            alerta.initOwner(raiz.getScene().getWindow());
        }
        alerta.getDialogPane().getStylesheets().add(
                AltaSocioController.class.getResource("estilos.css").toExternalForm());
        return alerta;
    }
}
