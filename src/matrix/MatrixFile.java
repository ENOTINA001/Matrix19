package matrix;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Чтение матриц из текстовых файлов UTF-8. */
public final class MatrixFile {
    private static final long MAX_BYTES = 1024 * 1024;

    /** Запрещает создание экземпляра служебного класса. */
    private MatrixFile() { }

    /**
     * Загружает матрицу из файла с числами, разделенными пробелами.
     * @param path путь к файлу
     * @return прочитанная матрица
     * @throws IOException при ошибке чтения
     * @throws IllegalArgumentException при неверном формате
     */
    public static Matrix read(Path path) throws IOException {
        if (Files.size(path) > MAX_BYTES) {
            throw new IllegalArgumentException("Файл больше 1 МБ.");
        }
        List<double[]> rows = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                number++;
                if (number == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.isBlank()) { continue; }
                if (rows.size() >= Matrix.LIMIT) {
                    throw new IllegalArgumentException("Слишком много строк.");
                }
                rows.add(parseRow(line, number));
            }
        }
        return new Matrix(rows.toArray(new double[0][]));
    }

    /**
     * Преобразует строку текста в числовой массив.
     * @param line исходная строка
     * @param number номер строки в файле
     * @return массив чисел
     */
    private static double[] parseRow(String line, int number) {
        String[] parts = line.strip().split("\\s+");
        if (parts.length > Matrix.LIMIT) {
            throw new IllegalArgumentException("Слишком много столбцов.");
        }
        double[] row = new double[parts.length];
        for (int j = 0; j < parts.length; j++) {
            try {
                row[j] = Double.parseDouble(parts[j]);
                if (!Double.isFinite(row[j])) { throw new NumberFormatException(); }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Неверное число: строка "
                        + number + ", столбец " + (j + 1), e);
            }
        }
        return row;
    }
}
