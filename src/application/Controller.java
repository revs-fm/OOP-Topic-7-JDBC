package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Controller {

    // FXML Injections

    @FXML private TextField          txtName;
    @FXML private TextField          txtCourse;
    @FXML private ChoiceBox<YearLevel> cbYear;

    @FXML private TableView<Student>            table;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String>  colName;
    @FXML private TableColumn<Student, String>  colCourse;
    @FXML private TableColumn<Student, String>  colYear;

    // State

    private Connection conn;
    private int selectedId = -1;

    // Initialization

    @FXML
    public void initialize() {
        conn = DBConnection.connect();

        // Populate year-level dropdown
        cbYear.getItems().setAll(YearLevel.values());

        // Bind table columns to model properties
        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colCourse.setCellValueFactory(data -> data.getValue().courseProperty());
        colYear.setCellValueFactory(data -> data.getValue().yearLevelProperty());

        // Row-click listener: populate form from selected row
        table.setOnMouseClicked(event -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            selectedId = selected.getId();
            txtName.setText(selected.getName());
            txtCourse.setText(selected.getCourse());

            // Convert stored string back to the matching enum value
            String stored = selected.getYearLevel();
            YearLevel matched = null;
            for (YearLevel yl : YearLevel.values()) {
                if (yl.toString().equals(stored)) {
                    matched = yl;
                    break;
                }
            }
            cbYear.setValue(matched);
        });

        loadData();
    }

    // CRUD Operations

    @FXML
    public void addStudent() {
        if (!validateInputs()) return;

        String sql = "INSERT INTO students (name, course, year_level) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtCourse.getText().trim());
            ps.setString(3, cbYear.getValue().toString());
            ps.executeUpdate();
            loadData();
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Database Error", "Failed to add student: " + e.getMessage());
        }
    }

    @FXML
    public void updateStudent() {
        if (selectedId == -1) {
            showWarning("No Selection", "Please select a student from the table before updating.");
            return;
        }
        if (!validateInputs()) return;

        String sql = "UPDATE students SET name = ?, course = ?, year_level = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtName.getText().trim());
            ps.setString(2, txtCourse.getText().trim());
            ps.setString(3, cbYear.getValue().toString());
            ps.setInt(4, selectedId);
            ps.executeUpdate();
            loadData();
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Database Error", "Failed to update student: " + e.getMessage());
        }
    }

    @FXML
    public void deleteStudent() {
        if (selectedId == -1) {
            showWarning("No Selection", "Please select a student from the table before deleting.");
            return;
        }

        String sql = "DELETE FROM students WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            loadData();
            clearFields();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Database Error", "Failed to delete student: " + e.getMessage());
        }
    }

    @FXML
    public void clearFields() {
        txtName.clear();
        txtCourse.clear();
        cbYear.setValue(null);
        table.getSelectionModel().clearSelection();
        selectedId = -1;
    }

    // Data Loading

    private void loadData() {
        ObservableList<Student> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM students ORDER BY id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year_level")
                ));
            }
            table.setItems(list);
        } catch (Exception e) {
            e.printStackTrace();
            showError("Database Error", "Failed to load data: " + e.getMessage());
        }
    }

    // Validation

    private boolean validateInputs() {
        if (txtName.getText().trim().isEmpty()) {
            showWarning("Validation Error", "Name cannot be empty.");
            return false;
        }
        if (txtCourse.getText().trim().isEmpty()) {
            showWarning("Validation Error", "Course cannot be empty.");
            return false;
        }
        if (cbYear.getValue() == null) {
            showWarning("Validation Error", "Please select a year level.");
            return false;
        }
        return true;
    }

    // Alert Helpers

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
