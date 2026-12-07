import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PCDlab3 extends JFrame {
    private static JTextArea textArea;
    private static int[] array = new int[100];
    private static Thread2 th2;
    private static Thread4 th4;

    public PCDlab3() {
        setTitle("ЛР 3 — Вариант 1 (Задачи 2 и 4) — Victor Corovai");
        setSize(650, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        JButton startButton = new JButton("Запустить потоки Th2 и Th4");
        startButton.addActionListener(e -> {
            startButton.setEnabled(false);
            startExecution();
        });
        add(startButton, BorderLayout.SOUTH);
    }

    private static void log(String text) {
        SwingUtilities.invokeLater(() -> textArea.append(text));
    }

    private static void printAnimated(String text) {
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            log(String.valueOf(c));
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        log("\n");
    }

    static class Thread2 extends Thread {
        @Override
        public void run() {
            log("=== Запуск Th2 (Задача 2: суммы четных с конца) ===\n");
            List<Integer> evens = new ArrayList<>();
            for (int i = array.length - 1; i >= 0; i--) {
                if (array[i] % 2 == 0) {
                    evens.add(array[i]);
                }
            }

            for (int i = 0; i + 1 < evens.size(); i += 2) {
                int a = evens.get(i);
                int b = evens.get(i + 1);
                log("Th2: " + a + " + " + b + " = " + (a + b) + "\n");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            this.interrupt();
            if (this.isInterrupted()) {
                log("Th2 завершил вычисления. Вывод имени: ");
                printAnimated("Victor");
            }
        }
    }

    static class Thread4 extends Thread {
        @Override
        public void run() {
            log("=== Запуск Th4 (Задача 4: интервал [300, 700] с конца) ===\n");
            StringBuilder sb = new StringBuilder();
            int count = 0;
            for (int i = 700; i >= 300; i--) {
                sb.append(i).append(" ");
                count++;
                if (count % 20 == 0) {
                    sb.append("\n");
                }
            }
            log(sb.toString() + "\n");

            while (th2 != null && th2.isAlive()) {
                Thread.yield();
            }

            log("Th4 завершил обход. Вывод группы: ");
            printAnimated("CR-243");
        }
    }

    private void startExecution() {
        Random rand = new Random();
        StringBuilder arrStr = new StringBuilder("Сгенерированный массив (100 элементов):\n");
        for (int i = 0; i < array.length; i++) {
            array[i] = rand.nextInt(100) + 15;
            arrStr.append(array[i]).append(" ");
            if ((i + 1) % 20 == 0) arrStr.append("\n");
        }
        arrStr.append("\n");
        log(arrStr.toString());

        th2 = new Thread2();
        th4 = new Thread4();

        th2.setPriority(Thread.MAX_PRIORITY);
        th4.setPriority(Thread.MIN_PRIORITY);

        th2.start();
        th4.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PCDlab3().setVisible(true));
    }
}
