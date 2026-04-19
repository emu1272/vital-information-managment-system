
package vital_information_managment_system;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.cell.PropertyValueFactory;


public class Vital_information_managment_system extends Application {
    




    
    // UI Components
    private TextField txtFirst = new TextField();
    private TextField txtLast = new TextField();
    private TextField txtSearch = new TextField();
    private ComboBox<String> cmbGender = new ComboBox<>();
    private TableView<Person> table = new TableView<>();
    private Connection con;
    
    // Dashboard navigation
    private VBox mainContent = new VBox();
    private Button btnDashboard, btnBirth, btnMarriage, btnDivorce, btnDeath, btnPersons;
    
        // Common UI Components
    private TextField txtSearchBirth = new TextField();
    private TextField txtSearchMarriage = new TextField();
    private TextField txtSearchDivorce = new TextField();
    private TextField txtSearchDeath = new TextField();
    
        // Tables
    private TableView<BirthRecord> birthTable = new TableView<>();
    private TableView<MarriageRecord> marriageTable = new TableView<>();
    private TableView<DivorceRecord> divorceTable = new TableView<>();
    private TableView<DeathRecord> deathTable = new TableView<>();
    private TableView<Person> personTable = new TableView<>();
    
     // Data Lists
    private ObservableList<BirthRecord> birthList = FXCollections.observableArrayList();
    private ObservableList<MarriageRecord> marriageList = FXCollections.observableArrayList();
    private ObservableList<DeathRecord> deathList = FXCollections.observableArrayList();
    private ObservableList<DivorceRecord> divorceList = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        connectDB();
        
        // ===== HEADER =====
        Label title = new Label("Vital Information Management System");
        title.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:white;");
        
        HBox header = new HBox(title);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color:#2c3e50;");
        
        // ===== NAVIGATION BAR =====
        btnDashboard =createNavButton("Login page", "#3498db");
        btnDashboard = createNavButton("📊 Home page", "#3498db");
        btnBirth = createNavButton("👶 Birth", "#1abc9c");
        btnMarriage = createNavButton("💍 Marriage", "#9b59b6");
        btnDivorce = createNavButton("💔 Divorce", "#e74c3c");
        btnDeath = createNavButton("⚰️ Death", "#34495e");
        btnPersons = createNavButton("👥 Persons", "#f39c12");
        
        HBox navBar = new HBox(60, btnDashboard, btnBirth, btnMarriage, btnDivorce, btnDeath, btnPersons);
        navBar.setPadding(new Insets(10));
        navBar.setAlignment(Pos.CENTER);
        navBar.setStyle("-fx-background-color:#ecf0f1;");
        
        

        
        // ===== INITIAL CONTENT (DASHBOARD) =====
    
        showDashboard();
        
        // ===== MAIN LAYOUT =====
        
        VBox main = new VBox(20,header, navBar, mainContent);
        main.setStyle("-fx-background-color:#00bfff;");
        
//        main.setVgap(20);
        // ===== EVENT HANDLERS =====
        btnDashboard.setOnAction(e -> showDashboard());
        btnBirth.setOnAction(e -> showBirthScreen());
        btnMarriage.setOnAction(e -> showMarriageScreen());
        btnDivorce.setOnAction(e -> showDivorceScreen());
        btnDeath.setOnAction(e -> showDeathScreen());
        btnPersons.setOnAction(e -> showPersonManagement());
        
        stage.setScene(new Scene(main, 900, 650));
        stage.setTitle("Vital informetion management system");
        stage.show();
    }
    
    //=========log 


    
    // ===== DASHBOARD SCREEN =====
    private void showDashboard() {
        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(20));
        dashboard.setStyle("-fx-background-color:white;-fx-background-radius:10;");
        dashboard.setMaxWidth(1000);
        dashboard.setAlignment(Pos.CENTER);
        
        Label dashTitle = new Label("Home page");
        dashTitle.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:#2c3e50;");
        dashTitle.setAlignment(Pos.CENTER);
        
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(30);
        statsGrid.setVgap(30);
        statsGrid.setPadding(new Insets(60));
        statsGrid.setAlignment(Pos.CENTER);
        
        // Statistics cards
        statsGrid.add(createStatCard("Registered Persons", getPersonCount(), "#3498db"), 0, 0);
        statsGrid.add(createStatCard("Birthrecord Today", getTodayBirths(), "#1abc9c"), 1, 0);
        statsGrid.add(createStatCard("Marriagerecord", getMarriageCount(), "#9b59b6"), 2, 0);
        statsGrid.add(createStatCard("Divorcerecord", getDivorceCount(), "#e74c3c"), 0, 1);
        statsGrid.add(createStatCard("Deathrecord", getDeathCount(), "#34495e"), 1, 1);
        statsGrid.add(createStatCard("Pending", getPendingCount(), "#f39c12"), 2, 1);
        
        dashboard.getChildren().addAll(dashTitle, statsGrid);
        mainContent.getChildren().setAll(dashboard);
        mainContent.setAlignment(Pos.CENTER);
        
    }
        private void clearForm(Control... fields) {
    for (Control field : fields) {
        if (field instanceof TextInputControl) {
            ((TextInputControl) field).clear();
        }
    }
}
    
    // ===== BIRTH SCREEN =====
    private void showBirthScreen() {
        VBox birthForm = new VBox(15);
        birthForm.setPadding(new Insets(20));
        birthForm.setStyle("-fx-background-color:white;-fx-background-radius:10;");
        birthForm.setMaxWidth(1000);
       birthForm.setAlignment(Pos.CENTER);
        
        Label title = new Label("Birth Registration");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:black;");
             
 
        
        TextField txtBabyName = new TextField();
        txtBabyName.setPromptText("Baby's Full Name");
        txtBabyName.setMaxWidth(550);
        
        DatePicker dpBirthDate = new DatePicker();
        dpBirthDate.setPromptText("Birth Date");
        dpBirthDate.setMaxWidth(550);
        dpBirthDate.setValue(LocalDate.now());
        
        ComboBox<String> cmbBirthGender = new ComboBox<>();
        cmbBirthGender.getItems().addAll("Male", "Female","other");
        cmbBirthGender.setPromptText("select Gender");
         cmbBirthGender.setMaxWidth(550);
         
        TextField txtFatherName = new TextField();
        txtFatherName.setPromptText("Father's Name");
        txtFatherName.setMaxWidth(550);
        
        TextField txtMotherName = new TextField();
        txtMotherName.setPromptText("Mother's Name");
        txtMotherName.setMaxWidth(550);
        
        TextArea txtRemarks = new TextArea();
        txtRemarks.setPromptText("Remarks....");
        txtRemarks.setPrefHeight(80);
        txtRemarks.setMaxWidth(550);
        
        Button btnSaveBirth = styledButton("Register Birth", "#1abc9c");
       
        btnSaveBirth.setOnAction(e -> {
            if (validateFields(txtBabyName, txtFatherName, txtMotherName)) {
                registerBirth(txtBabyName.getText(), dpBirthDate.getValue(), 
                             cmbBirthGender.getValue(), txtFatherName.getText(), 
                             txtMotherName.getText(), txtRemarks.getText());
            }
        });
        
 
//
          Button btnClearBirth = styledButton("Clear", "#95a5a6");
        btnClearBirth.setOnAction(e -> {
            clearForm(txtBabyName, txtFatherName, txtMotherName, txtRemarks);
            cmbBirthGender.setValue(null);
            dpBirthDate.setValue(LocalDate.now());
        });
        
        
        
        HBox buttonback = new HBox(20);
        buttonback.setAlignment(Pos.CENTER);       
        Button btnback = styledButton("Back", "gray");
     
      btnback.setOnAction(e -> {
    showDashboard();
}); 
         
         
        buttonback.getChildren().addAll(btnSaveBirth,btnClearBirth,btnback);
        birthForm.getChildren().addAll(title, txtBabyName, dpBirthDate, cmbBirthGender,
                              txtFatherName, txtMotherName, txtRemarks,buttonback);
       
        
        
        
 // Search and Table Section
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(15));
        tableCard.setStyle("-fx-background-color:#f8f9fa;-fx-background-radius:10;");
        tableCard.setMaxWidth(1000);
        tableCard.setAlignment(Pos.CENTER);
        
        HBox searchBox = new HBox(10);
        txtSearchBirth.setPromptText("Search by baby name or parent name...");
        txtSearchBirth.setPrefWidth(300);
        txtSearchBirth.textProperty().addListener((obs, oldV, newV) -> searchBirth(newV));
        
        Button btnDeleteBirth = styledButton("Delete selected", "#e74c3c");
        Button btnRefreshBirth = styledButton("Refresh", "#3498db");
        
        btnDeleteBirth.setOnAction(e -> deleteBirthRecord());
        btnRefreshBirth.setOnAction(e -> loadBirthData());
        
        searchBox.getChildren().addAll( txtSearchBirth, btnDeleteBirth, btnRefreshBirth);

        // Build Birth Table
        buildBirthTable();
        tableCard.getChildren().addAll(searchBox, birthTable);

        // Add all to main screen
        VBox content = new VBox(20,birthForm, tableCard);
        content.setAlignment(Pos.CENTER);
        
        ScrollPane scrollPane = new ScrollPane(content);
        
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background:transparent;-fx-border-color:transparent;");

        mainContent.getChildren().setAll(scrollPane);
        loadBirthData();
    }

    
    // ===== MARRIAGE SCREEN =====
    private void showMarriageScreen() {
        VBox marriageForm = new VBox(10);
        marriageForm.setAlignment(Pos.CENTER);
        marriageForm.setMaxWidth(1000);
        marriageForm.setPadding(new Insets(20));
        marriageForm.setStyle("-fx-background-color:white;-fx-background-radius:10;");
        
        Label title = new Label("Marriage Registration");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:black;");
             
      
        
        TextField txtGroom = new TextField();
        txtGroom.setPromptText("Groom's Name");
        txtGroom.setMaxWidth(550);
        txtGroom.setPadding( new Insets(10));
        
        TextField txtBride = new TextField();
        txtBride.setPromptText("Bride's Name");
        txtBride.setMaxWidth(550);
        txtBride.setPadding( new Insets(10));
        
        DatePicker dpMarriageDate = new DatePicker();
        dpMarriageDate.setPromptText("Marriage Date");
        dpMarriageDate.setValue(LocalDate.now());
        dpMarriageDate.setMaxWidth(550);
        dpMarriageDate.setPadding( new Insets(10));
        
        TextField txtOfficiant = new TextField();
        txtOfficiant.setPromptText("Officiant Name");
        txtOfficiant.setMaxWidth(550);
        txtOfficiant.setPadding( new Insets(10));
        
        TextField txtWitness1 = new TextField();
        txtWitness1.setPromptText("Witness 1");
        txtWitness1.setMaxWidth(550);
        txtWitness1.setPadding( new Insets(10));
        
        TextField txtWitness2 = new TextField();
        txtWitness2.setPromptText("Witness 2");
        txtWitness2.setMaxWidth(550);
        txtWitness2.setPadding( new Insets(10));
       
        
        Button btnSaveMarriage = styledButton("Register Marriage", "#9b59b6");
        btnSaveMarriage.setOnAction(e -> {
            if (validateFields(txtGroom, txtBride)) {
                registerMarriage(txtGroom.getText(), txtBride.getText(),
                               dpMarriageDate.getValue(), txtOfficiant.getText(),
                               txtWitness1.getText(), txtWitness2.getText());
            }
        });
        
          Button btnClearBirth = styledButton("Clear", "#95a5a6");
        btnClearBirth.setOnAction(e -> {
            clearForm(txtGroom, txtBride, txtOfficiant,txtWitness1,txtWitness2);
            dpMarriageDate.setValue(LocalDate.now());
        });
             HBox buttonback = new HBox(20);
        buttonback.setAlignment(Pos.CENTER);
        Button btnback = styledButton("Back", "gray");
     
      btnback.setOnAction(e -> {
    showDashboard();
});

       buttonback.getChildren().addAll(btnSaveMarriage,btnClearBirth,btnback);
        marriageForm.getChildren().addAll(title, txtGroom, txtBride, dpMarriageDate,
                                         txtOfficiant, txtWitness1, txtWitness2,buttonback);
        
        
        
                // Table Section
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(15));
        tableCard.setMaxWidth(1000);
        tableCard.setStyle("-fx-background-color:#f8f9fa;-fx-background-radius:10;");

        HBox searchBox = new HBox(10);
        txtSearchMarriage.setPromptText("Search by groom or bride name...");
        txtSearchMarriage.setPrefWidth(300);
        txtSearchMarriage.textProperty().addListener((obs, oldV, newV) -> searchMarriage(newV));
        
        Button btnDeleteMarriage = styledButton("Delete Selected", "#e74c3c");
        Button btnRefreshMarriage = styledButton("Refresh", "#3498db");
        
        btnDeleteMarriage.setOnAction(e -> deleteMarriageRecord());
        btnRefreshMarriage.setOnAction(e -> loadMarriageData());
        
        searchBox.getChildren().addAll(new Label("Search:"), txtSearchMarriage, btnDeleteMarriage, btnRefreshMarriage);

        buildMarriageTable();
        tableCard.getChildren().addAll(searchBox, marriageTable);

        VBox content = new VBox(20,marriageForm,  tableCard);
        content.setAlignment(Pos.CENTER);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background:transparent;-fx-border-color:transparent;");

        mainContent.getChildren().setAll(scrollPane);
        loadMarriageData();
    
    }
    
    // ===== DIVORCE SCREEN =====
    private void showDivorceScreen() {
        VBox divorceForm = new VBox(10);
        divorceForm.setPadding(new Insets(20));
        divorceForm.setStyle("-fx-background-color:white;-fx-background-radius:10;");
        divorceForm.setMaxWidth(1000);
        divorceForm.setAlignment(Pos.CENTER);
        
        Label title = new Label("Divorce Registration");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:black;");
             
      
        
        TextField txtHusband = new TextField();
        txtHusband.setPromptText("Husband's Name");
        txtHusband.setPadding(new Insets(10));
        txtHusband.setMaxWidth(550);
        
        TextField txtWife = new TextField();
        txtWife.setPromptText("Wife's Name");
        txtWife.setPadding(new Insets(10));
        txtWife.setMaxWidth(550);
        
        DatePicker dpDivorceDate = new DatePicker();
        dpDivorceDate.setPromptText("Divorce Date");
        dpDivorceDate.setValue(LocalDate.now());
        dpDivorceDate.setPadding(new Insets(10));
        dpDivorceDate.setMaxWidth(550);
        
        TextField txtCourt = new TextField();
        txtCourt.setPromptText("Court/Case Number");
        txtCourt.setPadding(new Insets(10));
        txtCourt.setMaxWidth(550);
        
        TextArea txtReason = new TextArea();
        txtReason.setPromptText("Reason for Divorce");
        txtReason.setPrefHeight(80);
        txtReason.setMaxWidth(550);
        
        Button btnSaveDivorce = styledButton("Register Divorce", "#e74c3c");
        btnSaveDivorce.setOnAction(e -> {
            if (validateFields(txtHusband, txtWife, txtCourt)) {
                registerDivorce(txtHusband.getText(), txtWife.getText(),
                              dpDivorceDate.getValue(), txtCourt.getText(),
                              txtReason.getText());
            }
        });
               HBox buttonback = new HBox(20);
        buttonback.setAlignment(Pos.CENTER);
        Button btnback = styledButton("Back", "gray");
     
      btnback.setOnAction(e -> {
    showDashboard();
}); 

             Button btnClearBirth = styledButton("Clear", "#95a5a6");
        btnClearBirth.setOnAction(e -> {
            clearForm(txtHusband, txtWife, txtCourt);
            dpDivorceDate.setValue(LocalDate.now());
        });
        buttonback.getChildren().addAll(btnSaveDivorce,btnClearBirth,btnback);
        divorceForm.getChildren().addAll(title, txtHusband, txtWife, dpDivorceDate,
                                        txtCourt, txtReason,buttonback);
       
        
           // Table Section
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(15));
        tableCard.setStyle("-fx-background-color:#f8f9fa;-fx-background-radius:10;");
        tableCard.setMaxWidth(1000);
        
        HBox searchBox = new HBox(10);
        txtSearchDivorce.setPromptText("Search by husband or wife name...");
        txtSearchDivorce.setPrefWidth(300);
        txtSearchDivorce.textProperty().addListener((obs, oldV, newV) -> searchDivorce(newV));
        
        Button btnDeleteDivorce = styledButton("Delete Selected", "#c0392b");
        Button btnRefreshDivorce = styledButton("Refresh", "#3498db");
        
        btnDeleteDivorce.setOnAction(e -> deleteDivorceRecord());
        btnRefreshDivorce.setOnAction(e -> loadDivorceData());
        
        searchBox.getChildren().addAll(new Label("Search:"), txtSearchDivorce, btnDeleteDivorce, btnRefreshDivorce);

        buildDivorceTable();
        tableCard.getChildren().addAll(searchBox, divorceTable);

        VBox content = new VBox(20, divorceForm,  tableCard);
        content.setAlignment(Pos.CENTER);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background:transparent;-fx-border-color:transparent;");

        mainContent.getChildren().setAll(scrollPane);
        loadDivorceData();
    }
    
    
    // ===== DEATH SCREEN =====
    private void showDeathScreen() {
        VBox deathForm = new VBox(15);
        deathForm.setPadding(new Insets(20));
        deathForm.setStyle("-fx-background-color:white;-fx-background-radius:10;");
        deathForm.setMaxWidth(1000);
        deathForm.setAlignment(Pos.CENTER);
        
        Label title = new Label("Death Registration");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:black;");
             
       
        TextField txtDeceased = new TextField();
        txtDeceased.setPromptText("Deceased Person's Name");
         txtDeceased.setPadding(new Insets(10));
        txtDeceased.setMaxWidth(550);
        
        DatePicker dpDeathDate = new DatePicker();
        dpDeathDate.setPromptText("Date of Death");
        dpDeathDate.setValue(LocalDate.now());
        dpDeathDate.setPadding(new Insets(10));
        dpDeathDate.setMaxWidth(550);
        
        TextField txtCause = new TextField();
        txtCause.setPromptText("Cause of Death");
        txtCause.setPadding(new Insets(10));
        txtCause.setMaxWidth(550);
        
        TextField txtAge = new TextField();
        txtAge.setPromptText("Age at Death");
        txtAge.setPadding(new Insets(10));
        txtAge.setMaxWidth(550);
        
        TextField txtReporter = new TextField();
        txtReporter.setPromptText("Reported By");
        txtReporter.setPadding(new Insets(10));
        txtReporter.setMaxWidth(550);
        
         ComboBox<String> cmbDeathGender = new ComboBox<>();
         cmbDeathGender.getItems().addAll("Male", "Female","other");
         cmbDeathGender.setPromptText("select Gender");
         cmbDeathGender.setPadding(new Insets(10));
         cmbDeathGender.setMaxWidth(550);
        
        Button btnSaveDeath = styledButton("Register Death", "#34495e");
      btnSaveDeath.setOnAction(e -> {
    if (validateFields(txtDeceased, txtCause, txtReporter, txtAge, cmbDeathGender)) {
        registerDeath(
            txtDeceased.getText().trim(),
            dpDeathDate.getValue(),
            txtCause.getText().trim(),
            txtAge.getText().trim(),
            txtReporter.getText().trim(),
            cmbDeathGender.getValue()       
        );
    }
});
        
            Button btnClearBirth = styledButton("Clear", "#95a5a6");
        btnClearBirth.setOnAction(e -> {
            clearForm(txtDeceased, txtCause, txtAge);
            dpDeathDate.setValue(LocalDate.now());
        });
        
        HBox buttonback = new HBox(20);
        buttonback.setAlignment(Pos.CENTER);
        Button btnback = styledButton("Back", "gray");
     
      btnback.setOnAction(e -> {
    showDashboard();
});
           buttonback.getChildren().addAll(btnSaveDeath,btnClearBirth,btnback); 
        deathForm.getChildren().addAll(title, txtDeceased, dpDeathDate, txtCause,
                                        txtAge, txtReporter,cmbDeathGender,buttonback);
    
      
        
        //====Table section
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(15));
        tableCard.setStyle("-fx-background-color:#f8f9fa;-fx-background-radius:10;");
        tableCard.setMaxWidth(1000);
        
        HBox searchBox = new HBox(10);
        txtSearchDeath.setPromptText("Search by deceased name...");
        txtSearchDeath.setPrefWidth(300);
        txtSearchDeath.textProperty().addListener((obs, oldV, newV) -> searchDeath(newV));
        
        Button btnDeleteDeath = styledButton("Delete Selected", "#c0392b");
        Button btnRefreshDeath = styledButton("Refresh", "#3498db");
        
        btnDeleteDeath.setOnAction(e -> deleteDeathRecord());
        btnRefreshDeath.setOnAction(e -> loadDeathData());
        
        searchBox.getChildren().addAll(txtSearchDeath, btnDeleteDeath, btnRefreshDeath);

        buildDeathTable();
        tableCard.getChildren().addAll(searchBox, deathTable);


        VBox content = new VBox(20,deathForm,  tableCard);
        content.setAlignment(Pos.CENTER);
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background:transparent;-fx-border-color:transparent;");

        mainContent.getChildren().setAll(scrollPane);
        loadDeathData();
    }
    
    // ===== PERSON MANAGEMENT (ORIGINAL SCREEN) =====
    private void showPersonManagement() {
        VBox personScreen = new VBox(15);
        personScreen.setAlignment(Pos.CENTER);
        personScreen.setPadding(new Insets(20));
        
        // Form Card
        VBox formCard = new VBox(10);
        formCard.setPadding(new Insets(15));
        formCard.setAlignment(Pos.CENTER);
        formCard.setMaxWidth(1000);       
        formCard.setStyle("-fx-background-color:white;-fx-background-radius:10;-fx-border-color:#dcdcdc;");
        
         Label title = new Label("Person Regestration");
        title.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:black;");
        
      
        txtFirst.setPromptText("First Name");
        txtFirst.setPadding(new Insets(10));
        txtFirst.setMaxWidth(550);
        
        
        txtLast.setPromptText("Last Name");
        txtLast.setPadding(new Insets(10));
        txtLast.setMaxWidth(550);
        
      
        
        ComboBox nationality =new ComboBox();
        nationality.setPromptText("select the country");
        nationality.getItems().setAll("Ethiopia","china","kenya","Egypt");
        nationality.setPadding(new Insets(10));
        nationality.setMaxWidth(550);
        
      
        cmbGender.getItems().setAll("Male", "Female", "Other");
        cmbGender.setPromptText("Select Gender");
        cmbGender.setPadding(new Insets(10));
        cmbGender.setMaxWidth(550); 
        
        Button btnSave = styledButton("Save", "#27ae60");
        Button btnDelete = styledButton("Delete", "#c0392b");
        Button btnUpdate = styledButton("Update", "#f39c12");
        Button btnRefresh = styledButton("Refresh", "#2980b9");
        
        btnSave.setOnAction(e -> insert());
        btnDelete.setOnAction(e -> deleteWithConfirmation());
        btnUpdate.setOnAction(e -> update());
        btnRefresh.setOnAction(e -> loadData());
        
    
        HBox buttonback = new HBox(20);
        buttonback.setAlignment(Pos.CENTER);
        Button btnback = styledButton("Back", "gray");
     
      btnback.setOnAction(e -> {
      showDashboard();
}); 
        buttonback.getChildren().addAll(btnSave,btnUpdate,btnback);
        formCard.getChildren().addAll( title,txtFirst, txtLast,nationality, cmbGender,buttonback );
        
       HBox searchbox = new HBox(30);
       searchbox.getChildren().addAll(txtSearch,btnDelete,btnRefresh);
       
       
        txtSearch.setMaxWidth(600);
        txtSearch.setPromptText("Search by name...");
        txtSearch.setStyle("-fx-font-color:black");
        txtSearch.textProperty().addListener((obs, oldV, newV) -> search(newV));
     
        buildTable();
        
        VBox tableCard = new VBox(10, searchbox, table);       
        tableCard.setMaxWidth(1000);
       
        tableCard.setPadding(new Insets(15));
        tableCard.setStyle("-fx-background-color:white;-fx-background-radius:10;-fx-border-color:#dcdcdc;");
        
        personScreen.getChildren().addAll(formCard, tableCard);
       
        VBox content = new VBox(20,personScreen,  tableCard);
        content.setAlignment(Pos.CENTER);
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background:transparent;-fx-border-color:transparent;");

        mainContent.getChildren().setAll(scrollPane);
        
        loadData();
        
        table.setOnMouseClicked(e -> {
            Person p = table.getSelectionModel().getSelectedItem();
            if (p != null) {
                txtFirst.setText(p.firstProperty().get());
                txtLast.setText(p.lastProperty().get());
                cmbGender.setValue(p.genderProperty().get());
            }
        });
        
    }
    
    // ===== DATABASE OPERATIONS =====
    
    private void connectDB() {
        try {
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/vital_information_management_system",
                "root", ""
            );
            
        }catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
    
  
    // Registration methods
    private void registerBirth(String babyName, LocalDate birthDate, String gender, 
                              String father, String mother, String remarks) {
        try {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO birthrecord(baby_name, birth_date, gender, father_name, mother_name, remarks) VALUES(?,?,?,?,?,?)"
            );
            ps.setString(1, babyName);
            ps.setDate(2, Date.valueOf(birthDate));
            ps.setString(3, gender);
            ps.setString(4, father);
            ps.setString(5, mother);
            ps.setString(6, remarks);
            ps.executeUpdate();
            showAlert("Success", "Birth registered successfully!", Alert.AlertType.INFORMATION);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
   
       private void loadBirthData() {
        birthList.clear();
        try {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM birthrecord ORDER BY birth_date DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                birthList.add(new BirthRecord(
                    rs.getInt("birth_id"),
                    rs.getString("baby_name"),
                    rs.getDate("birth_date").toLocalDate(),
                    rs.getString("gender"),
                    rs.getString("father_name"),
                    rs.getString("mother_name"),
                    rs.getString("remarks"),
                    rs.getDate("registered_date").toLocalDate()
                ));
            }
            birthTable.setItems(birthList);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
       
       
           private void searchBirth(String key) {
        ObservableList<BirthRecord> filteredList = FXCollections.observableArrayList();
        try {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM birthrecord WHERE baby_name LIKE ? OR father_name LIKE ? OR mother_name LIKE ?"
            );
            ps.setString(1, "%" + key + "%");
            ps.setString(2, "%" + key + "%");
            ps.setString(3, "%" + key + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                filteredList.add(new BirthRecord(
                    rs.getInt("birth_id"),
                    rs.getString("baby_name"),
                    rs.getDate("birth_date").toLocalDate(),
                    rs.getString("gender"),
                    rs.getString("father_name"),
                    rs.getString("mother_name"),
                    rs.getString("remarks"),
                    rs.getDate("registered_date").toLocalDate()
                ));
            }
            birthTable.setItems(filteredList);
        } catch (SQLException e) {
            showAlert("Error", "Failed to search birthrecord", Alert.AlertType.ERROR);
        }
    }
           
           private void deleteBirthRecord() {
        BirthRecord selected = birthTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Required", "Please select a birth record to delete", Alert.AlertType.WARNING);
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Birth Record");
        confirm.setContentText("Are you sure you want to delete birth record for " + selected.getBabyName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                PreparedStatement ps = con.prepareStatement("DELETE FROM birthrecord WHERE birth_id=?");
                ps.setInt(1, selected.getBirthId());
                ps.executeUpdate();
                showAlert("Success", "Birth record deleted successfully!", Alert.AlertType.INFORMATION);
                loadBirthData();
            }catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
        }
    }
    private void registerMarriage(String groom, String bride, LocalDate date, 
                                 String officiant, String witness1, String witness2) {
        try {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO marriagerecord(groom_name, bride_name, marriage_date, officiant, witness1, witness2) VALUES(?,?,?,?,?,?)"
            );
            ps.setString(1, groom);
            ps.setString(2, bride);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, officiant);
            ps.setString(5, witness1);
            ps.setString(6, witness2);
            ps.executeUpdate();
            showAlert("Success", "Marriage registered successfully!", Alert.AlertType.INFORMATION);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
    
        private void loadMarriageData() {
        marriageList.clear();
        try {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM marriagerecord ORDER BY marriage_date DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                marriageList.add(new MarriageRecord(
                    rs.getInt("marriage_id"),
                    rs.getString("groom_name"),
                    rs.getString("bride_name"),
                    rs.getDate("marriage_date").toLocalDate(),
                    rs.getString("officiant"),
                    rs.getString("witness1"),
                    rs.getString("witness2"),
                    rs.getDate("registered_date").toLocalDate()
                ));
            }
            marriageTable.setItems(marriageList);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
        
        
    private void searchMarriage(String key) {
        ObservableList<MarriageRecord> filteredList = FXCollections.observableArrayList();
        try {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM marriagerecord WHERE groom_name LIKE ? OR bride_name LIKE ?"
            );
            ps.setString(1, "%" + key + "%");
            ps.setString(2, "%" + key + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                filteredList.add(new MarriageRecord(
                    rs.getInt("marriage_id"),
                    rs.getString("groom_name"),
                    rs.getString("bride_name"),


rs.getDate("marriage_date").toLocalDate(),
                    rs.getString("officiant"),
                    rs.getString("witness1"),
                    rs.getString("witness2"),
                    rs.getDate("registered_date").toLocalDate()
                ));
            }
            marriageTable.setItems(filteredList);
        }catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
    
        private void deleteMarriageRecord() {
        MarriageRecord selected = marriageTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Required", "Please select a marriage record to delete", Alert.AlertType.WARNING);
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Marriage Record");
        confirm.setContentText("Are you sure you want to delete marriage record for " + 
                              selected.getGroomName() + " and " + selected.getBrideName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                PreparedStatement ps = con.prepareStatement("DELETE FROM marriagerecord WHERE marriage_id=?");
                ps.setInt(1, selected.getMarriageId());
                ps.executeUpdate();
                showAlert("Success", "Marriage record deleted successfully!", Alert.AlertType.INFORMATION);
                loadMarriageData();
            } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
        }
    }
    
    private void registerDivorce(String husband, String wife, LocalDate date, 
                                String courtCase, String reason) {
        try {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO divorcerecord (husband_name, wife_name, divorce_date, court_case, reason) VALUES(?,?,?,?,?)"
            );
            ps.setString(1, husband);
            ps.setString(2, wife);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, courtCase);
            ps.setString(5, reason);
            ps.executeUpdate();
            showAlert("Success", "Divorce registered successfully!", Alert.AlertType.INFORMATION);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
      private void loadDivorceData() {
        divorceList.clear();
        try {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM divorcerecord ORDER BY divorce_date DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                divorceList.add(new DivorceRecord(
                    rs.getInt("divorce_id"),
                    rs.getString("husband_name"),
                    rs.getString("wife_name"),
                    rs.getDate("divorce_date").toLocalDate(),
                    rs.getString("court_case"),
                    rs.getString("reason"),
                    rs.getDate("registered_date").toLocalDate()
                ));
            }
            divorceTable.setItems(divorceList);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }

    private void searchDivorce(String key) {
        ObservableList<DivorceRecord> filteredList = FXCollections.observableArrayList();
        try {
            PreparedStatement ps = con.prepareStatement(


"SELECT * FROM divorcerecord WHERE husband_name LIKE ? OR wife_name LIKE ?"
            );
            ps.setString(1, "%" + key + "%");
            ps.setString(2, "%" + key + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                filteredList.add(new DivorceRecord(
                    rs.getInt("divorce_id"),
                    rs.getString("husband_name"),
                    rs.getString("wife_name"),
                    rs.getDate("divorce_date").toLocalDate(),
                    rs.getString("court_case"),
                    rs.getString("reason"),
                    rs.getDate("registered_date").toLocalDate()
                ));
            }
            divorceTable.setItems(filteredList);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }

    private void deleteDivorceRecord() {
        DivorceRecord selected = divorceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Required", "Please select a divorce record to delete", Alert.AlertType.WARNING);
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Divorce Record");
        confirm.setContentText("Are you sure you want to delete divorce record for " + 
                              selected.getHusbandName() + " and " + selected.getWifeName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                PreparedStatement ps = con.prepareStatement("DELETE FROM divorcerecord WHERE divorce_id=?");
                ps.setInt(1, selected.getDivorceId());
                ps.executeUpdate();
                showAlert("Success", "Divorce record deleted successfully!", Alert.AlertType.INFORMATION);
                loadDivorceData();
            } catch (SQLException e) {
                showAlert("Error", "Failed to delete divorce record", Alert.AlertType.ERROR);
            }
        }
    }
    
 private void registerDeath(String deceased, LocalDate date, String cause,
                          String age, String reporter, String gender) {
    try {
        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO deathrecord (deceased_name, death_date, cause, age, reported_by, gender, registered_date) " +
            "VALUES (?, ?, ?, ?, ?, ?, CURDATE())"
        );
        ps.setString(1, deceased);
        ps.setDate(2, Date.valueOf(date));
        ps.setString(3, cause);
        ps.setString(4, age);
        ps.setString(5, reporter);
        ps.setString(6, gender);
        // registered_date is set to CURDATE() automatically - no need for 7th parameter
        
        ps.executeUpdate();
        showAlert("Success", "Death registered successfully!", Alert.AlertType.INFORMATION);
    } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
}
    
        private void loadDeathData() {
        deathList.clear();
        try {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM deathrecord ORDER BY death_date DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                deathList.add(new DeathRecord(
                    rs.getInt("death_id"),
                    rs.getString("deceased_name"),
                    rs.getDate("death_date").toLocalDate(),
                    rs.getString("cause"),
                    rs.getString("age"),
                    rs.getString("reported_by"),
                    rs.getString("gender"),
                    rs.getDate("registered_date").toLocalDate()
                ));
            }
            deathTable.setItems(deathList);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }


private void searchDeath(String key) {
        ObservableList<DeathRecord> filteredList = FXCollections.observableArrayList();
        try {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM deathrecord WHERE deceased_name LIKE ? OR reported_by LIKE ?"
            );
            ps.setString(1, "%" + key + "%");
            ps.setString(2, "%" + key + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                filteredList.add(new DeathRecord(
                    rs.getInt("death_id"),
                    rs.getString("deceased_name"),
                    rs.getDate("death_date").toLocalDate(),
                    rs.getString("cause"),
                    rs.getString("age"),
                    rs.getString("reported_by"),
                    rs.getString("gender"),
                    rs.getDate("registered_date").toLocalDate()
                ));
            }
            deathTable.setItems(filteredList);
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }

    private void deleteDeathRecord() {
        DeathRecord selected = deathTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Required", "Please select a death record to delete", Alert.AlertType.WARNING);
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Death Record");
        confirm.setContentText("Are you sure you want to delete death record for " + selected.getDeceasedName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                PreparedStatement ps = con.prepareStatement("DELETE FROM deathrecord WHERE death_id=?");
                ps.setInt(1, selected.getDeathId());
                ps.executeUpdate();
                showAlert("Success", "Death record deleted successfully!", Alert.AlertType.INFORMATION);
                loadDeathData();
            } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
        }
    }
        // ===== TABLE BUILDERS =====
    private void buildBirthTable() {
        birthTable.getColumns().clear();
        
        TableColumn<BirthRecord, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("birthId"));
        colId.setPrefWidth(50);
        
        TableColumn<BirthRecord, String> colBaby = new TableColumn<>("Baby Name");
        colBaby.setCellValueFactory(new PropertyValueFactory<>("babyName"));
        colBaby.setPrefWidth(150);
        
        TableColumn<BirthRecord, LocalDate> colDate = new TableColumn<>("Birth Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        colDate.setPrefWidth(100);
        
        TableColumn<BirthRecord, String> colGender = new TableColumn<>("Gender");
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colGender.setPrefWidth(80);
        
        TableColumn<BirthRecord, String> colFather = new TableColumn<>("Father");
        colFather.setCellValueFactory(new PropertyValueFactory<>("fatherName"));
        colFather.setPrefWidth(120);
        
        TableColumn<BirthRecord, String> colMother = new TableColumn<>("Mother");
        colMother.setCellValueFactory(new PropertyValueFactory<>("motherName"));
        colMother.setPrefWidth(120);
        
        TableColumn<BirthRecord, String> colRemarks = new TableColumn<>("Remarks");
        colRemarks.setCellValueFactory(new PropertyValueFactory<>("remarks"));
        colRemarks.setPrefWidth(150);
        
        TableColumn<BirthRecord, LocalDate> colRegDate = new TableColumn<>("Registered");
        colRegDate.setCellValueFactory(new PropertyValueFactory<>("registeredDate"));
        colRegDate.setPrefWidth(100);
        
        birthTable.getColumns().addAll(colId, colBaby, colDate, colGender, colFather, colMother, colRemarks, colRegDate);
        birthTable.setPrefHeight(300);
    }
    
    private void buildMarriageTable() {
        marriageTable.getColumns().clear();
        
        TableColumn<MarriageRecord, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("marriageId"));
        
        TableColumn<MarriageRecord, String> colGroom = new TableColumn<>("Groom");
        colGroom.setCellValueFactory(new PropertyValueFactory<>("groomName"));
        
        TableColumn<MarriageRecord, String> colBride = new TableColumn<>("Bride");
        colBride.setCellValueFactory(new PropertyValueFactory<>("brideName"));
        
        TableColumn<MarriageRecord, LocalDate> colDate = new TableColumn<>("Marriage Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("marriageDate"));
        
        TableColumn<MarriageRecord, String> colOfficiant = new TableColumn<>("Officiant");
        colOfficiant.setCellValueFactory(new PropertyValueFactory<>("officiant"));
        
        TableColumn<MarriageRecord, LocalDate> colRegDate = new TableColumn<>("Registered");
        colRegDate.setCellValueFactory(new PropertyValueFactory<>("registeredDate"));
        
        marriageTable.getColumns().addAll(colId, colGroom, colBride, colDate, colOfficiant, colRegDate);
        marriageTable.setPrefHeight(300);
    }
    
       private void buildDivorceTable() {
        divorceTable.getColumns().clear();
        
        TableColumn<DivorceRecord, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("divorceId"));
        
        TableColumn<DivorceRecord, String> colHusband = new TableColumn<>("Husband");
        colHusband.setCellValueFactory(new PropertyValueFactory<>("husbandName"));
        
        TableColumn<DivorceRecord, String> colWife = new TableColumn<>("Wife");
        colWife.setCellValueFactory(new PropertyValueFactory<>("wifeName"));
        
        TableColumn<DivorceRecord, LocalDate> colDate = new TableColumn<>("Divorce Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("divorceDate"));
        
        TableColumn<DivorceRecord, String> colCourt = new TableColumn<>("Court Case");
        colCourt.setCellValueFactory(new PropertyValueFactory<>("courtCase"));
        
        TableColumn<DivorceRecord, LocalDate> colRegDate = new TableColumn<>("Registered");
        colRegDate.setCellValueFactory(new PropertyValueFactory<>("registeredDate"));
        
        divorceTable.getColumns().addAll(colId, colHusband, colWife, colDate, colCourt, colRegDate);
        divorceTable.setPrefHeight(300);
    }
    
       
    private void buildDeathTable() {
        deathTable.getColumns().clear();
        
        TableColumn<DeathRecord, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("deathId"));
        
        TableColumn<DeathRecord, String> colDeceased = new TableColumn<>("Deceased");
        colDeceased.setCellValueFactory(new PropertyValueFactory<>("deceasedName"));
        
        TableColumn<DeathRecord, LocalDate> colDate = new TableColumn<>("Death Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("deathDate"));
        
        TableColumn<DeathRecord, String> colCause = new TableColumn<>("Cause");
        colCause.setCellValueFactory(new PropertyValueFactory<>("cause"));
        
        TableColumn<DeathRecord, String> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        
        TableColumn<DeathRecord, LocalDate> colRegDate = new TableColumn<>("Registered");
        colRegDate.setCellValueFactory(new PropertyValueFactory<>("registeredDate"));
        
        deathTable.getColumns().addAll(colId, colDeceased, colDate, colCause, colAge, colRegDate);
        deathTable.setPrefHeight(300);
    }
    
       // ===== MODEL CLASSES =====
    public static class BirthRecord {
        private final int birthId;
        private final String babyName;
        private final LocalDate birthDate;
        private final String gender;
        private final String fatherName;
        private final String motherName;
        private final String remarks;
        private final LocalDate registeredDate;
        
        public BirthRecord(int birthId, String babyName, LocalDate birthDate, String gender,
                          String fatherName, String motherName, String remarks, LocalDate registeredDate) {
            this.birthId = birthId;
            this.babyName = babyName;
            this.birthDate = birthDate;
            this.gender = gender;


this.fatherName = fatherName;
            this.motherName = motherName;
            this.remarks = remarks;
            this.registeredDate = registeredDate;
        }
        
        public int getBirthId() { return birthId; }
        public String getBabyName() { return babyName; }
        public LocalDate getBirthDate() { return birthDate; }
        public String getGender() { return gender; }
        public String getFatherName() { return fatherName; }
        public String getMotherName() { return motherName; }
        public String getRemarks() { return remarks; }
        public LocalDate getRegisteredDate() { return registeredDate; }
    }
    
        public static class MarriageRecord {
        private final int marriageId;
        private final String groomName;
        private final String brideName;
        private final LocalDate marriageDate;
        private final String officiant;
        private final String witness1;
        private final String witness2;
        private final LocalDate registeredDate;
        
        public MarriageRecord(int marriageId, String groomName, String brideName, LocalDate marriageDate,
                             String officiant, String witness1, String witness2, LocalDate registeredDate) {
            this.marriageId = marriageId;
            this.groomName = groomName;
            this.brideName = brideName;
            this.marriageDate = marriageDate;
            this.officiant = officiant;
            this.witness1 = witness1;
            this.witness2 = witness2;
            this.registeredDate = registeredDate;
        }  
        public int getMarriageId() { return marriageId; }
        public String getGroomName() { return groomName; }
        public String getBrideName() { return brideName; }
        public LocalDate getMarriageDate() { return marriageDate; }
        public String getOfficiant() { return officiant; }
        public String getWitness1() { return witness1; }
        public String getWitness2() { return witness2; }
        public LocalDate getRegisteredDate() { return registeredDate; }
    }
        
           public static class DivorceRecord {
        private final int divorceId;
        private final String husbandName;
        private final String wifeName;
        private final LocalDate divorceDate;
        private final String courtCase;
        private final String reason;
        private final LocalDate registeredDate;
        
        public DivorceRecord(int divorceId, String husbandName, String wifeName, LocalDate divorceDate,
                            String courtCase, String reason, LocalDate registeredDate) {
            this.divorceId = divorceId;
            this.husbandName = husbandName;
            this.wifeName = wifeName;
            this.divorceDate = divorceDate;
            this.courtCase = courtCase;
            this.reason = reason;
            this.registeredDate = registeredDate;
        }
        
        public int getDivorceId() { return divorceId; }
        public String getHusbandName() { return husbandName; }
        public String getWifeName() { return wifeName; }
        public LocalDate getDivorceDate() { return divorceDate; }
        public String getCourtCase() { return courtCase; }
        public String getReason() { return reason; }
        public LocalDate getRegisteredDate() { return registeredDate; }
    }
              public static class DeathRecord {
        private final int deathId;
        private final String deceasedName;
        private final LocalDate deathDate;
        private final String cause;
        private final String age;
        private final String reportedBy;
        private final String gender;
        private final LocalDate registeredDate;
        
        public DeathRecord(int deathId, String deceasedName, LocalDate deathDate, String cause,


String age, String reportedBy, String gender, LocalDate registeredDate) {
            this.deathId = deathId;
            this.deceasedName = deceasedName;
            this.deathDate = deathDate;
            this.cause = cause;
            this.age = age;
            this.reportedBy = reportedBy;
            this.gender = gender;
            this.registeredDate = registeredDate;
        }
        
        public int getDeathId() { return deathId; }
        public String getDeceasedName() { return deceasedName; }
        public LocalDate getDeathDate() { return deathDate; }
        public String getCause() { return cause; }
        public String getAge() { return age; }
        public String getReportedBy() { return reportedBy; }
        public String getGender() { return gender; }
        public LocalDate getRegisteredDate() { return registeredDate; }
    }
              
    // ===== HELPER METHODS =====
    
    private Button createNavButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(String.format(
            "-fx-background-color:%s;-fx-text-fill:white;-fx-font-weight:bold;" +
            "-fx-background-radius:5;-fx-padding:10 20;-fx-cursor:hand;",
            color
        ));
        return btn;
    }
    
    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15));
        card.setStyle(String.format(
            "-fx-background-color:%s;-fx-background-radius:10;-fx-border-radius:10;",
            color
        ));
        card.setPrefSize(200, 100);
        
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-text-fill:white;-fx-font-size:14px;");
        
        Label lblValue = new Label(value);
        lblValue.setStyle("-fx-text-fill:white;-fx-font-size:24px;-fx-font-weight:bold;");
        
        card.getChildren().addAll(lblTitle, lblValue);
        return card;
    }
    
   private boolean validateFields(Control... fields) {
    for (Control field : fields) {
        if (field instanceof TextField tf) {
            if (tf.getText() == null || tf.getText().trim().isEmpty()) {
                showAlert("Validation Error", "Please fill all required fields", Alert.AlertType.WARNING);
                tf.requestFocus();
                return false;
            }
        }
        else if (field instanceof ComboBox<?> cb) {
            if (cb.getValue() == null) {
                showAlert("Validation Error", "Please select gender", Alert.AlertType.WARNING);
                cb.requestFocus();
                return false;
            }
        }
    }
    return true;
}
    
    private void deleteWithConfirmation() {
        Person p = table.getSelectionModel().getSelectedItem();
        if (p == null) {
            showAlert("Selection Required", "Please select a person to delete", Alert.AlertType.WARNING);
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Person");
        confirm.setContentText("Are you sure you want to delete " + p.firstProperty().get() + " " + p.lastProperty().get() + "?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            delete();
        }
    }
    
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Statistics methods
    private String getPersonCount() {
        try {
            ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*) FROM person");
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String getTodayBirths() {
        try {
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT COUNT(*) FROM birthrecord WHERE registered_date = CURDATE()"
            );
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String getMarriageCount() {
        try {
            ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*) FROM marriages");
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String getDivorceCount() {
        try {
            ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*) FROM divorcerecord");
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String getDeathCount() {
        try {
            ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*) FROM deathrecord");
            return rs.next() ? rs.getString(1) : "0";
        } catch (Exception e) {
            return "0";
        }
    }
    
    private String getPendingCount() {
        return "0";
    }
    
    // Rest of your existing methods (insert, delete, update, search, loadData, etc.)
    // ... [Your existing Person management methods go here unchanged]
    
    private void insert() {
        if (txtFirst.getText().trim().isEmpty() || txtLast.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Please enter first and last name", Alert.AlertType.WARNING);
            return;
        }
        try {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO person(first_name,last_name,gender,registered_date) VALUES(?,?,?,CURDATE())"
            );
            ps.setString(1, txtFirst.getText());
            ps.setString(2, txtLast.getText());
            ps.setString(3, cmbGender.getValue());
            ps.executeUpdate();
            clear();
            loadData();
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
    
    private void delete() {
        Person p = table.getSelectionModel().getSelectedItem();
        if (p == null) return;
        try {
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM person WHERE person_id=?"
            );
            ps.setInt(1, p.getId());
            ps.executeUpdate();
            loadData();
            clear();
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
    
    private void update() {


Person p = table.getSelectionModel().getSelectedItem();
        if (p == null) return;
        try {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE person SET first_name=?, last_name=?, gender=? WHERE person_id=?"
            );
            ps.setString(1, txtFirst.getText());
            ps.setString(2, txtLast.getText());
            ps.setString(3, cmbGender.getValue());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
            loadData();
            clear();
        }catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
    
    private void search(String key) {
        table.getItems().clear();
        try {
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM person WHERE first_name LIKE ? OR last_name LIKE ?"
            );
            ps.setString(1, "%" + key + "%");
            ps.setString(2, "%" + key + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                table.getItems().add(new Person(
                    rs.getInt("person_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("gender")
                ));
            }
        } catch (SQLException e) {
        e.printStackTrace();  // ← very important! Look at console for real error
        showAlert("Error", "Failed to register death\n\n" + e.getMessage(), Alert.AlertType.ERROR);
    }
    }
    
    private void loadData() {
        table.getItems().clear();
        try {
            ResultSet rs = con.createStatement().executeQuery("SELECT * FROM person");
            while (rs.next()) {
                table.getItems().add(new Person(
                    rs.getInt("person_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("gender")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void clear() {
        txtFirst.clear();
        txtLast.clear();
        cmbGender.setValue(null);
    }
    
    private Button styledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(String.format(
            "-fx-background-color:%s;-fx-text-fill:white;-fx-font-weight:bold;" +
            "-fx-background-radius:6;-fx-padding:8 15;",
            color
        ));
        return btn;
    }
    
    private void buildTable() {
        table.getColumns().clear();
        
        TableColumn<Person, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> d.getValue().idProperty().asObject());
        
        TableColumn<Person, String> colF = new TableColumn<>("First Name");
        colF.setCellValueFactory(d -> d.getValue().firstProperty());
        
        TableColumn<Person, String> colL = new TableColumn<>("Last Name");
        colL.setCellValueFactory(d -> d.getValue().lastProperty());
        
        TableColumn<Person, String> colG = new TableColumn<>("Gender");
        colG.setCellValueFactory(d -> d.getValue().genderProperty());
        
        table.getColumns().addAll(colId, colF, colL, colG);
        table.setPrefHeight(250);
    }
    
    // Person class (same as before)
    public static class Person {
        private final javafx.beans.property.IntegerProperty id;
        private final javafx.beans.property.StringProperty first;
        private final javafx.beans.property.StringProperty last;
        private final javafx.beans.property.StringProperty gender;
        
        public Person(int id, String f, String l, String g) {
            this.id = new javafx.beans.property.SimpleIntegerProperty(id);
            this.first = new javafx.beans.property.SimpleStringProperty(f);
            this.last = new javafx.beans.property.SimpleStringProperty(l);
            this.gender = new javafx.beans.property.SimpleStringProperty(g);
        }
        
        public int getId() { return id.get(); }
        public javafx.beans.property.IntegerProperty idProperty() { return id; }


public javafx.beans.property.StringProperty firstProperty() { return first; }
        public javafx.beans.property.StringProperty lastProperty() { return last; }
        public javafx.beans.property.StringProperty genderProperty() { return gender; }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}


    


    

