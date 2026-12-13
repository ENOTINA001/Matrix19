package matrix;

/** Математические операции над матрицами. */
public final class MatrixOperations {
    /** Запрещает создание экземпляра служебного класса. */
    private MatrixOperations() { }

    /**
     * Складывает две матрицы.
     * @param a первая матрица
     * @param b вторая матрица
     * @return сумма
     */
    public static Matrix add(Matrix a, Matrix b) {
        return combine(a, b, 1);
    }

    /**
     * Вычитает вторую матрицу из первой.
     * @param a уменьшаемое
     * @param b вычитаемое
     * @return разность
     */
    public static Matrix subtract(Matrix a, Matrix b) {
        return combine(a, b, -1);
    }

    /**
     * Выполняет поэлементную операцию с заданным знаком.
     * @param a первая матрица
     * @param b вторая матрица
     * @param sign знак второго слагаемого
     * @return результат
     */
    private static Matrix combine(Matrix a, Matrix b, int sign) {
        if (a.rows() != b.rows() || a.columns() != b.columns()) {
            throw new IllegalArgumentException("Размеры матриц должны совпадать.");
        }
        double[][] result = new double[a.rows()][a.columns()];
        for (int i = 0; i < a.rows(); i++) {
            for (int j = 0; j < a.columns(); j++) {
                result[i][j] = checked(a.get(i, j) + sign * b.get(i, j));
            }
        }
        return new Matrix(result);
    }

    /**
     * Умножает первую матрицу на вторую.
     * @param a левый множитель
     * @param b правый множитель
     * @return произведение
     */
    public static Matrix multiply(Matrix a, Matrix b) {
        if (a.columns() != b.rows()) {
            throw new IllegalArgumentException("Столбцы A должны совпадать со строками B.");
        }
        double[][] result = new double[a.rows()][b.columns()];
        for (int i = 0; i < a.rows(); i++) {
            for (int j = 0; j < b.columns(); j++) {
                double sum = 0;
                for (int k = 0; k < a.columns(); k++) {
                    sum = checked(sum + checked(a.get(i, k) * b.get(k, j)));
                }
                result[i][j] = sum;
            }
        }
        return new Matrix(result);
    }

    /**
     * Вычисляет определитель методом Гаусса с выбором ведущей строки.
     * @param matrix квадратная матрица
     * @return определитель
     */
    public static double determinant(Matrix matrix) {
        if (matrix.rows() != matrix.columns()) {
            throw new IllegalArgumentException("Определитель требует квадратной матрицы.");
        }
        double[][] a = matrix.copy();
        double result = 1;
        for (int k = 0; k < a.length; k++) {
            int pivot = pivotRow(a, k);
            if (a[pivot][k] == 0.0) { return 0.0; }
            if (pivot != k) {
                double[] temp = a[k];
                a[k] = a[pivot];
                a[pivot] = temp;
                result = -result;
            }
            result = checked(result * a[k][k]);
            eliminate(a, k);
        }
        return result;
    }

    /**
     * Ищет строку с максимальным модулем элемента в столбце.
     * @param a рабочая копия матрицы
     * @param k текущий столбец
     * @return индекс ведущей строки
     */
    private static int pivotRow(double[][] a, int k) {
        int pivot = k;
        for (int i = k + 1; i < a.length; i++) {
            if (Math.abs(a[i][k]) > Math.abs(a[pivot][k])) { pivot = i; }
        }
        return pivot;
    }

    /**
     * Обнуляет элементы ниже ведущего элемента.
     * @param a рабочая копия матрицы
     * @param k текущий столбец
     */
    private static void eliminate(double[][] a, int k) {
        for (int i = k + 1; i < a.length; i++) {
            double factor = a[i][k] / a[k][k];
            a[i][k] = 0;
            for (int j = k + 1; j < a.length; j++) {
                a[i][j] = checked(a[i][j] - factor * a[k][j]);
            }
        }
    }

    /**
     * Проверяет отсутствие переполнения и неопределенного результата.
     * @param value вычисленное число
     * @return проверенное число
     */
    private static double checked(double value) {
        if (!Double.isFinite(value)) {
            throw new ArithmeticException("Числовое переполнение при вычислении.");
        }
        return value;
    }
}
