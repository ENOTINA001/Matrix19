import matrix.*;
import java.nio.file.Path;
import java.io.IOException;

/** Проверка математического ядра средствами стандартного JDK, без JUnit. */
public class CoreCheck {
    /**
     * Выполняет контрольные примеры и печатает результат.
     * @param args аргументы командной строки
     * @throws IOException если контрольный файл недоступен
     */
    public static void main(String[] args) throws IOException {
        Matrix a = MatrixFile.read(Path.of("examples/A.txt"));
        Matrix b = MatrixFile.read(Path.of("examples/B.txt"));
        check("addition", MatrixOperations.add(a,b), new double[][]{{6,8},{10,12}});
        check("subtraction", MatrixOperations.subtract(a,b), new double[][]{{-4,-4},{-4,-4}});
        check("multiplication", MatrixOperations.multiply(a,b), new double[][]{{19,22},{43,50}});
        scalar("det A", MatrixOperations.determinant(a), -2);
        scalar("det B", MatrixOperations.determinant(b), -2);
        Matrix rect = MatrixFile.read(Path.of("examples/rectangular.txt"));
        check("rectangular product", MatrixOperations.multiply(a,rect), new double[][]{{9,12,15},{19,26,33}});
        scalar("singular", MatrixOperations.determinant(MatrixFile.read(Path.of("examples/singular.txt"))), 0);
        scalar("row exchange", MatrixOperations.determinant(MatrixFile.read(Path.of("examples/pivot.txt"))), -2);
        scalar("1x1", MatrixOperations.determinant(MatrixFile.read(Path.of("examples/one.txt"))), 1);
        expect("incompatible addition", () -> MatrixOperations.add(a,rect));
        expect("incompatible multiplication", () -> MatrixOperations.multiply(rect,a));
        expect("non-square determinant", () -> MatrixOperations.determinant(rect));
        expect("ragged file", () -> MatrixFile.read(Path.of("examples/ragged.txt")));
        expect("invalid number", () -> MatrixFile.read(Path.of("examples/invalid.txt")));
        expect("empty file", () -> MatrixFile.read(Path.of("examples/empty.txt")));
        expect("missing file", () -> MatrixFile.read(Path.of("examples/missing.txt")));
        expect("overflow", () -> MatrixOperations.add(new Matrix(new double[][]{{Double.MAX_VALUE}}),new Matrix(new double[][]{{Double.MAX_VALUE}})));
        check("input unchanged", a, new double[][]{{1,2},{3,4}});
        System.out.println("18 checks passed.");
    }
    /**
     * Сравнивает все элементы матрицы с эталоном.
     * @param name название проверки
     * @param actual фактическая матрица
     * @param expected ожидаемые элементы
     */
    private static void check(String name, Matrix actual, double[][] expected) {
        if (actual.rows()!=expected.length || actual.columns()!=expected[0].length) throw new AssertionError(name);
        for (int i=0;i<actual.rows();i++) for(int j=0;j<actual.columns();j++) {
            if (Math.abs(actual.get(i,j)-expected[i][j])>1e-10) throw new AssertionError(name);
        }
        System.out.println("PASS " + name);
    }
    /**
     * Сравнивает скалярный результат с эталоном.
     * @param name название проверки
     * @param actual фактическое значение
     * @param expected ожидаемое значение
     */
    private static void scalar(String name, double actual, double expected) {
        if (!Double.isFinite(actual) || Math.abs(actual-expected)>1e-10) throw new AssertionError(name);
        System.out.println("PASS " + name);
    }
    /**
     * Проверяет ожидаемую ошибку.
     * @param name название проверки
     * @param task проверяемое действие
     */
    private static void expect(String name, Task task) {
        try { task.run(); } catch (IllegalArgumentException | ArithmeticException | IOException e) {
            System.out.println("PASS " + name + ": " + e.getMessage()); return;
        }
        throw new AssertionError(name + ": exception expected");
    }
    /** Действие, способное выбросить IOException. */
    private interface Task {
        /** @throws IOException при ошибке ввода-вывода */
        void run() throws IOException;
    }
}
