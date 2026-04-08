package ru.labb3.viewer.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import ru.labb3.viewer.model.ImageCollection;
import ru.labb3.viewer.model.ImageEntry;
import ru.labb3.viewer.model.ImageFilter;
import ru.labb3.viewer.model.ImageIterator;
import ru.labb3.viewer.service.ImageLibraryService;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

public class MainController {
    @FXML
    private Label folderLabel;
    @FXML
    private Label counterLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private ImageView imageView;
    @FXML
    private ComboBox<ImageFilter> filterComboBox;
    @FXML
    private ComboBox<TransitionMode> transitionComboBox;
    @FXML
    private TextArea fileInfoArea;
    @FXML
    private Button previousButton;
    @FXML
    private Button nextButton;
    @FXML
    private Button firstButton;
    @FXML
    private Button lastButton;
    @FXML
    private Button autoPlayButton;
    @FXML
    private CheckBox loopDelayCheckBox;

    private final ImageLibraryService imageLibraryService = new ImageLibraryService();
    private final BooleanProperty autoPlaying = new SimpleBooleanProperty(false);
    private ImageIterator iterator = new ImageCollection(java.util.Collections.<ImageEntry>emptyList()).iterator();
    private Path currentFolder = Paths.get("src", "main", "resources", "sample-images").toAbsolutePath();
    private Animation autoPlayAnimation;

    @FXML
    public void initialize() {
        filterComboBox.getItems().setAll(ImageFilter.values());
        filterComboBox.getSelectionModel().select(ImageFilter.ALL);

        transitionComboBox.getItems().setAll(TransitionMode.values());
        transitionComboBox.getSelectionModel().select(TransitionMode.FADE);

        autoPlaying.addListener((observable, oldValue, playing) ->
                autoPlayButton.setText(playing ? "Стоп" : "Автопросмотр"));
        autoPlayButton.setText("Автопросмотр");

        filterComboBox.setOnAction(event -> reloadFolder(true));
        transitionComboBox.setOnAction(event -> refreshCurrentImage());

        folderLabel.setText(currentFolder.toString());
        loopDelayCheckBox.setSelected(true);
        reloadFolder(true);
    }

    @FXML
    private void chooseFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Выберите папку с изображениями");

        File initialDirectory = currentFolder != null && currentFolder.toFile().exists()
                ? currentFolder.toFile()
                : new File(System.getProperty("user.home"));
        chooser.setInitialDirectory(initialDirectory);

        Stage stage = (Stage) imageView.getScene().getWindow();
        File selected = chooser.showDialog(stage);
        if (selected != null) {
            currentFolder = selected.toPath();
            folderLabel.setText(currentFolder.toAbsolutePath().toString());
            reloadFolder(true);
        }
    }

    @FXML
    private void showNext() {
        if (iterator.isEmpty()) {
            return;
        }
        showEntry(iterator.next(), true);
    }

    @FXML
    private void showPrevious() {
        if (iterator.isEmpty()) {
            return;
        }
        showEntry(iterator.previous(), false);
    }

    @FXML
    private void showFirst() {
        if (iterator.isEmpty()) {
            return;
        }
        showEntry(iterator.first(), false);
    }

    @FXML
    private void showLast() {
        if (iterator.isEmpty()) {
            return;
        }
        showEntry(iterator.last(), true);
    }

    @FXML
    private void toggleAutoPlay() {
        if (autoPlaying.get()) {
            stopAutoPlay();
        } else {
            startAutoPlay();
        }
    }

    private void startAutoPlay() {
        if (iterator.isEmpty()) {
            statusLabel.setText("Автопросмотр недоступен: папка пуста");
            return;
        }

        stopAutoPlay();

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(loopDelayCheckBox.isSelected() ? 2.0 : 0.8), event -> showNext())
        );
        timeline.setCycleCount(Animation.INDEFINITE);
        autoPlayAnimation = timeline;
        autoPlayAnimation.play();
        autoPlaying.set(true);
        statusLabel.setText("Автопросмотр запущен");
    }

    private void stopAutoPlay() {
        if (autoPlayAnimation != null) {
            autoPlayAnimation.stop();
            autoPlayAnimation = null;
        }
        autoPlaying.set(false);
        statusLabel.setText(iterator.isEmpty() ? "Нет изображений" : "Автопросмотр остановлен");
    }

    private void reloadFolder(boolean resetToFirst) {
        stopAutoPlay();
        try {
            ImageCollection collection = imageLibraryService.load(currentFolder, filterComboBox.getValue());
            iterator = collection.iterator();
            if (iterator.isEmpty()) {
                showEmptyState();
                return;
            }

            ImageEntry entry = resetToFirst ? iterator.first() : iterator.current();
            if (entry == null) {
                entry = iterator.first();
            }
            showEntry(entry, true);
            statusLabel.setText("Загружено изображений: " + iterator.size());
        } catch (Exception ex) {
            showEmptyState();
            statusLabel.setText("Ошибка загрузки: " + ex.getMessage());
        }
    }

    private void refreshCurrentImage() {
        if (!iterator.isEmpty()) {
            showEntry(iterator.current(), true);
        }
    }

    private void showEntry(ImageEntry entry, boolean forward) {
        if (entry == null) {
            showEmptyState();
            return;
        }

        Image image = loadImage(entry);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);
        imageView.setImage(image);
        playTransition(forward);

        counterLabel.setText((iterator.getIndex() + 1) + " из " + iterator.size());
        fileInfoArea.setText(entry.getDetails());
        statusLabel.setText("Текущий файл: " + entry.getPath().getFileName());
        updateButtons(true);
    }

    private Image loadImage(ImageEntry entry) {
        return new Image(entry.getPath().toUri().toString(), false);
    }

    private void playTransition(boolean forward) {
        if (transitionComboBox.getValue() == TransitionMode.SLIDE) {
            double fromX = forward ? 60 : -60;
            imageView.setTranslateX(fromX);
            imageView.setOpacity(0);

            TranslateTransition slide = new TranslateTransition(Duration.millis(320), imageView);
            slide.setFromX(fromX);
            slide.setToX(0);

            FadeTransition fade = new FadeTransition(Duration.millis(320), imageView);
            fade.setFromValue(0);
            fade.setToValue(1);

            new ParallelTransition(slide, fade).play();
            return;
        }

        imageView.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(350), imageView);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void showEmptyState() {
        imageView.setImage(null);
        counterLabel.setText("0 из 0");
        fileInfoArea.setText("Изображения не найдены.\n\nПроверьте папку или выберите другой фильтр.");
        statusLabel.setText("Папка пуста или изображения не подходят под фильтр");
        updateButtons(false);
    }

    private void updateButtons(boolean enabled) {
        previousButton.setDisable(!enabled);
        nextButton.setDisable(!enabled);
        firstButton.setDisable(!enabled);
        lastButton.setDisable(!enabled);
        autoPlayButton.setDisable(!enabled);
    }
}
