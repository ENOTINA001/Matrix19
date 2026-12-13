package matrix;

/** Формирует текстовое представление результата. */
public final class MatrixFormatter {
    /** Запрещает создание экземпляра служебного класса. */
    private MatrixFormatter() { }

    /**
     * Преобразует матрицу в многострочный текст.
     * @param matrix исходная матрица
     * @return текст с разделителями столбцов
     */
    public static String format(Matrix matrix) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < matrix.rows(); i++) {
            for (int j = 0; j < matrix.columns(); j++) {
                if (j > 0) { text.append('\t'); }
                text.append(number(matrix.get(i, j)));
            }
            text.append('\n');
        }
        return text.toString();
    }

    /**
     * Представляет число без потери значащих цифр double.
     * @param value число
     * @return строка результата
     */
    public static String number(double value) {
        if (value == 0) { return "0"; }
        String text = Double.toString(value);
        return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
    }
}
