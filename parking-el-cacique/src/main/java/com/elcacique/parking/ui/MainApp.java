package com.elcacique.parking.ui;

import com.elcacique.parking.exception.StorageException;
import com.elcacique.parking.repository.CsvTicketRepository;
import com.elcacique.parking.repository.ErrorLogger;
import com.elcacique.parking.repository.TextCashCloseRepository;
import com.elcacique.parking.service.FeeCalculator;
import com.elcacique.parking.service.ParkingService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.nio.file.Path;

public class MainApp extends Application {


    private static final Path DATA_DIR = Path.of("datos");

    @Override
    public void start(Stage stage) {

        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> Platform.runLater(
                () -> Alerts.error("Ocurrió un error inesperado: " + error.getMessage())));
        try {
            ParkingService service = new ParkingService(
                    new CsvTicketRepository(DATA_DIR, new ErrorLogger(DATA_DIR.resolve("errores.log"))),
                    new TextCashCloseRepository(DATA_DIR),
                    new FeeCalculator());
            MainView view = new MainView(service);
            Scene scene = new Scene(view.getRoot(), 1120, 740);
            scene.getStylesheets().add(Theme.stylesheet());
            stage.setTitle("Parqueadero El Cacique");
            stage.setScene(scene);
            stage.setMinWidth(980);
            stage.setMinHeight(660);
            stage.show();
            if (!service.getStartupWarnings().isEmpty()) {
                Alerts.warning(String.join("\n\n", service.getStartupWarnings()));
            }
        } catch (StorageException e) {
            Alerts.error("No se pudo iniciar la aplicación porque no se pueden leer o crear los archivos de datos.\n\n"
                    + e.getMessage());
            Platform.exit();
        }
    }
}
