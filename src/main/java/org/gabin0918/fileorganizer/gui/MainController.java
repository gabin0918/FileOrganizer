package org.gabin0918.fileorganizer.gui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import org.gabin0918.fileorganizer.core.FileSorter;
import org.gabin0918.fileorganizer.core.FolderWatcher;
import org.gabin0918.fileorganizer.core.RuleRepository;
import org.gabin0918.fileorganizer.model.Rule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class MainController {
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    @FXML private TextField extInput;
    @FXML private TextField folderInput;
    @FXML private ListView<Rule> rulesListView;
    @FXML private TextField directoryPathField;
    @FXML private Button startButton;
    @FXML private Label statusLabel;
    @FXML private CheckBox othersCheckBox;

    private final ObservableList<Rule> rulesList = FXCollections.observableArrayList();
    private final RuleRepository repository = new RuleRepository();
    private final FileSorter fileSorter = new FileSorter();
    private File selectedFolder;

    @FXML
    public void initialize() {
        // Setup the list view to display rules professionally
        rulesListView.setItems(rulesList);
        setupListViewCellFactory();

        // Load existing rules from disk or use defaults
        List<Rule> loadedRules = repository.loadRules();
        if (loadedRules.isEmpty()) {
            addDefaultRules();
        } else {
            rulesList.setAll(loadedRules);
        }
    }

    private void addDefaultRules() {
        addRuleBatch("jpg, jpeg, png, gif", "Images");
        addRuleBatch("mp4, avi, mkv", "Videos");
        addRuleBatch("pdf, docx, txt, doc", "Documents");
        repository.saveRules(rulesList);
    }

    private void addRuleBatch(String extensions, String folder) {
        for (String e : extensions.split(",")) {
            rulesList.add(new Rule(e.trim().toLowerCase(), folder));
        }
    }

    @FXML
    private void handleAddRule() {
        String ext = extInput.getText().trim();
        String folder = folderInput.getText().trim();

        if (!ext.isEmpty() && !folder.isEmpty()) {
            addRuleBatch(ext, folder);
            extInput.clear();
            folderInput.clear();
            repository.saveRules(rulesList);
        }
    }

    @FXML
    private void handleDeleteRule() {
        Rule selected = rulesListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            rulesList.remove(selected);
            repository.saveRules(rulesList);
        }
    }

    @FXML
    private void handleBrowse() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        selectedFolder = directoryChooser.showDialog(directoryPathField.getScene().getWindow());
        if (selectedFolder != null) {
            directoryPathField.setText(selectedFolder.getAbsolutePath());
            statusLabel.setText("Selected: " + selectedFolder.getName());
        }
    }

    @FXML
    private void handleStart() {
        if (selectedFolder == null) {
            showAlert("No folder selected", "Please choose a directory to organize.");
            return;
        }

        Path path = selectedFolder.toPath();
        boolean useOthers = othersCheckBox.isSelected();

        // Perform an initial cleanup of the directory
        try (Stream<Path> stream = Files.list(path)) {
            stream.filter(Files::isRegularFile)
                    .forEach(file -> fileSorter.sortFile(file, rulesList, useOthers));
        } catch (IOException e) {
            logger.error("Initial scan failed: {}", e.getMessage());
        }

        // Start background thread for real-time monitoring
        FolderWatcher watcher = new FolderWatcher(path, rulesList, fileSorter, othersCheckBox);
        Thread monitorThread = new Thread(watcher);
        monitorThread.setDaemon(true);
        monitorThread.start();

        statusLabel.setText("Status: ACTIVE - Watching folder...");
        startButton.setDisable(true);
        othersCheckBox.setDisable(true);
    }

    private void setupListViewCellFactory() {
        rulesListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Rule item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("Extension: .%-5s -> Folder: %s", item.getExtension(), item.getFolderName()));
                }
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}