import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class App {

    public static class Bloco {
        private int id;
        int numero;
        String cor;

        public Bloco(int id, int numero, String cor) {
            this.id = id;
            this.numero = numero;
            this.cor = cor;
        }

        @Override
        public String toString() {
            return "Bloco{id=" + id + ", numero=" + numero + ", cor='" + cor + "'}";
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        int encontrado = 0;

        ArrayList<Bloco> blocos = new ArrayList<>(List.of(
                new Bloco(1, 1, "vermelho"),
                new Bloco(2, 2, "verde"),
                new Bloco(3, 1, "vermelho"),
                new Bloco(4, 2, "verde")));

        Collections.shuffle(blocos);
        for (Bloco bloco : blocos) {
            System.out.print(bloco.id + " ");
        }
        do {

            System.out.println("\nDigite o número do bloco para verificar se é igual ao próximo: ");
            int numero1 = sc.nextInt();
            System.out.println("Digite o número do próximo bloco: ");
            int numero2 = sc.nextInt();
            if (blocos.get(numero1 - 1).cor == blocos.get(numero2 - 1).cor) {
                System.out.println("Blocos iguais!");
                encontrado += 1;
            } else {
                System.out.println("Blocos diferentes!");
            }

        } while (encontrado < 2);
        sc.close();
    }
}
