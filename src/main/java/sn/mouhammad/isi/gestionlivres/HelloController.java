package sn.mouhammad.isi.gestionlivres;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import sn.mouhammad.isi.gestionlivres.entity.Livre;
import sn.mouhammad.isi.gestionlivres.entity.TypeLivre;
import sn.mouhammad.isi.gestionlivres.repository.implement.LivreRepository;
import sn.mouhammad.isi.gestionlivres.repository.implement.TypeLivreRepository;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


public class HelloController {

    private LivreRepository livreRepository;
    private TypeLivreRepository typeLivreRepository;
    private ObservableList<Livre> livreList;
    private Livre selectedLivre;
    private Validator validator;

    @FXML
    private TextField titreField;
    @FXML
    private TextField auteurField;
    @FXML
    private TextField anneeField;
    @FXML
    private TextField prixField;
    @FXML
    private ComboBox<TypeLivre> typeComboBox;
    @FXML
    private TextField searchField;

    @FXML
    private TableView<Livre> livreTable;
    @FXML
    private TableColumn<Livre, Long> idCol;
    @FXML
    private TableColumn<Livre, String> titreCol;
    @FXML
    private TableColumn<Livre, String> auteurCol;
    @FXML
    private TableColumn<Livre, Integer> anneeCol;
    @FXML
    private TableColumn<Livre, Double> prixCol;
    @FXML
    private TableColumn<Livre, String> typeCol;

    public void initialize() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        initialiserRepositories();
        initialiserTypesLivres();
        initialiserTableView();
        chargerLivres();
        configurerSelectionTableView();
        configurerRecherche();
    }

    private void configurerRecherche() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrerLivres(newValue);
        });
    }

    private void filtrerLivres(String keyword) {
        if (keyword != null && !keyword.isEmpty()) {
            List<Livre> results = livreRepository.searchByAll(keyword);
            ObservableList<Livre> observableResults = FXCollections.observableArrayList(results);
            livreTable.setItems(observableResults);
        } else {
            chargerLivres();
        }
    }

    private void configurerSelectionTableView() {
        livreTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        activerModeModification(newValue);
                    }
                }
        );
    }

    private void activerModeModification(Livre livre) {
        selectedLivre = livre;
        titreField.setText(livre.getTitre());
        auteurField.setText(livre.getAuteur());
        anneeField.setText(String.valueOf(livre.getAnnee()));
        prixField.setText(String.valueOf(livre.getPrix()));
        typeComboBox.setValue(livre.getTypeLivre());
    }

    private void chargerLivres() {
        livreList = FXCollections.observableArrayList(livreRepository.findAll());
        livreTable.setItems(livreList);
    }

    private void initialiserTableView() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titreCol.setCellValueFactory(new PropertyValueFactory<>("titre"));
        auteurCol.setCellValueFactory(new PropertyValueFactory<>("auteur"));
        anneeCol.setCellValueFactory(new PropertyValueFactory<>("annee"));
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prix"));
        typeCol.setCellValueFactory(cellData -> {
            if (cellData.getValue().getTypeLivre() != null) {
                return new SimpleStringProperty(cellData.getValue().getTypeLivre().getNom());
            }
            return new SimpleStringProperty("");
        });
    }

    private void initialiserTypesLivres() {
        List<TypeLivre> allTypes = typeLivreRepository.findAll();
        if (allTypes.isEmpty()) {

            try {
                allTypes = typeLivreRepository.findAll();
            } catch (Exception e) {
                System.err.println("Erreur lors de la population initiale des types: " + e.getMessage());
            }
        }
        ObservableList<TypeLivre> typeLivres = FXCollections.observableArrayList(allTypes);
        typeComboBox.setItems(typeLivres);
    }

    private void initialiserRepositories() {
        livreRepository = new LivreRepository();
        typeLivreRepository = new TypeLivreRepository();
        livreList = FXCollections.observableArrayList();
    }

    @FXML
    private void onSave(ActionEvent event) {
        try {
            Livre livreToValidate = (selectedLivre == null) ? new Livre() : selectedLivre;
            fillLivre(livreToValidate);

            Set<ConstraintViolation<Livre>> violations = validator.validate(livreToValidate);
            if (!violations.isEmpty()) {
                String errorMsg = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining("\n"));
                showAlert("Erreur de validation", errorMsg);
                return;
            }

            if (selectedLivre == null) {
                livreRepository.save(livreToValidate);
            } else {
                livreRepository.update(livreToValidate);
            }
            chargerLivres();

            onClear(null);
        } catch (Exception e) {
            showAlert("Erreur", "Erreur lors de l'enregistrement : " + e.getMessage());
        }
    }

    private void fillLivre(Livre livre) {
        livre.setTitre(titreField.getText() == null ? "" : titreField.getText().trim());
        livre.setAuteur(auteurField.getText() == null ? "" : auteurField.getText().trim());
        try {
            if (anneeField.getText() != null && !anneeField.getText().isEmpty()) {
                livre.setAnnee(Integer.parseInt(anneeField.getText()));
            } else {
                livre.setAnnee(0);
            }
            if (prixField.getText() != null && !prixField.getText().isEmpty()) {
                livre.setPrix(Double.parseDouble(prixField.getText()));
            } else {
                livre.setPrix(null); // Provoquera une erreur @NotNull
            }
        } catch (NumberFormatException e) {
            // On peut mettre des valeurs qui échoueront à la validation
            livre.setAnnee(0);
            livre.setPrix(null);
        }
        livre.setTypeLivre(typeComboBox.getValue());
    }

    @FXML
    private void onDelete(ActionEvent event) {
        if (selectedLivre != null) {
            livreRepository.delete(selectedLivre.getId());
            chargerLivres();
            onClear(null);
        } else {
            showAlert("Attention", "Veuillez sélectionner un livre à supprimer");
        }
    }

    @FXML
    private void onClear(ActionEvent event) {
        titreField.clear();
        auteurField.clear();
        anneeField.clear();
        prixField.clear();
        typeComboBox.setValue(null);
        selectedLivre = null;
        livreTable.getSelectionModel().clearSelection();
    }


    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
