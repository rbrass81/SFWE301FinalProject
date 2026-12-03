package org.example;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.DemoApplicationService.ApplicationSummary;

final class MyApplications {
    private final DemoApplicationService service;
    private final TableView<ApplicationSummary> table = new TableView<>();

    MyApplications(DemoApplicationService service) {
        this.service = service;
    }

    Parent createView() {
        TableColumn<ApplicationSummary, String> scholarship = new TableColumn<>("Scholarship");
        scholarship.setCellValueFactory(row ->
                new ReadOnlyStringWrapper(row.getValue().scholarshipName()));

        TableColumn<ApplicationSummary, String> status = new TableColumn<>("Status");
        status.setCellValueFactory(row -> new ReadOnlyStringWrapper(row.getValue().status()));

        table.getColumns().setAll(java.util.List.of(scholarship, status));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("You haven't submitted any applications yet."));

        VBox view = new VBox(table);
        view.setPadding(new Insets(24));
        VBox.setVgrow(table, Priority.ALWAYS);
        return view;
    }

    void refresh() {
        table.getItems().setAll(service.listSubmittedApplications());
    }
}
