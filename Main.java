public class Main {

    public static void main(String[] args) {

        System.out.println("===========================================");
        System.out.println("  LISTA DOBLEMENTE LIGADA CIRCULAR - Demo ");
        System.out.println("===========================================\n");

        DoubleCircularLinkedList<String> lista = new DoubleCircularLinkedList<>();

        // ---- Inserción -----------------------------------------------
        System.out.println(">> addLast: A, B, C, D");
        lista.addLast("A");
        lista.addLast("B");
        lista.addLast("C");
        lista.addLast("D");
        System.out.println("   Lista: " + lista);

        System.out.println("\n>> addFirst: Z");
        lista.addFirst("Z");
        System.out.println("   Lista: " + lista);

        System.out.println("\n>> addAt(2, 'M')");
        lista.addAt(2, "M");
        System.out.println("   Lista: " + lista);

        // ---- Recorrido -----------------------------------------------
        System.out.println("\n-- Recorrido hacia adelante --");
        lista.traverseForward();

        System.out.println("\n-- Recorrido hacia atrás --");
        lista.traverseBackward();

        // ---- Consultas -----------------------------------------------
        System.out.println("\n>> Tamaño: " + lista.size());
        System.out.println(">> get(0): " + lista.get(0));
        System.out.println(">> get(3): " + lista.get(3));
        System.out.println(">> contains('M'): " + lista.contains("M"));
        System.out.println(">> contains('X'): " + lista.contains("X"));

        // ---- Eliminación ---------------------------------------------
        System.out.println("\n>> removeFirst(): " + lista.removeFirst());
        System.out.println("   Lista: " + lista);

        System.out.println("\n>> removeLast(): " + lista.removeLast());
        System.out.println("   Lista: " + lista);

        System.out.println("\n>> removeAt(1): " + lista.removeAt(1));
        System.out.println("   Lista: " + lista);

        System.out.println("\n>> remove('C'): " + lista.remove("C"));
        System.out.println("   Lista: " + lista);

        // ---- Recorridos finales --------------------------------------
        System.out.println("\n-- Recorrido final hacia adelante --");
        lista.traverseForward();

        System.out.println("\n-- Recorrido final hacia atrás --");
        lista.traverseBackward();

        System.out.println("\n===========================================");
        System.out.println("  Fin de la demo");
        System.out.println("===========================================");
    }
}
