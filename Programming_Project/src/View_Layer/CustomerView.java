package View_Layer;
import Controller_Layer.CustomerController;
import Model_Layer.Booking;
import Model_Layer.Vehicle;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.LocalDate;
public class CustomerView {
    private Stage stage;
    private CustomerController controller;
    private String customerName;
    public CustomerView(Stage stage, String customerName) {
        this.stage = stage;
        this.customerName = customerName;
        this.controller = new CustomerController(customerName, "C-" + System.currentTimeMillis());
    }
    public Parent getView() {
        BorderPane root = new BorderPane();
        HBox header = new HBox(20);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: #007bff;");
        Label welcome = new Label("Welcome, " + customerName);
        welcome.setStyle("-fx-text-fill: white; -fx-font-size: 18px;");
        Button logout = new Button("Logout");
        logout.setOnAction(e -> {
            LoginView login = new LoginView(stage);
            stage.setScene(new Scene(login.getView(), 400, 500));
        });
        header.getChildren().addAll(welcome, logout);     
        // Tab Pane for multiple sections
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE); // CORRECTED LINE       
        // Tab 1: Rent Vehicle with sub-tabs for vehicle types
        Tab rentTab = new Tab("Rent Vehicle", createRentContent());       
        // Tab 2: My Bookings
        Tab bookingsTab = new Tab("My Bookings", createMyBookingsContent());       
        tabPane.getTabs().addAll(rentTab, bookingsTab);      
        root.setTop(header);
        root.setCenter(tabPane);
        return root;
    }  
    private VBox createRentContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));      
        // Sub-tab pane for vehicle types
        TabPane vehicleTypeTabs = new TabPane();
        vehicleTypeTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);       
        // Cars Tab
        Tab carsTab = new Tab("Cars", createVehicleTable("car"));
        Tab vansTab = new Tab("Vans", createVehicleTable("van"));
        Tab bikesTab = new Tab("Bikes", createVehicleTable("bike"));
        Tab allTab = new Tab("All Vehicles", createVehicleTable("all"));
        vehicleTypeTabs.getTabs().addAll(carsTab, vansTab, bikesTab, allTab);        
        // Rental controls 
        HBox rentBox = new HBox(10);
        DatePicker startDate = new DatePicker();
        DatePicker endDate = new DatePicker();
        ComboBox<String> payMethod = new ComboBox<>();
        payMethod.getItems().addAll("Credit Card", "Cash", "PayPal");
        payMethod.setPromptText("Payment Method");     
        Button rentBtn = new Button("Rent & Pay");
        rentBtn.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");       
        rentBtn.setOnAction(e -> {
            Tab currentTab = vehicleTypeTabs.getSelectionModel().getSelectedItem();
            VBox currentContent = (VBox) currentTab.getContent();
            TableView<Vehicle> currentTable = (TableView<Vehicle>) currentContent.getChildren().get(0);         
            Vehicle selected = currentTable.getSelectionModel().getSelectedItem();
            if(selected == null || startDate.getValue() == null || endDate.getValue() == null || payMethod.getValue() == null) {
                Alert a = new Alert(Alert.AlertType.WARNING, "Please select vehicle, dates and payment method.");
                a.show();
                return;
            }      
            if (startDate.getValue().isBefore(LocalDate.now())) {
                Alert a = new Alert(Alert.AlertType.WARNING, "Start date cannot be in the past.");
                a.show();
                return;
            }         
            if (endDate.getValue().isBefore(startDate.getValue())) {
                Alert a = new Alert(Alert.AlertType.WARNING, "End date must be after start date.");
                a.show();
                return;
            }          
            boolean success = controller.processRental(selected, startDate.getValue(), endDate.getValue(), payMethod.getValue());
            if(success) {
                // Refresh all tables
                refreshAllTables(vehicleTypeTabs);
                startDate.setValue(null);
                endDate.setValue(null);
                payMethod.setValue(null);
            }
        });      
        rentBox.getChildren().addAll(
            new Label("From:"), startDate, 
            new Label("To:"), endDate, 
            payMethod, rentBtn
        );     
        content.getChildren().addAll(
            new Label("Browse Available Vehicles:"),
            vehicleTypeTabs, 
            rentBox
        );
        return content;
    }   
    private VBox createVehicleTable(String type) {
        VBox layout = new VBox(10);   
        TableView<Vehicle> table = new TableView<>();    
        TableColumn<Vehicle, String> brandCol = new TableColumn<>("Brand");
        brandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));
        TableColumn<Vehicle, String> modelCol = new TableColumn<>("Model");
        modelCol.setCellValueFactory(new PropertyValueFactory<>("model"));
        TableColumn<Vehicle, Double> priceCol = new TableColumn<>("Price/Day");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));
        priceCol.setCellFactory(tc -> new TableCell<Vehicle, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));
                }
            }
        });
        TableColumn<Vehicle, String> detailsCol = new TableColumn<>("Details");
        detailsCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().toString())
        );
        TableColumn<Vehicle, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().isAvailable() ? "Available" : "Rented"
            )
        );
        table.getColumns().addAll(brandCol, modelCol, priceCol, detailsCol, statusCol);
        // Load appropriate data based on type
        switch (type.toLowerCase()) {
            case "car":
                table.setItems(controller.getAvailableCars());
                break;
            case "van":
                table.setItems(controller.getAvailableVans());
                break;
            case "bike":
                table.setItems(controller.getAvailableBikes());
                break;
            case "all":
                table.setItems(controller.getAllAvailableVehicles());
                break;
        } 
        // Refresh button
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> {
            switch (type.toLowerCase()) {
                case "car":
                    table.setItems(controller.getAvailableCars());
                    break;
                case "van":
                    table.setItems(controller.getAvailableVans());
                    break;
                case "bike":
                    table.setItems(controller.getAvailableBikes());
                    break;
                case "all":
                    table.setItems(controller.getAllAvailableVehicles());
                    break;
            }
            table.refresh();
        });   
        HBox controls = new HBox(10, refreshBtn);
        layout.getChildren().addAll(table, controls);
        return layout;
    }   
    private void refreshAllTables(TabPane vehicleTypeTabs) {
        for (Tab tab : vehicleTypeTabs.getTabs()) {
            VBox content = (VBox) tab.getContent();
            TableView<Vehicle> table = (TableView<Vehicle>) content.getChildren().get(0);          
            String tabText = tab.getText();
            switch (tabText) {
                case "Cars":
                    table.setItems(controller.getAvailableCars());
                    break;
                case "Vans":
                    table.setItems(controller.getAvailableVans());
                    break;
                case "Bikes":
                    table.setItems(controller.getAvailableBikes());
                    break;
                case "All Vehicles":
                    table.setItems(controller.getAllAvailableVehicles());
                    break;
            }
            table.refresh();
        }
    }  
    private VBox createMyBookingsContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));      
        Label title = new Label("My Booking History");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");      
        TableView<Booking> table = new TableView<>();      
        TableColumn<Booking, String> vehicleCol = new TableColumn<>("Vehicle");
        vehicleCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getVehicle().getBrand() + " " + 
                cellData.getValue().getVehicle().getModel() + 
                " (" + cellData.getValue().getVehicleId() + ")"
            )
        );     
        TableColumn<Booking, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> {
            Vehicle v = cellData.getValue().getVehicle();
            if (v instanceof Model_Layer.Car) return new javafx.beans.property.SimpleStringProperty("Car");
            if (v instanceof Model_Layer.Van) return new javafx.beans.property.SimpleStringProperty("Van");
            if (v instanceof Model_Layer.MotorBike) return new javafx.beans.property.SimpleStringProperty("Bike");
            return new javafx.beans.property.SimpleStringProperty("Unknown");
        });       
        TableColumn<Booking, String> dateCol = new TableColumn<>("Rental Period");
        dateCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getStartDate() + " to " + 
                cellData.getValue().getEndDate()
            )
        );       
        TableColumn<Booking, String> daysCol = new TableColumn<>("Days");
        daysCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                String.valueOf(cellData.getValue().getDurationDays())
            )
        );      
        TableColumn<Booking, String> costCol = new TableColumn<>("Total Cost");
        costCol.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                String.format("$%.2f", cellData.getValue().getTotalCost())
            )
        );     
        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            LocalDate endDate = cellData.getValue().getEndDate();
            LocalDate startDate = cellData.getValue().getStartDate();
            if (endDate.isBefore(LocalDate.now())) {
                return new javafx.beans.property.SimpleStringProperty("Completed");
            } else if (startDate.isAfter(LocalDate.now())) {
                return new javafx.beans.property.SimpleStringProperty("Upcoming");
            } else {
                return new javafx.beans.property.SimpleStringProperty("Ongoing");
            }
        });
        table.getColumns().addAll(vehicleCol, typeCol, dateCol, daysCol, costCol, statusCol);
        table.setItems(controller.getMyBookings(customerName));   
        // Refresh button
        Button refreshBtn = new Button("Refresh History");
        refreshBtn.setOnAction(e -> {
            table.setItems(controller.getMyBookings(customerName));
            table.refresh();
        });  
        HBox controls = new HBox(10);
        controls.getChildren().addAll(refreshBtn);     
        // Statistics
        Label statsLabel = new Label();
        updateStatsLabel(statsLabel, customerName);     
        content.getChildren().addAll(title, controls, table, statsLabel);
        return content;
    }  
    private void updateStatsLabel(Label label, String customerName) {
        int totalBookings = controller.getMyBookingsCount(customerName);
        double totalSpent = controller.getMyTotalSpent(customerName);     
        label.setText(String.format("Booking Statistics:\nTotal Bookings: %d\nTotal Spent: $%.2f", 
                                   totalBookings, totalSpent));
        label.setStyle("-fx-font-weight: bold; -fx-padding: 10px; -fx-background-color: #f0f0f0;");
    }
} 