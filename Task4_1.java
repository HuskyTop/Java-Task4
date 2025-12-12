package Task4;

import java.util.*;
import java.util.concurrent.*;

public class Task4_1 {

    public static void main(String[] args) {
        System.out.println("Main thread: " + Thread.currentThread().getName() + " start");

        // supplyAsync асинхронно генерує двовимірний масив 3х3 й повертає його
        // (int[][])
        CompletableFuture<int[][]> matrixFuture = CompletableFuture.supplyAsync(() -> {
            long start = System.nanoTime();
            System.out.println("supplyAsync: Creating matrix...");

            int[][] matrix = new int[3][3];
            Random random = new Random();
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    matrix[i][j] = random.nextInt(100);
                }
            }
            printExecutionTime("Matrix is ready", start);
            return matrix;
        });

        // thenAcceptAsync щоб почекати матрицю з matrixFuture і потім вивсети її теж
        // асинхронно. Нічого не повертає
        // Завдання основного потоку не змінюються
        CompletableFuture<Void> printRawTask = matrixFuture.thenAcceptAsync(matrix -> {
            long start = System.nanoTime();
            System.out.println("\nthenAcceptAsync: Printing matrix:");
            for (int[] row : matrix) {
                System.out.println(Arrays.toString(row));
            }
            printExecutionTime("Main array output: ", start);
        });

        // thenApplyAsync() знову ж таки очкуємо завершення задачі matrixFuture, для
        // того, щоб далі
        // з неї пустити дані паралельно до printRawTask
        // Перетворюємо масив (матрицю) на список стовпців й повертає його
        CompletableFuture<List<String>> processColumnsTask = matrixFuture.thenApplyAsync(matrix -> {
            long start = System.nanoTime();
            System.out.println("\nthenApplyAsync: Columns processing...");

            List<String> formattedColumns = new ArrayList<>();
            for (int col = 0; col < 3; col++) {
                StringBuilder sb = new StringBuilder();
                sb.append("Column  ").append(col + 1).append(": ");
                for (int row = 0; row < 3; row++) {
                    sb.append(matrix[row][col]);
                    if (row < 2)
                        sb.append(", ");
                }
                formattedColumns.add(sb.toString());
            }

            printExecutionTime("Columns formatting", start);
            return formattedColumns;
        });

        // thenAcceptAsync(). Очікуємо завершення попередньої для початку нової (і все
        // асинхронно!). Нічого не повертає
        // Отримуємо список рядків і виводимо їх на екран
        CompletableFuture<Void> printColumnsTask = processColumnsTask.thenAcceptAsync(columns -> {
            long start = System.nanoTime();
            System.out.println("\nthenAcceptAsync: columns result:");
            for (String colStr : columns) {
                System.out.println(colStr);
            }
            printExecutionTime("Result: ", start);
        });

        // thenRunAsync() чекаємо завершення попередніх для того, аби оголосити, що все
        // зроблене
        CompletableFuture<Void> finalTask = printColumnsTask.thenRunAsync(() -> {
            long start = System.nanoTime();
            System.out.println("\nthenRunAsync: All ascyncs functions is over.");
            printExecutionTime("Finale: ", start);
        });

        // Очікування завершення всіх задач
        try {
            CompletableFuture.allOf(printRawTask, finalTask).get();
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }

        System.out.println("Main thread is completed.");
    }

    // Метод для виводу часу виконання
    private static void printExecutionTime(String taskName, long startTimeNano) {
        long duration = System.nanoTime() - startTimeNano;
        double ms = duration / 1_000_000.0;
        System.out.printf("Full executing time: '%s': %.3f ms%n", taskName, ms);
    }
}