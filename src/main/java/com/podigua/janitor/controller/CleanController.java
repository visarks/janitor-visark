package com.podigua.janitor.controller;

import atlantafx.base.theme.Styles;
import com.podigua.janitor.control.CleanPropertyCellFactory;
import com.podigua.janitor.lang.FileItem;
import com.podigua.janitor.lang.Resources;
import com.podigua.janitor.lang.StringUtils;
import com.podigua.janitor.property.CleanProperty;
import com.podigua.janitor.store.StoreFactory;
import com.podigua.janitor.task.CleanTask;
import com.podigua.janitor.task.DeleteFileTask;
import com.podigua.janitor.utils.Loaders;
import com.podigua.janitor.utils.Windows;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.kordamp.ikonli.fluentui.FluentUiFilledAL;
import org.kordamp.ikonli.javafx.FontIcon;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CleanController implements Initializable {
    private static final Logger logger = LoggerFactory.getLogger(CleanController.class);
    private static final int INIT = 0;
    private static final int SCANNING = 1;
    private static final int SCAN_COMPLETED = 2;
    private static final int DELETING = 3;

    public ListView<CleanProperty> properties;
    @FXML
    public ProgressBar progressBar;
    @FXML
    private Button scanButton;
    @FXML
    private Label log;
    @FXML
    private Button stopButton;
    @FXML
    private TableView<FileItem> tableView;
    @FXML
    private Button deleteButton;
    private Resources<CleanFormController, Parent> formResource;
    private Stage formStage;
    /**
     * 0 初始
     * 1 扫描中
     * 2 扫描完成
     * 4 删除中
     */
    private SimpleIntegerProperty running = new SimpleIntegerProperty(0);
    private CleanTask task;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        progressBar.setMaxWidth(Double.MAX_VALUE);
        properties.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                scanButton.setDisable(false);
                stopButton.setDisable(false);
            } else {
                scanButton.setDisable(true);
                stopButton.setDisable(true);
            }
        });
        running.addListener((observable, oldValue, newValue) -> {
            updateButtonState();
        });
        List<CleanProperty> items = StoreFactory.clean().getAll();
        this.properties.getItems().addAll(items);
        ContextMenu menu = new ContextMenu();
        menu.getItems().addAll(edit(), deleteIcon());
        properties.getSelectionModel().selectFirst();
        properties.setCellFactory(new CleanPropertyCellFactory(menu));

    }

    private MenuItem edit() {
        FontIcon icon = new FontIcon(FluentUiFilledAL.DOCUMENT_EDIT_20);
        icon.getStyleClass().add(Styles.BUTTON_ICON);
        MenuItem item = new MenuItem("编辑", icon);
        item.setOnAction(event -> {
            CleanProperty property = properties.getSelectionModel().getSelectedItem();
            if (property != null) {
                showFormDialog(property);
            }
        });
        return item;
    }

    private MenuItem deleteIcon() {
        FontIcon deleteIcon = new FontIcon(FluentUiFilledAL.DELETE_48);
        deleteIcon.getStyleClass().addAll(Styles.DANGER, Styles.BUTTON_ICON);
        MenuItem result = new MenuItem("删除", deleteIcon);
        result.setOnAction(event -> {
            CleanProperty property = properties.getSelectionModel().getSelectedItem();
            if (property != null) {
                this.properties.getSelectionModel().selectPrevious();
                this.properties.getItems().remove(property);
                StoreFactory.clean().delete(property);
            }
        });
        return result;
    }

    public void addConfig(ActionEvent event) {
        showFormDialog(new CleanProperty());
    }

    private void showFormDialog(CleanProperty property) {
        if (formResource == null) {
            formResource = Loaders.loader("/fxml/clean/components/form.fxml");
            formStage = Windows.stage(formResource.parent());
        }
        CleanFormController controller = formResource.controller();
        controller.setProperty(property);
        controller.setOnChange(this::onPropertyChange);
        if (!formStage.isShowing()) {
            formStage.showAndWait();
        }
    }

    private void onPropertyChange(CleanProperty property) {
        if (StringUtils.isEmpty(property.getId())) {
            property.setId(StringUtils.uuid());
            this.properties.getItems().add(property);
        }
        this.properties.getSelectionModel().select(property);
        StoreFactory.clean().save(property);
    }

    @FXML
    public void start(ActionEvent event) {
        CleanProperty property = properties.getSelectionModel().getSelectedItem();
        if (property != null) {
            File folder = new File(property.getPath());
            if (!folder.exists() || folder.listFiles() == null) {
                this.log.setText(property.getPath() + "不存在,或者文件夹为空");
            } else {
                this.tableView.getItems().clear();
                progressBar.setProgress(0);
                log.setText("");
                this.task = new CleanTask(folder, property.getIncludes(), property.getExcludes(), (item -> {
                    this.tableView.getItems().add(item);
                }));
                this.task.setOnCancelled((e) -> {
                    progressBar.setProgress(0);
                    this.log.setText("已取消");
                    this.running.set(INIT);
                    this.tableView.getItems().clear();
                });
                this.task.messageProperty().addListener((_, _, newValue) -> {
                    if (StringUtils.isNotEmpty(newValue) && !this.task.isCancelled()) {
                        log.setText(newValue);
                    }
                });
                this.task.progressProperty().addListener((_, _, newValue) -> {
                    if (newValue != null  && !this.task.isCancelled()) {
                        progressBar.setProgress(newValue.doubleValue());
                    }
                });
                this.task.setOnSucceeded(e -> {
                    progressBar.setProgress(1);
                    this.running.set(SCAN_COMPLETED);
                });
                running.set(SCANNING);
                new Thread(task).start();
            }

        }

    }

    public void stop(ActionEvent event) {
        if (task != null) {
            task.cancel();
        }
    }

    private void updateButtonState() {
        int status = running.get();
        if (status == INIT) {
            progressBar.setProgress(0);
            // 初始状态- 扫描按钮可用-可见
            this.scanButton.setManaged(true);
            this.scanButton.setVisible(true);
            this.scanButton.setDisable(false);
            // 初始状态- 停止扫描按钮不可见
            this.stopButton.setManaged(false);
            this.stopButton.setVisible(false);
            // 初始状态- 删除扫描按钮不可用
            this.deleteButton.setDisable(true);
        } else if (status == SCANNING) {
            // 扫描中- 扫描按钮不可见
            this.scanButton.setManaged(false);
            this.scanButton.setVisible(false);
            this.scanButton.setDisable(false);
            // 扫描中- 停止扫描按钮可用-可见
            this.stopButton.setManaged(true);
            this.stopButton.setVisible(true);
            this.stopButton.setDisable(false);
            // 扫描中- 删除扫描按钮不可用
            this.deleteButton.setDisable(true);
        } else if (status == SCAN_COMPLETED) {
            // 扫描完成- 扫描按钮可用-可见
            this.scanButton.setManaged(true);
            this.scanButton.setVisible(true);
            this.scanButton.setDisable(false);
            // 扫描完成- 停止扫描按钮不可见
            this.stopButton.setManaged(false);
            this.stopButton.setVisible(false);
            // 扫描完成- 删除扫描按钮
            this.deleteButton.setDisable(false);
        } else if (status == DELETING) {
            // 扫描完成- 扫描按钮可用-可见
            this.scanButton.setManaged(true);
            this.scanButton.setVisible(true);
            this.scanButton.setDisable(true);
            // 扫描完成- 停止扫描按钮不可见
            this.stopButton.setManaged(false);
            this.stopButton.setVisible(false);
            // 扫描完成- 删除扫描按钮
            this.deleteButton.setDisable(false);
        }
    }

    public void delete(ActionEvent event) {
        List<FileItem> files = this.tableView.getItems().stream().toList();
        DeleteFileTask deleteTask = new DeleteFileTask(files, (file) -> {
            this.tableView.getItems().remove(file);
            this.tableView.refresh();
        });
        deleteTask.setOnSucceeded((e) -> {
            this.running.set(INIT);
            this.tableView.refresh();
        });
        deleteTask.setOnFailed(e -> {
            this.running.set(INIT);
            this.tableView.refresh();
        });
        deleteTask.messageProperty().addListener((observable, oldValue, newValue) -> {
            if (StringUtils.isNotEmpty(newValue)) {
                log.setText(newValue);
            }
        });
        deleteTask.progressProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                progressBar.setProgress(newValue.doubleValue());
            }
        });
        new Thread(deleteTask).start();
    }
}
