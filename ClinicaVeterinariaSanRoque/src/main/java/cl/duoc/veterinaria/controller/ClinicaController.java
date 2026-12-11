package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.exception.ValidacionNegocioException;
import cl.duoc.veterinaria.model.*;
import cl.duoc.veterinaria.repository.ClinicaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ClinicaController {

    // KPIs superiores
    @FXML private Label lblCuposConsulta;
    @FXML private Label lblCuposCirugia;
    @FXML private Label lblCuposPeluqueria;
    @FXML private Label lblIngresosActivos;

    // Filtros
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;

    // Tabla principal
    @FXML private TableView<AtencionVeterinaria> tblAtenciones;
    @FXML private TableColumn<AtencionVeterinaria, String> colCodigo;
    @FXML private TableColumn<AtencionVeterinaria, String> colTipo;
    @FXML private TableColumn<AtencionVeterinaria, String> colMascota;
    @FXML private TableColumn<AtencionVeterinaria, String> colTutor;
    @FXML private TableColumn<AtencionVeterinaria, String> colEstado;
    @FXML private TableColumn<AtencionVeterinaria, String> colTotal;

    // Formulario de Tutor
    @FXML private TextField txtRutTutor;
    @FXML private TextField txtNombreTutor;
    @FXML private TextField txtTelefonoTutor;

    // Formulario General de Atención
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombreMascota;
    @FXML private Spinner<Integer> spnDiasHosp;
    @FXML private TextField txtTarifaBase;
    @FXML private ComboBox<EstadoAtencion> cmbEstado;

    // Paneles dinámicos según subclase
    @FXML private VBox paneConsulta;
    @FXML private TextField txtPesoKg;
    @FXML private ComboBox<String> cmbTipoConsulta;

    @FXML private VBox paneCirugia;
    @FXML private Spinner<Integer> spnDuracionMin;
    @FXML private CheckBox chkAnestesia;

    @FXML private VBox panePeluqueria;
    @FXML private ComboBox<String> cmbTamanoMascota;
    @FXML private ComboBox<String> cmbServicioExtra;

    // Resumen polimórfico y mensajes
    @FXML private TextArea txtDetalleClinico;
    @FXML private Label lblMensajeEstado;

    private ClinicaRepository repository;
    private final ObservableList<AtencionVeterinaria> datosTabla = FXCollections.observableArrayList();
    private final NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private boolean modoEdicion = false;

    @FXML
    public void initialize() {
        configurarControles();
        configurarTabla();

        try {
            repository = new ClinicaRepository();
            refrescarTodo();
            mostrarExito("Conectado a MySQL. Base de datos sincronizada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError("Error de conexión inicial: " + e.getMessage());
        }
    }

    private void configurarControles() {
        cmbTipoServicio.setItems(FXCollections.observableArrayList("CONSULTA", "CIRUGIA", "PELUQUERIA"));
        cmbTipoServicio.setValue("CONSULTA");
        cmbTipoServicio.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPanelesEspecificos(newVal));
        actualizarPanelesEspecificos("CONSULTA");

        cmbTipoConsulta.setItems(FXCollections.observableArrayList(AtencionConsulta.TIPOS_VALIDOS));
        cmbTipoConsulta.setValue("General");

        cmbTamanoMascota.setItems(FXCollections.observableArrayList(AtencionPeluqueria.TAMANOS_VALIDOS));
        cmbTamanoMascota.setValue("Mediano");

        cmbServicioExtra.setItems(FXCollections.observableArrayList(AtencionPeluqueria.EXTRAS_VALIDOS));
        cmbServicioExtra.setValue("Ninguno");

        cmbEstado.setItems(FXCollections.observableArrayList(EstadoAtencion.values()));
        cmbEstado.setValue(EstadoAtencion.INGRESADO);

        spnDiasHosp.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 15, 0));
        spnDuracionMin.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(15, 360, 45, 15));

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "CONSULTA", "CIRUGIA", "PELUQUERIA"));
        cmbFiltroTipo.setValue("TODOS");

        cmbFiltroEstado.setItems(FXCollections.observableArrayList(
                "TODOS", "INGRESADO", "EN_ATENCION", "EN_OBSERVACION", "ALTA_ENTREGADA"
        ));
        cmbFiltroEstado.setValue("TODOS");

        txtBuscar.textProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoAtencion()));
        colMascota.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreMascota()));
        colTutor.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getTutor().getNombreCompleto() + " (" + cell.getValue().getTutor().getRut() + ")"
        ));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().name()));
        colTotal.setCellValueFactory(cell -> new SimpleStringProperty(
                formatoCLP.format(cell.getValue().calcularCostoTotalAtencion())
        ));

        tblAtenciones.setItems(datosTabla);
        tblAtenciones.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarAtencionEnFormulario(newSel);
            }
        });
    }

    private void actualizarPanelesEspecificos(String tipo) {
        boolean esConsulta = "CONSULTA".equals(tipo);
        boolean esCirugia = "CIRUGIA".equals(tipo);
        boolean esPeluqueria = "PELUQUERIA".equals(tipo);

        paneConsulta.setVisible(esConsulta);
        paneConsulta.setManaged(esConsulta);

        paneCirugia.setVisible(esCirugia);
        paneCirugia.setManaged(esCirugia);

        panePeluqueria.setVisible(esPeluqueria);
        panePeluqueria.setManaged(esPeluqueria);
    }

    @FXML
    private void onBuscarTutor() {
        if (repository == null) return;
        String rut = txtRutTutor.getText();
        if (rut == null || rut.trim().isEmpty()) {
            mostrarError("Ingresa un RUT para buscar.");
            return;
        }
        try {
            Optional<Tutor> tutorOpt = repository.buscarTutorPorRut(rut);
            if (tutorOpt.isPresent()) {
                Tutor t = tutorOpt.get();
                txtRutTutor.setText(t.getRut());
                txtNombreTutor.setText(t.getNombreCompleto());
                txtTelefonoTutor.setText(t.getTelefono());
                mostrarExito("Tutor encontrado y autocompletado.");
            } else {
                mostrarAdvertencia("RUT no registrado aún. Completa los datos para crearlo al guardar.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardarAtencion() {
        if (repository == null) return;
        try {
            AtencionVeterinaria atencion = construirDesdeFormulario();
            if (modoEdicion) {
                repository.actualizarAtencion(atencion);
                mostrarExito("Atención " + atencion.getCodigo() + " actualizada correctamente.");
            } else {
                repository.registrarAtencion(atencion);
                mostrarExito("Atención " + atencion.getCodigo() + " registrada exitosamente.");
            }
            refrescarTodo();
            onLimpiarFormulario();
        } catch (ValidacionNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        if (repository == null) return;
        AtencionVeterinaria seleccionada = tblAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Selecciona una atención en la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstado(seleccionada.getCodigo());
            refrescarTodo();
            mostrarExito("Estado de " + seleccionada.getCodigo() + " avanzado a " + seleccionada.getEstado().name() + ".");
        } catch (ValidacionNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarAtencion() {
        if (repository == null) return;
        AtencionVeterinaria seleccionada = tblAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAdvertencia("Selecciona una atención en la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar atención " + seleccionada.getCodigo() + "?");
        confirm.setContentText("Mascota: " + seleccionada.getNombreMascota() + "\nEsta acción eliminará el registro de MySQL.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminarAtencion(seleccionada.getCodigo());
                refrescarTodo();
                onLimpiarFormulario();
                mostrarExito("Atención " + seleccionada.getCodigo() + " eliminada.");
            } catch (ValidacionNegocioException | PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    private void onLimpiarFormulario() {
        modoEdicion = false;
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtNombreMascota.clear();
        spnDiasHosp.getValueFactory().setValue(0);
        txtTarifaBase.clear();
        cmbEstado.setValue(EstadoAtencion.INGRESADO);
        cmbTipoServicio.setValue("CONSULTA");

        txtRutTutor.clear();
        txtNombreTutor.clear();
        txtTelefonoTutor.clear();

        txtPesoKg.clear();
        cmbTipoConsulta.setValue("General");
        spnDuracionMin.getValueFactory().setValue(45);
        chkAnestesia.setSelected(false);
        cmbTamanoMascota.setValue("Mediano");
        cmbServicioExtra.setValue("Ninguno");

        txtDetalleClinico.clear();
        tblAtenciones.getSelectionModel().clearSelection();
    }

    @FXML
    private void onSincronizarBD() {
        if (repository == null) return;
        try {
            repository.sincronizarDesdeBD();
            refrescarTodo();
            mostrarExito("Datos recargados desde MySQL.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private AtencionVeterinaria construirDesdeFormulario() throws ValidacionNegocioException {
        Tutor tutor = new Tutor(
                txtRutTutor.getText(),
                txtNombreTutor.getText(),
                txtTelefonoTutor.getText()
        );

        String codigo = txtCodigo.getText();
        String mascota = txtNombreMascota.getText();
        int dias = spnDiasHosp.getValue();
        EstadoAtencion estado = cmbEstado.getValue();

        int tarifaBase;
        try {
            tarifaBase = Integer.parseInt(txtTarifaBase.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionNegocioException("La tarifa base debe ser un número entero válido (sin puntos ni signos).");
        }

        String tipo = cmbTipoServicio.getValue();
        return switch (tipo) {
            case "CONSULTA" -> {
                double peso;
                try {
                    peso = Double.parseDouble(txtPesoKg.getText().trim().replace(",", "."));
                } catch (NumberFormatException e) {
                    throw new ValidacionNegocioException("El peso en kg debe ser un número válido (Ej: 12.5).");
                }
                yield new AtencionConsulta(codigo, mascota, dias, tarifaBase, estado, tutor,
                        peso, cmbTipoConsulta.getValue());
            }
            case "CIRUGIA" -> new AtencionCirugia(codigo, mascota, dias, tarifaBase, estado, tutor,
                    spnDuracionMin.getValue(), chkAnestesia.isSelected());
            case "PELUQUERIA" -> new AtencionPeluqueria(codigo, mascota, dias, tarifaBase, estado, tutor,
                    cmbTamanoMascota.getValue(), cmbServicioExtra.getValue());
            default -> throw new ValidacionNegocioException("Selecciona un tipo de servicio válido.");
        };
    }

    private void cargarAtencionEnFormulario(AtencionVeterinaria a) {
        modoEdicion = true;
        txtCodigo.setDisable(true);
        txtCodigo.setText(a.getCodigo());
        txtNombreMascota.setText(a.getNombreMascota());
        spnDiasHosp.getValueFactory().setValue(a.getDiasHospitalizacion());
        txtTarifaBase.setText(String.valueOf(a.getTarifaBase()));
        cmbEstado.setValue(a.getEstado());

        txtRutTutor.setText(a.getTutor().getRut());
        txtNombreTutor.setText(a.getTutor().getNombreCompleto());
        txtTelefonoTutor.setText(a.getTutor().getTelefono());

        cmbTipoServicio.setValue(a.getTipoAtencion());

        if (a instanceof AtencionConsulta c) {
            txtPesoKg.setText(String.valueOf(c.getPesoKg()));
            cmbTipoConsulta.setValue(c.getTipoConsulta());
        } else if (a instanceof AtencionCirugia cir) {
            spnDuracionMin.getValueFactory().setValue(cir.getDuracionMinutos());
            chkAnestesia.setSelected(cir.isRequiereAnestesiaGeneral());
        } else if (a instanceof AtencionPeluqueria p) {
            cmbTamanoMascota.setValue(p.getTamanoMascota());
            cmbServicioExtra.setValue(p.getServicioExtra());
        }

        // Demostración polimórfica de costos, cobertura e indicaciones
        int totalNormal = a.calcularCostoTotalAtencion();
        int totalDesc10 = totalNormal;
        try {
            totalDesc10 = a.calcularCostoTotalAtencion(10.0);
        } catch (ValidacionNegocioException ignored) {
        }

        String resumen = "FICHA CLÍNICA: " + a.getCodigo() + " (" + a.getTipoAtencion() + ")\n" +
                "• Total a pagar: " + formatoCLP.format(totalNormal) +
                "  |  Con 10% dcto. convenio: " + formatoCLP.format(totalDesc10) + "\n" +
                "• Cobertura seguro clínico: " + formatoCLP.format(a.calcularCobertura()) + "\n" +
                "• Indicación: " + a.generarIndicacionCuidado();
        txtDetalleClinico.setText(resumen);
    }

    private void refrescarTodo() {
        aplicarFiltros();
        actualizarKPIs();
    }

    private void aplicarFiltros() {
        if (repository == null) return;
        List<AtencionVeterinaria> filtradas = repository.filtrar(
                txtBuscar.getText(),
                cmbFiltroTipo.getValue(),
                cmbFiltroEstado.getValue()
        );
        datosTabla.setAll(filtradas);
    }

    private void actualizarKPIs() {
        if (repository == null) return;
        lblCuposConsulta.setText(repository.contarActivasPorTipo("CONSULTA") + " / 12");
        lblCuposCirugia.setText(repository.contarActivasPorTipo("CIRUGIA") + " / 4");
        lblCuposPeluqueria.setText(repository.contarActivasPorTipo("PELUQUERIA") + " / 6");
        lblIngresosActivos.setText(formatoCLP.format(repository.calcularIngresosTotalesActivos()));
    }

    private void mostrarExito(String msg) {
        lblMensajeEstado.setStyle("-fx-text-fill: #1b5e20; -fx-font-weight: bold;");
        lblMensajeEstado.setText("✔ " + msg);
    }

    private void mostrarAdvertencia(String msg) {
        lblMensajeEstado.setStyle("-fx-text-fill: #e65100; -fx-font-weight: bold;");
        lblMensajeEstado.setText("⚠ " + msg);
    }

    private void mostrarError(String msg) {
        lblMensajeEstado.setStyle("-fx-text-fill: #b71c1c; -fx-font-weight: bold;");
        lblMensajeEstado.setText("✖ " + msg);
    }
}