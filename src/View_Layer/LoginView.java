/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author hp
 */
package View_Layer;
import Controller_Layer.AdminController;
import Controller_Layer.CustomerController;
import Model_Layer.Admin;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
public class LoginView {
    private Stage stage;
    public LoginView(Stage stage) {
        this.stage = stage;
    }
    public Parent getView() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #f4f4f4;");
        Label titleLbl = new Label("Welcome Back");
        titleLbl.setFont(new Font("Arial", 24));
        titleLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #333;");
        TextField userField = new TextField();
        userField.setPromptText("Username / ID");      
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");
        ToggleGroup group = new ToggleGroup();
        RadioButton rbAdmin = new RadioButton("Admin");    // admin button
        RadioButton rbCust = new RadioButton("Customer");  // customer button
        rbAdmin.setToggleGroup(group);  
        rbCust.setToggleGroup(group);
        rbAdmin.setSelected(true);
        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white; -fx-font-size: 14px; -fx-pref-width: 200px;");      
        loginBtn.setOnAction(e -> {
            if(rbAdmin.isSelected()) { 
                //========================================
                // Admin Login username and password check
                //========================================
                if(userField.getText().equals("Admin") && passField.getText().equals("1234")) {
                    AdminView adminView = new AdminView(stage);
                    stage.setScene(new Scene(adminView.getView(), 900, 600));
                } else {
                    showAlert("Invalid Admin Credentials");
                }
            } else {
                if(!userField.getText().isEmpty()) {
                    CustomerView custView = new CustomerView(stage, userField.getText());
                    stage.setScene(new Scene(custView.getView(), 900, 600));
                } else {
                    showAlert("Enter a name");
                }
            }
        });
        layout.getChildren().addAll(titleLbl, new Separator(), userField, passField, rbAdmin, rbCust, loginBtn);
        return layout;
    }
    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setContentText(msg);
        a.show();
    }
}