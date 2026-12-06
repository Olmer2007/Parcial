package com.elcacique.parking.ui;

import com.elcacique.parking.exception.InvalidDateTimeException;
import com.elcacique.parking.exception.ParkingException;
import com.elcacique.parking.model.BillDetail;
import com.elcacique.parking.model.CashClose;
import com.elcacique.parking.model.ParkingZone;
import com.elcacique.parking.model.Ticket;
import com.elcacique.parking.model.VehicleType;
import com.elcacique.parking.service.ParkingService;
import com.elcacique.parking.util.DateTimeUtil;
import com.elcacique.parking.util.PlateUtil;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.function.Function;


public class MainView {

    @FunctionalInterface
    private interface Action {
        void execute() throws Exception;
    }

    private final ParkingService service;
    private final BorderPane root = new BorderPane();

    private final ObservableList<Ticket> rows = FXCollections.observableArrayList();
    private final TableView<Ticket> table = new TableView<>(rows);
    private final Label freeSpotsLabel = new Label();
    private final Label statusLabel = new Label("Listo.");

    private final CheckBox useSystemTime = new CheckBox("Usar la hora del computador");
    private final TextField manualTime = new TextField();

    private final TextField entryPlate = new TextField();
    private final ComboBox<VehicleType> typeBox = new ComboBox<>();
    private final CheckBox electricBox = new CheckBox("Vehículo eléctrico (convenio con la Alcaldía)");

    private final TextField exitPlate = new TextField();
    private final TextField kwhField = new TextField();
    private final VBox kwhBox;
    private final TextArea detailArea = new TextArea();

    private final TextField cancelPlate = new TextField();
    private final DatePicker closeDate = new DatePicker(LocalDate.now());

    public MainView(ParkingService service) {
        this.service = service;
        this.kwhBox = field("Energía consumida (kWh)", kwhField);
        setupControls();
        root.setTop(buildHeader());
        root.setCenter(buildCenter());
        root.setRight(buildSidePanel());
        refresh();
    }

    public BorderPane getRoot() {
        return root;
    }



    private void setupControls() {
        useSystemTime.setSelected(true);
        manualTime.setPromptText("dd/MM/yyyy HH:mm");
        manualTime.disableProperty().bind(useSystemTime.selectedProperty());

        entryPlate.setPromptText("Ej. ABC123 o ABC12D");
        typeBox.getItems().addAll(VehicleType.values());
        typeBox.getSelectionModel().selectFirst();
        typeBox.setMaxWidth(Double.MAX_VALUE);
        typeBox.valueProperty().addListener((obs, oldType, newType) -> updateElectricOption());
        updateElectricOption();

        exitPlate.setPromptText("Placa del vehículo que sale");
        kwhField.setPromptText("Ej. 12,5");
        exitPlate.textProperty().addListener((obs, oldText, newText) -> updateKwhVisibility());
        updateKwhVisibility();

        cancelPlate.setPromptText("Placa del registro a anular");

        detailArea.setEditable(false);
        detailArea.setWrapText(true);
        detailArea.setPrefRowCount(11);
        detailArea.setPromptText("Aquí aparece el detalle de la cuenta.");

        closeDate.setMaxWidth(Double.MAX_VALUE);
        closeDate.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : date.format(DateTimeUtil.DATE);
            }

            @Override
            public LocalDate fromString(String text) {
                try {
                    return text == null || text.isBlank() ? null : LocalDate.parse(text.strip(), DateTimeUtil.DATE);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
    }

    private VBox buildHeader() {
        Label title = new Label("Parqueadero El Cacique");
        title.getStyleClass().add("title-label");
        freeSpotsLabel.getStyleClass().add("stats-label");
        VBox header = new VBox(4, title, freeSpotsLabel);
        header.getStyleClass().add("header");
        return header;
    }

    private VBox buildCenter() {
        Label title = new Label("Vehículos que están adentro");
        title.getStyleClass().add("section-title");

        table.getColumns().add(column("Recibo", t -> t.getId()));
        table.getColumns().add(column("Placa", t -> t.getVehicle().getPlate()));
        table.getColumns().add(column("Tipo", t -> t.getVehicle().getType().getDisplayName()));
        table.getColumns().add(column("Eléctrico", t -> t.getVehicle().isElectric() ? "Sí" : "No"));
        table.getColumns().add(column("Ingreso", t -> DateTimeUtil.format(t.getEntryTime())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No hay vehículos dentro del parqueadero."));
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldTicket, ticket) -> {
            if (ticket != null) {
                exitPlate.setText(ticket.getVehicle().getPlate());
                cancelPlate.setText(ticket.getVehicle().getPlate());
            }
        });

        statusLabel.getStyleClass().add("status-label");
        statusLabel.setWrapText(true);

        VBox center = new VBox(10, title, table, statusLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
        center.setPadding(new Insets(14));
        return center;
    }

    private VBox buildSidePanel() {
        Label timeTitle = new Label("Hora del registro");
        timeTitle.getStyleClass().add("section-title");
        VBox timeBox = new VBox(6, timeTitle, useSystemTime, manualTime);

        TabPane tabs = new TabPane(buildEntryTab(), buildExitTab(), buildCancelTab(), buildCloseTab());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Label detailTitle = new Label("Detalle de la cuenta");
        detailTitle.getStyleClass().add("section-title");
        VBox detailBox = new VBox(6, detailTitle, detailArea);

        VBox side = new VBox(14, timeBox, tabs, detailBox);
        side.setPadding(new Insets(14, 14, 14, 0));
        side.setPrefWidth(410);
        side.setMinWidth(410);
        return side;
    }

    private Tab buildEntryTab() {
        Button register = new Button("Registrar entrada");
        register.setOnAction(e -> onCheckIn());
        return tab("Entrada", new VBox(12, field("Placa", entryPlate), field("Tipo de vehículo", typeBox),
                electricBox, register));
    }

    private Tab buildExitTab() {
        Button preview = new Button("Calcular cuenta");
        preview.getStyleClass().add("secondary-button");
        preview.setOnAction(e -> onPreview());
        Button register = new Button("Registrar salida");
        register.setOnAction(e -> onCheckOut());
        return tab("Salida", new VBox(12, field("Placa", exitPlate), kwhBox, new HBox(10, preview, register)));
    }

    private Tab buildCancelTab() {
        Label hint = new Label("El puesto se libera, no se cobra nada y queda la constancia.");
        hint.setWrapText(true);
        hint.getStyleClass().add("field-label");
        Button cancel = new Button("Anular registro");
        cancel.getStyleClass().add("danger-button");
        cancel.setOnAction(e -> onCancel());
        return tab("Anulación", new VBox(12, field("Placa", cancelPlate), hint, cancel));
    }

    private Tab buildCloseTab() {
        Button generate = new Button("Generar cierre de caja");
        generate.setOnAction(e -> onCashClose());
        return tab("Cierre de caja", new VBox(12, field("Fecha del cierre", closeDate), generate));
    }

    private Tab tab(String title, VBox content) {
        content.setPadding(new Insets(14));
        Tab tab = new Tab(title, content);
        tab.setClosable(false);
        return tab;
    }

    private VBox field(String labelText, Node control) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        return new VBox(4, label, control);
    }

    private TableColumn<Ticket, String> column(String title, Function<Ticket, String> extractor) {
        TableColumn<Ticket, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(extractor.apply(cell.getValue())));
        return column;
    }




    private void updateElectricOption() {
        VehicleType type = typeBox.getValue();
        boolean allowed = type != null && type.allowsElectric();
        electricBox.setVisible(allowed);
        electricBox.setManaged(allowed);
        if (!allowed) {
            electricBox.setSelected(false);
        }
    }


    private void updateKwhVisibility() {
        boolean show = service.findActive(exitPlate.getText())
                .map(ticket -> ticket.getVehicle().isElectric()).orElse(false);
        kwhBox.setVisible(show);
        kwhBox.setManaged(show);
        if (!show) {
            kwhField.clear();
        }
    }



    private void onCheckIn() {
        run(() -> {
            Ticket ticket = service.checkIn(typeBox.getValue(), entryPlate.getText(),
                    electricBox.isVisible() && electricBox.isSelected(), readTime());
            entryPlate.clear();
            refresh();
            setStatus("Entrada registrada: recibo " + ticket.getId() + ", placa " + ticket.getVehicle().getPlate() + ".");
        });
    }

    private void onPreview() {
        run(() -> {
            BillDetail detail = service.previewCheckOut(exitPlate.getText(), readTime(), kwhField.getText());
            detailArea.setText(BillFormatter.format(
                    "Vista previa — " + PlateUtil.normalize(exitPlate.getText()), detail));
            setStatus("Cuenta calculada. Todavía no se registró la salida.");
        });
    }

    private void onCheckOut() {
        run(() -> {
            String plate = PlateUtil.normalize(exitPlate.getText());
            BillDetail detail = service.checkOut(plate, readTime(), kwhField.getText());
            detailArea.setText(BillFormatter.format("Cuenta cobrada — " + plate, detail));
            exitPlate.clear();
            kwhField.clear();
            refresh();
            setStatus("Salida registrada. Total cobrado: " + BillFormatter.money(detail.total()) + ".");
        });
    }

    private void onCancel() {
        run(() -> {
            String plate = PlateUtil.normalize(cancelPlate.getText());
            service.cancel(plate, readTime());
            cancelPlate.clear();
            refresh();
            setStatus("Registro anulado: placa " + plate + ". Puesto liberado, sin cobro.");
        });
    }

    private void onCashClose() {
        run(() -> {
            LocalDate date = closeDate.getValue();
            if (date == null) {
                throw new InvalidDateTimeException("Seleccione la fecha del cierre (dd/MM/yyyy).");
            }
            CashClose close = service.buildCashClose(date);
            Path file = service.saveCashClose(close);
            setStatus("Cierre de caja generado: " + file.getFileName() + ".");
            Alerts.info("Cierre de caja " + date.format(DateTimeUtil.DATE), BillFormatter.formatClose(close, file));
        });
    }



    private LocalDateTime readTime() throws InvalidDateTimeException {
        return useSystemTime.isSelected() ? DateTimeUtil.now() : DateTimeUtil.parse(manualTime.getText());
    }

    private void refresh() {
        rows.setAll(service.getActiveTickets());
        freeSpotsLabel.setText("Puestos libres — Carros: " + service.getFreeSpots(ParkingZone.CAR_ZONE)
                + " de " + ParkingZone.CAR_ZONE.getCapacity()
                + "   |   Motos: " + service.getFreeSpots(ParkingZone.MOTORCYCLE_ZONE)
                + " de " + ParkingZone.MOTORCYCLE_ZONE.getCapacity()
                + "   |   Adentro: " + rows.size());
        updateKwhVisibility();
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }


    private void run(Action action) {
        try {
            action.execute();
        } catch (ParkingException e) {
            setStatus(e.getMessage());
            Alerts.error(e.getMessage());
        } catch (Exception e) {
            Alerts.error("Ocurrió un error inesperado y la operación no se completó: " + e.getMessage());
        }
    }
}
