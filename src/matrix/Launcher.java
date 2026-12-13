package matrix;

import javafx.application.Application;

/** Точка входа в приложение при запуске JAR. */
public final class Launcher {
    /** Запрещает создание экземпляра класса запуска. */
    private Launcher() { }

    /**
     * Запускает графическое приложение.
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Application.launch(MatrixApplication.class, args);
    }
}
