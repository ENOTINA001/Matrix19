package matrix;

import java.io.File;
import java.io.IOException;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Главное окно приложения для работы с матрицами. */
public final class MatrixApplication extends Application {
    private static final Logger LOG = LogManager.getLogger(MatrixApplication.class);
    private Matrix a;
    private Matrix b;
    private Stage stage;
    private final TextArea viewA = new TextArea();
    private final TextArea viewB = new TextArea();
    private final TextArea result = new TextArea();
    private final Label infoA = new Label("Файл не выбран");
    private final Label infoB = new Label("Файл не выбран");
    private final Label status = new Label("Выберите файлы матриц.");

    /**
     * Создает и показывает главное окно.
     * @param primaryStage основная сцена приложения
     */
    @Override public void start(Stage primaryStage) {
        stage = primaryStage;
        VBox root = new VBox(12);
        root.setPadding(new Insets(16));
        VBox panelA = matrixPanel("Матрица A", viewA, infoA, true);
        VBox panelB = matrixPanel("Матрица B", viewB, infoB, false);
        HBox panels = new HBox(12, panelA, panelB);
        HBox.setHgrow(panelA, Priority.ALWAYS);
        HBox.setHgrow(panelB, Priority.ALWAYS);
        root.getChildren().addAll(panels, operations(), new Label("Результат"), result, status);
        prepareArea(result);
        VBox.setVgrow(result, Priority.ALWAYS);
        status.setWrapText(true);
        stage.setTitle("Работа с двумя матрицами");
        stage.setScene(new Scene(root, 850, 580));
        stage.setMinWidth(650);
        stage.setMinHeight(450);
        stage.show();
        LOG.info("Приложение запущено");
    }

    /**
     * Создает панель загрузки одной матрицы.
     * @param name название панели
     * @param view область вывода
     * @param info подпись файла и размера
     * @param first признак матрицы A
     * @return панель
     */
    private VBox matrixPanel(String name, TextArea view, Label info, boolean first) {
        prepareArea(view);
        info.setWrapText(true);
        Button load = new Button("Загрузить из файла");
        load.setOnAction(event -> load(first));
        return new VBox(8, new Label(name), load, info, view);
    }

    /**
     * Настраивает поле вывода, запрещая редактирование.
     * @param area текстовое поле
     */
    private void prepareArea(TextArea area) {
        area.setEditable(false);
        area.setWrapText(false);
        area.setPrefRowCount(6);
        area.setStyle("-fx-font-family: monospace; -fx-font-size: 13px;");
    }

    /** @return панель кнопок математических операций */
    private FlowPane operations() {
        FlowPane pane = new FlowPane(8, 8);
        String[] names = {"A + B", "A - B", "A × B", "det(A)", "det(B)"};
        for (String name : names) {
            Button button = new Button(name);
            button.setOnAction(event -> calculate(name));
            pane.getChildren().add(button);
        }
        Button clear = new Button("Очистить");
        clear.setOnAction(event -> clear());
        pane.getChildren().add(clear);
        return pane;
    }

    /**
     * Выбирает файл и загружает матрицу, сохраняя прежнюю при ошибке.
     * @param first признак матрицы A
     */
    private void load(boolean first) {
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Выберите матрицу " + (first ? "A" : "B"));
            chooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Текстовые файлы", "*.txt"),
                    new FileChooser.ExtensionFilter("Все файлы", "*.*"));
            File file = chooser.showOpenDialog(stage);
            if (file == null) { return; }
            Matrix loaded = MatrixFile.read(file.toPath());
            if (first) { a = loaded; } else { b = loaded; }
            TextArea view = first ? viewA : viewB;
            Label info = first ? infoA : infoB;
            view.setText(MatrixFormatter.format(loaded));
            info.setText(file.getName() + " | " + loaded.rows() + " × " + loaded.columns());
            result.clear();
            status.setText("Матрица загружена.");
            LOG.info("Загружена матрица {}: {} x {}", first ? "A" : "B",
                    loaded.rows(), loaded.columns());
        } catch (IOException | RuntimeException e) {
            showError("Не удалось загрузить матрицу", e);
        }
    }

    /**
     * Проверяет наличие матрицы перед операцией.
     * @param matrix проверяемая матрица
     * @param name название матрицы
     * @return загруженная матрица
     */
    private Matrix require(Matrix matrix, String name) {
        if (matrix == null) { throw new IllegalArgumentException("Загрузите матрицу " + name); }
        return matrix;
    }

    /**
     * Выбирает вычисление и показывает результат.
     * @param operation обозначение операции
     */
    private void calculate(String operation) {
        result.clear();
        try {
            String text = switch (operation) {
                case "A + B" -> MatrixFormatter.format(MatrixOperations.add(require(a, "A"), require(b, "B")));
                case "A - B" -> MatrixFormatter.format(MatrixOperations.subtract(require(a, "A"), require(b, "B")));
                case "A × B" -> MatrixFormatter.format(MatrixOperations.multiply(require(a, "A"), require(b, "B")));
                case "det(A)" -> MatrixFormatter.number(MatrixOperations.determinant(require(a, "A")));
                case "det(B)" -> MatrixFormatter.number(MatrixOperations.determinant(require(b, "B")));
                default -> throw new IllegalArgumentException("Неизвестная операция");
            };
            result.setText(operation + " =\n" + text);
            status.setText("Операция выполнена успешно.");
            LOG.info("Выполнена операция {}", operation);
        } catch (RuntimeException e) {
            showError("Ошибка вычисления", e);
        }
    }

    /**
     * Отображает сообщение об ошибке и записывает событие в журнал.
     * @param message краткое описание
     * @param error исключение
     */
    private void showError(String message, Exception error) {
        LOG.warn(message, error);
        status.setText(message + ". " + error.getMessage());
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(stage);
        alert.setTitle("Ошибка");
        alert.setHeaderText(message);
        alert.setContentText(error.getMessage());
        alert.showAndWait();
    }

    /** Сбрасывает состояние и очищает поля окна. */
    private void clear() {
        a = null;
        b = null;
        viewA.clear();
        viewB.clear();
        result.clear();
        infoA.setText("Файл не выбран");
        infoB.setText("Файл не выбран");
        status.setText("Выберите файлы матриц.");
        LOG.info("Данные очищены");
    }

    /** Регистрирует штатное завершение приложения. */
    @Override public void stop() { LOG.info("Приложение завершено"); }
}
