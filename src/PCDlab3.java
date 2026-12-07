public class PCDlab3 {
    public static void main(String[] args) {
        int startForward = 234;
        int endForward = 987;

        System.out.println("Проход с начала интервала [" + startForward + ", " + endForward + "]:");
        for (int i = startForward; i <= endForward; i++) {
            // Здесь можно выполнить нужное действие с элементом i
            System.out.print(i + " ");
        }
        System.out.println("\n");

        int startBackward = 123;
        int endBackward = 890;

        System.out.println("Проход с конца интервала [" + startBackward + ", " + endBackward + "]:");
        for (int i = endBackward; i >= startBackward; i--) {
            // Здесь можно выполнить нужное действие с элементом i
            System.out.print(i + " ");
        }
        System.out.println();
    }
}