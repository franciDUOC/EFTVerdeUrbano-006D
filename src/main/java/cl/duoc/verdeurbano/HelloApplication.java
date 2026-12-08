package cl.duoc.verdeurbano;

import cl.duoc.verdeurbano.controller.MainController;
import cl.duoc.verdeurbano.dao.OrdenMySqlDAO;
import cl.duoc.verdeurbano.repository.VerdeUrbanoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(HelloApplication.class.getResource("verdeurbano.css").toExternalForm());

        // El DAO llega al repository por constructor y el repository al controller
        VerdeUrbanoRepository repository = new VerdeUrbanoRepository(new OrdenMySqlDAO());
        MainController controller = loader.getController();
        controller.setRepository(repository);

        stage.setTitle("VerdeUrbano - Solicitudes de jardinería");
        stage.setScene(scene);
        stage.show();
    }
}
