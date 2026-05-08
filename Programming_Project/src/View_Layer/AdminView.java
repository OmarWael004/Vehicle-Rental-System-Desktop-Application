package View_Layer;
import Controller_Layer.AdminController;
import Model_Layer.Booking;
import Model_Layer.Car;
import Model_Layer.MotorBike;
import Model_Layer.Payment;
import Model_Layer.Van;
import Model_Layer.Vehicle;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
public class AdminView {
    private Stage stage;  // The main window
    private AdminController controller;  
    public AdminView(Stage stage) {
        this.stage = stage;
        this.controller = new AdminController();  // Create the helper
    }
    public Parent getView() {
        BorderPane root = new BorderPane();      
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);  // Can't close tabs
        // Four main sections for the admin
        Tab fleetTab = new Tab("Fleet Management", createFleetContent());      // Manage vehicles
        Tab bookingTab = new Tab("All Bookings", createBookingContent());      // See all rentals
        Tab financeTab = new Tab("Financials", createFinanceContent());        // See payments
        Tab statsTab = new Tab("Dashboard", createStatsContent());            // See statistics
        tabPane.getTabs().addAll(statsTab, fleetTab, bookingTab, financeTab);     
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #343a40;");  // Dark gray background
        Button logout = new Button("Logout");
        logout.setOnAction(e -> {
            LoginView login = new LoginView(stage);
            stage.setScene(new Scene(login.getView(), 400, 500));
        });
        topBar.getChildren().add(logout);
        root.setTop(topBar);
        root.setCenter(tabPane);  
        return root;
    }
    // ===========================================
    // TAB 1: fleet management (Manage vehicles)
    // ===========================================
    private VBox createFleetContent() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));       
        // Nested tabs inside the Fleet tab
        TabPane vehicleTypeTabs = new TabPane();     
        // Four sub-tabs for different vehicle types
        Tab carsTab = new Tab("Cars", createVehicleTypeContent("car"));
        Tab vansTab = new Tab("Vans", createVehicleTypeContent("van"));
        Tab bikesTab = new Tab("Bikes", createVehicleTypeContent("bike"));
        Tab addVehicleTab = new Tab("Add Vehicle", createAddVehicleContent());  // Add new vehicles    
        vehicleTypeTabs.getTabs().addAll(carsTab, vansTab, bikesTab, addVehicleTab);      
        layout.getChildren().addAll(new Label("Manage Vehicle Fleet"), vehicleTypeTabs);
        return layout;
    }  
    // Creates a table showing vehicles of a specific type (cars, vans, or bikes)
    private VBox createVehicleTypeContent(String type) {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));     
        // The main table showing vehicles
        TableView<Vehicle> table = new TableView<>();
        // Column 1: Vehicle ID
        TableColumn<Vehicle, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));     
        // Column 2: Brand 
        TableColumn<Vehicle, String> brandCol = new TableColumn<>("Brand");
        brandCol.setCellValueFactory(new PropertyValueFactory<>("brand"));      
        // Column 3: Model 
        TableColumn<Vehicle, String> modelCol = new TableColumn<>("Model");
        modelCol.setCellValueFactory(new PropertyValueFactory<>("model"));       
        // Column 4: Price per day
        TableColumn<Vehicle, Double> priceCol = new TableColumn<>("Price/Day");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));        
        // Column 5: Vehicle details 
        TableColumn<Vehicle, String> detailsCol = new TableColumn<>("Details");
        detailsCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().toString()));      
       // Column 6: Available or Rented
        TableColumn<Vehicle, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> 
            new SimpleStringProperty(cell.getValue().isAvailable() ? "Available" : "Rented")
        );
        table.getColumns().addAll(idCol, brandCol, modelCol, priceCol, detailsCol, statusCol);       
        // Load the right data based on which tab we are in
        switch (type.toLowerCase()) {
            case "car":
                table.setItems(controller.getCars());  // Show only cars
                break;
            case "van":
                table.setItems(controller.getVans());  // Show only vans
                break;
            case "bike":
                table.setItems(controller.getBikes()); // Show only bikes
                break;
        }     
        // Controls below the table (update, remove, refresh)
        HBox controls = new HBox(10);
        TextField tfPrice = new TextField();
        tfPrice.setPromptText("New Price");
        TextField tfParam1 = new TextField();
        tfParam1.setPromptText("Update param 1");  // Different for each vehicle type
        TextField tfParam2 = new TextField();
        tfParam2.setPromptText("Update param 2");  // Only for bikes      
        // Button to update selected vehicle
        Button btnUpdate = new Button("Update Selected");
        btnUpdate.setOnAction(e -> {
            Vehicle selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) { 
                //==================================================
                // First exception handing ( Try and Catch Block ) 
                //==================================================
                try {
                    double newPrice = Double.parseDouble(tfPrice.getText());                 
                    // Different update logic for each vehicle type
                    if (type.equals("car")) {
                        controller.updateVehicle(selected.getVehicleId(), newPrice, tfParam1.getText());
                    } else if (type.equals("van")) {
                        controller.updateVehicle(selected.getVehicleId(), newPrice, tfParam1.getText());
                    } else if (type.equals("bike")) {
                        controller.updateVehicle(selected.getVehicleId(), newPrice, 
                                               tfParam1.getText(), tfParam2.getText());
                    } else {
                        controller.updateVehicle(selected.getVehicleId(), newPrice);
                    }               
                    table.refresh();  // Update the display (refreshing)
                    tfPrice.clear();
                    tfParam1.clear();
                    tfParam2.clear();
                } catch (NumberFormatException ex) {
                    showAlert("Error", "Please enter valid price!");
                }
            }
        });
        
        // Button to remove selected vehicle
        Button btnRemove = new Button("Remove Selected");
        btnRemove.setOnAction(e -> {
            Vehicle selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (controller.removeVehicle(selected.getVehicleId())) {
                    table.setItems(getUpdatedList(type));  // Refresh the table
                }
            }
        });      
        // Button to refresh the table
        Button btnRefresh = new Button("Refresh");
        btnRefresh.setOnAction(e -> table.setItems(getUpdatedList(type)));       
        controls.getChildren().addAll(tfPrice, tfParam1, tfParam2, btnUpdate, btnRemove, btnRefresh);
        layout.getChildren().addAll(table, controls);     
        return layout;
    }   
    // Helper to get fresh data for a specific vehicle type
    private javafx.collections.ObservableList<Vehicle> getUpdatedList(String type) {
        switch (type.toLowerCase()) {
            case "car": return controller.getCars();
            case "van": return controller.getVans();
            case "bike": return controller.getBikes();
            default: return controller.getVehicleList();
        }
    }   
    // ===========================================
    // To add new vehicle form 
    // ===========================================
    private VBox createAddVehicleContent() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));     
        //  Choose vehicle type
        Label typeLabel = new Label("Select Vehicle Type:");
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Car", "Van", "MotorBike");
        typeCombo.setValue("Car");  // Default to Car     
        //  Fill in common details 
        VBox commonFields = new VBox(5);
        TextField tfBrand = new TextField();
        tfBrand.setPromptText("Brand");
        TextField tfModel = new TextField();
        tfModel.setPromptText("Model");
        TextField tfId = new TextField();
        tfId.setPromptText("Vehicle ID");
        TextField tfPrice = new TextField();
        tfPrice.setPromptText("Price per day");
        TextField tfSeats = new TextField();
        tfSeats.setPromptText("Number of seats");
        TextField tfEngine = new TextField();
        tfEngine.setPromptText("Engine capacity (cc)");       
        commonFields.getChildren().addAll(
            new Label("Common Details:"),
            tfBrand, tfModel, tfId, tfPrice, tfSeats, tfEngine
        );      
        //  Type-specific field based on each vehicle
        VBox specificFields = new VBox(5);
        TextField tfCategory = new TextField();
        tfCategory.setPromptText("Category (SUV/Sedan/etc)");
        specificFields.getChildren().addAll(
            new Label("Car Specific:"),
            tfCategory
        );       
        //  When user changes vehicle type show different fields
        typeCombo.setOnAction(e -> {
            specificFields.getChildren().clear();  
            String selectedType = typeCombo.getValue();            
            if (selectedType.equals("Car")) {
                TextField categoryField = new TextField();
                categoryField.setPromptText("Category (SUV/Sedan/etc)");
                specificFields.getChildren().addAll(
                    new Label("Car Specific:"),
                    categoryField
                );
            } else if (selectedType.equals("Van")) {
                TextField loadField = new TextField();
                loadField.setPromptText("Load Capacity (kg)");
                specificFields.getChildren().addAll(
                    new Label("Van Specific:"),
                    loadField
                );
            } else if (selectedType.equals("MotorBike")) {
                TextField bikeTypeField = new TextField();
                bikeTypeField.setPromptText("Bike Type (Sport/Cruiser/etc)");
                CheckBox helmetCheck = new CheckBox("Includes Helmet");
                specificFields.getChildren().addAll(
                    new Label("MotorBike Specific:"),
                    bikeTypeField,
                    helmetCheck
                );
            }
        });       
        Button btnAdd = new Button("Add Vehicle");
        btnAdd.setStyle("-fx-background-color: #28a745; -fx-text-fill: white;");  // Green button
        btnAdd.setOnAction(e -> {    
                //==================================================
                // First exception handing ( Try and Catch Block ) 
                //==================================================     
            try {
                String type = typeCombo.getValue();
                String brand = tfBrand.getText();
                String model = tfModel.getText();
                String id = tfId.getText();
                double price = Double.parseDouble(tfPrice.getText());
                int seats = Integer.parseInt(tfSeats.getText());
                int engine = Integer.parseInt(tfEngine.getText());           
                // Create different vehicle types with their specific details
                if (type.equals("Car")) {
                    String category = ((TextField)specificFields.getChildren().get(1)).getText();
                    controller.addCar(brand, model, id, price, seats, engine, category);
                } else if (type.equals("Van")) {
                    double load = Double.parseDouble(((TextField)specificFields.getChildren().get(1)).getText());
                    controller.addVan(brand, model, id, price, seats, engine, load);
                } else if (type.equals("MotorBike")) {
                    String bikeType = ((TextField)specificFields.getChildren().get(1)).getText();
                    boolean helmet = ((CheckBox)specificFields.getChildren().get(2)).isSelected();
                    controller.addBike(brand, model, id, price, engine, bikeType, helmet);
                }              
                // Clear form after success process
                tfBrand.clear();
                tfModel.clear();
                tfId.clear();
                tfPrice.clear();
                tfSeats.clear();
                tfEngine.clear();               
            } catch (NumberFormatException ex) {
                showAlert("Error", "Please enter valid numeric values!");
            } catch (Exception ex) {
                showAlert("Error", "Please fill all required fields!");
            }
        });      
        layout.getChildren().addAll(
            typeLabel, typeCombo,
            commonFields,
            specificFields,
            btnAdd
        );
        
        return layout;
    }   
    // ===========================================
    // TAB 2: all bookings (See all rentals)
    // ===========================================
    private VBox createBookingContent() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));       
        TableView<Booking> table = new TableView<>();      
        // Column 1: Customer name
        TableColumn<Booking, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));     
        // Column 2: Vehicle details
        TableColumn<Booking, String> vehicleCol = new TableColumn<>("Vehicle");
        vehicleCol.setCellValueFactory(cell -> {
            Booking b = cell.getValue();
            return new SimpleStringProperty(b.getVehicle().getBrand() + " " + 
                                          b.getVehicle().getModel() + " (" + b.getVehicleId() + ")");
        });      
        // Column 3: Vehicle type (Car, Van, or Bike)
        TableColumn<Booking, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell -> {
            Vehicle v = cell.getValue().getVehicle();
            if (v instanceof Car) return new SimpleStringProperty("Car");
            if (v instanceof Van) return new SimpleStringProperty("Van");
            if (v instanceof MotorBike) return new SimpleStringProperty("Bike");
            return new SimpleStringProperty("Unknown");
        });      
        // Column 4: Rental dates
        TableColumn<Booking, String> dateCol = new TableColumn<>("Rental Dates");
        dateCol.setCellValueFactory(cell -> {
            Booking b = cell.getValue();
            return new SimpleStringProperty(b.getStartDate() + " to " + b.getEndDate());
        });     
        // Column 5: Number of days
        TableColumn<Booking, String> durationCol = new TableColumn<>("Days");
        durationCol.setCellValueFactory(cell -> {
            Booking b = cell.getValue();
            return new SimpleStringProperty(String.valueOf(b.getDurationDays()));
        });      
        // Column 6: Total cost 
        TableColumn<Booking, Double> costCol = new TableColumn<>("Total Cost");
        costCol.setCellValueFactory(new PropertyValueFactory<>("totalCost"));
        costCol.setCellFactory(tc -> new TableCell<Booking, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", price));  // Format as $XX.XX
                }
            }
        });
        table.getColumns().addAll(customerCol, vehicleCol, typeCol, dateCol, durationCol, costCol);
        table.setItems(controller.getAllBookings());  // Load all bookings       
        // Refresh button
        Button refreshBtn = new Button("Refresh Bookings");
        refreshBtn.setOnAction(e -> {
            table.setItems(controller.getAllBookings());
            table.refresh();
        });     
        HBox controls = new HBox(10, refreshBtn);
        layout.getChildren().addAll(new Label("All Bookings"), controls, table);
        return layout;
    }
    // ===========================================
    // TAB 3: Financials 
    // ===========================================
    private VBox createFinanceContent() {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        TableView<Payment> table = new TableView<>();       
        TableColumn<Payment, String> idCol = new TableColumn<>("Pay ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("paymentId"));      
        TableColumn<Payment, Double> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(new PropertyValueFactory<>("amount"));        
        TableColumn<Payment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().isPaid() ? "PAID" : "PENDING"));        
        TableColumn<Payment, String> methodCol = new TableColumn<>("Method");
        methodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        table.getColumns().addAll(idCol, amtCol, statusCol, methodCol);
        table.setItems(controller.getAllPayments());  // to load all payments
        layout.getChildren().addAll(new Label("Incoming Payments"), table);
        return layout;
    }  
    // ===========================================
    // TAB 4: Statistics dashboard
    // ===========================================
    private VBox createStatsContent() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(40));
        layout.setStyle("-fx-background-color: #e9ecef;");  // Light gray background      
        Label head = new Label("Admin Dashboard");
        head.setFont(new Font("Arial", 30));        
        // Create card showing statistics
        HBox cards = new HBox(20);       
        VBox card1 = createStatCard("Total Revenue", controller.getTotalRevenue());
        VBox card2 = createStatCard("Total Rentals", String.valueOf(controller.getTotalRentals()));
        VBox card3 = createStatCard("Cars", String.valueOf(controller.getCarCount()));
        VBox card4 = createStatCard("Vans", String.valueOf(controller.getVanCount()));
        VBox card5 = createStatCard("Bikes", String.valueOf(controller.getBikeCount()));       
        cards.getChildren().addAll(card1, card2, card3, card4, card5);
        layout.getChildren().addAll(head, cards);
        return layout;
    }   
    private VBox createStatCard(String title, String value) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");
        card.setPrefWidth(150);
        Label t = new Label(title);
        Label v = new Label(value);
        v.setFont(new Font("Arial", 20));
        v.setStyle("-fx-font-weight: bold; -fx-text-fill: #28a745;");  // Green text
        card.getChildren().addAll(t, v);
        return card;
    }
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}       