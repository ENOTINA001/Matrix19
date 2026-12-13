package matrix;

/** Неизменяемая прямоугольная матрица вещественных чисел. */
public final class Matrix {
    /** Максимальное число строк или столбцов. */
    public static final int LIMIT = 100;
    private final double[][] data;

    /**
     * Создает матрицу, копируя переданные элементы.
     * @param values элементы матрицы
     * @throws IllegalArgumentException при недопустимых данных
     */
    public Matrix(double[][] values) {
        if (values == null || values.length == 0 || values.length > LIMIT
                || values[0] == null || values[0].length == 0
                || values[0].length > LIMIT) {
            throw new IllegalArgumentException("Размер матрицы: от 1 до 100.");
        }
        int columns = values[0].length;
        data = new double[values.length][columns];
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null || values[i].length != columns) {
                throw new IllegalArgumentException("Строки разной длины.");
            }
            for (int j = 0; j < columns; j++) {
                if (!Double.isFinite(values[i][j])) {
                    throw new IllegalArgumentException("Число должно быть конечным.");
                }
                data[i][j] = values[i][j];
            }
        }
    }

    /** @return количество строк */
    public int rows() { return data.length; }

    /** @return количество столбцов */
    public int columns() { return data[0].length; }

    /**
     * Возвращает элемент по индексам, начиная с нуля.
     * @param row индекс строки
     * @param column индекс столбца
     * @return элемент матрицы
     */
    public double get(int row, int column) { return data[row][column]; }

    /** @return независимая копия массива элементов */
    public double[][] copy() {
        double[][] result = new double[rows()][columns()];
        for (int i = 0; i < rows(); i++) {
            System.arraycopy(data[i], 0, result[i], 0, columns());
        }
        return result;
    }
}
