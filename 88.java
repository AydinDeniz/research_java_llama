// 88_Matrix.java

public class Matrix<T extends Number> {
    private final T[][] data;
    private final int rows;
    private final int cols;

    public Matrix(T[][] data) {
        this.data = data;
        this.rows = data.length;
        this.cols = data[0].length;
    }

    public Matrix<T> add(Matrix<T> other) {
        if (rows != other.rows || cols != other.cols) {
            throw new ArithmeticException("Matrix dimensions must match");
        }
        T[][] result = (T[][]) new Number[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[i][j] = add(data[i][j], other.data[i][j]);
            }
        }
        return new Matrix<>(result);
    }

    public Matrix<T> multiply(Matrix<T> other) {
        if (cols != other.rows) {
            throw new ArithmeticException("Matrix dimensions must match");
        }
        T[][] result = (T[][]) new Number[rows][other.cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < other.cols; j++) {
                result[i][j] = zero();
                for (int k = 0; k < cols; k++) {
                    result[i][j] = add(result[i][j], multiply(data[i][k], other.data[k][j]));
                }
            }
        }
        return new Matrix<>(result);
    }

    public Matrix<T> transpose() {
        T[][] result = (T[][]) new Number[cols][rows];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[j][i] = data[i][j];
            }
        }
        return new Matrix<>(result);
    }

    private T add(T a, T b) {
        if (a instanceof Double) {
            return (T) Double.valueOf(a.doubleValue() + b.doubleValue());
        } else if (a instanceof Integer) {
            return (T) Integer.valueOf(a.intValue() + b.intValue());
        } else {
            throw new UnsupportedOperationException();
        }
    }

    private T multiply(T a, T b) {
        if (a instanceof Double) {
            return (T) Double.valueOf(a.doubleValue() * b.doubleValue());
        } else if (a instanceof Integer) {
            return (T) Integer.valueOf(a.intValue() * b.intValue());
        } else {
            throw new UnsupportedOperationException();
        }
    }

    private T zero() {
        if (data[0][0] instanceof Double) {
            return (T) Double.valueOf(0.0);
        } else if (data[0][0] instanceof Integer) {
            return (T) Integer.valueOf(0);
        } else {
            throw new UnsupportedOperationException();
        }
    }

    public static void main(String[] args) {
        Double[][] data1 = {{1.0, 2.0}, {3.0, 4.0}};
        Double[][] data2 = {{5.0, 6.0}, {7.0, 8.0}};

        Matrix<Double> matrix1 = new Matrix<>(data1);
        Matrix<Double> matrix2 = new Matrix<>(data2);

        Matrix<Double> sum = matrix1.add(matrix2);
        Matrix<Double> product = matrix1.multiply(matrix2);
        Matrix<Double> transpose = matrix1.transpose();

        System.out.println("Sum:");
        printMatrix(sum);

        System.out.println("Product:");
        printMatrix(product);

        System.out.println("Transpose:");
        printMatrix(transpose);
    }

    private static void printMatrix(Matrix<?> matrix) {
        for (int i = 0; i < matrix.rows; i++) {
            for (int j = 0; j < matrix.cols; j++) {
                System.out.print(matrix.data[i][j] + " ");
            }
            System.out.println();
        }
    }
}