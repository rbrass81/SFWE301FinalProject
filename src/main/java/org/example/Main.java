package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        if (getParameters().getRaw().contains("--review-demo")) {
            ApplicationReview review = new ApplicationReview(new DemoReviewService());
            stage.setTitle("Application Review Demo");
            stage.setScene(new Scene(review.createView(), 560, 470));
            stage.show();
            return;
        }

        if (getParameters().getRaw().contains("--application-demo")) {
            DemoApplicationService service = new DemoApplicationService();
            MyApplications myApplications = new MyApplications(service);

            Tab submission = new Tab("Submit Application", new SubmitApplication(service).createView());
            Tab tracking = new Tab("My Applications", myApplications.createView());
            TabPane tabs = new TabPane(submission, tracking);
            tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            tracking.setOnSelectionChanged(event -> {
                if (tracking.isSelected()) {
                    myApplications.refresh();
                }
            });

            stage.setTitle("Scholarship Applications Demo");
            stage.setScene(new Scene(tabs, 560, 380));
            stage.show();
            return;
        }
        
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Login.fxml")
        );

        Scene scene = new Scene(loader.load());

        stage.setTitle("My Application");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
