package org.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorsManager extends Application {

    private TableView<Author> table = new TableView<>();
    private TextField firstField = new TextField();
    private TextField lastField = new TextField();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        TableColumn<Author, Integer> idCol = new TableColumn<>("AuthorID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("authorID"));

        TableColumn<Author, String> firstCol = new TableColumn<>("FirstName");
        firstCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<Author, String> lastCol = new TableColumn<>("LastName");
        lastCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        table.getColumns().addAll(idCol, firstCol, lastCol);

        firstField.setPromptText("First name");
        lastField.setPromptText("Last name");

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");

        addBtn.setOnAction(e -> addAuthor());
        updateBtn.setOnAction(e -> updateAuthor());
        deleteBtn.setOnAction(e -> deleteAuthor());

        HBox controls = new HBox(10, firstField, lastField, addBtn, updateBtn, deleteBtn);
        VBox root = new VBox(10, table, controls);
        root.setPadding(new Insets(15));

        loadAuthors();

        stage.setTitle("Authors Manager");
        stage.setScene(new Scene(root, 550, 400));
        stage.show();
    }

    private void loadAuthors() {
        List<Author> list = new ArrayList<>();
        try (Connection con = DatabaseUtil.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Authors")) {

            while (rs.next()) {
                list.add(new Author(
                        rs.getInt("AuthorID"),
                        rs.getString("FirstName"),
                        rs.getString("LastName")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        table.getItems().setAll(list);
    }

    private void addAuthor() {
        String sql = "INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)";
        try (Connection con = DatabaseUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, firstField.getText());
            ps.setString(2, lastField.getText());
            ps.executeUpdate();
            firstField.clear();
            lastField.clear();
            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void updateAuthor() {
        Author selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String sql = "UPDATE Authors SET FirstName=?, LastName=? WHERE AuthorID=?";
        try (Connection con = DatabaseUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, firstField.getText());
            ps.setString(2, lastField.getText());
            ps.setInt(3, selected.getAuthorID());
            ps.executeUpdate();
            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void deleteAuthor() {
        Author selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String sql = "DELETE FROM Authors WHERE AuthorID=?";
        try (Connection con = DatabaseUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, selected.getAuthorID());
            ps.executeUpdate();
            loadAuthors();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}