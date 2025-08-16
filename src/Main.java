import model.Board;
import model.Space;
import util.BoardTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.Stream;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.stream.Collectors.toMap;
import static util.BoardTemplate.BOARD_GAME;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static Board board;
    private final static int BOARD_LIMIT = 9;

    public static void main(String[] args) {
        int option;

        final var positions = Stream.of(args)
                .collect(toMap(
                        k -> k.split(";")[0],
                        v -> v.split(";")[1]
                ));

        while (true){
            System.out.println("""
                    Selecione uma das opções a seguir
                    1 - Iniciar um novo jogo
                    2 - Colocar um novo número
                    3 - Remover um número
                    4 - Visualizar jogo atual
                    5 - Verificar status do jogo
                    6 - Limpar jogo
                    7 - Finalizar o jogo
                    8 - Sair"""
            );

            option = scanner.nextInt();

            switch (option){
                case 1 -> startGame(positions);
                case 2 -> inputNumber();
                case 3 -> removeNumber();
                case 4 -> showCurrentGame();
                case 5 -> showGameStatus();
                case 6 -> clearGame();
                case 7 -> finishGame(); 
                case 8 -> System.exit(0);
                default -> System.out.println("Opção invalida");
            }


        }
    }

    private static void finishGame() {
        if (isNull(board)){
            System.out.println("O jogo ainda nao foi iniciado");
            return;
        }

        if (board.gameFinished()){
            System.out.println("Parabén você concluiu o jogo!");
            showCurrentGame();
            board = null;
        } else if (board.hasError()) {
            System.out.println("Seu jogo ainda tem erros");
        } else {
            System.out.println("Você ainda tem espaços vazios");
        }
    }

    private static void clearGame() {
        if (isNull(board)){
            System.out.println("O jogo ainda nao foi iniciado");
            return;
        }

        System.out.println("Tem certeza que deseja limmpar seu jogo e perder todo seu progresso? (s/n)");
        var confirm = scanner.next();
        while (!confirm.equalsIgnoreCase("s") || !confirm.equalsIgnoreCase("n")){
            System.out.println("Informe s para sim e n para não");
            confirm = scanner.next();
        }

        if(confirm.equalsIgnoreCase("s")){
            board.reset();
        }
    }

    private static void showGameStatus() {
        if (isNull(board)){
            System.out.println("O jogo ainda nao foi iniciado");
            return;
        }

        System.out.printf("O jogo se encontra no status %s\n", board.getStatus().getLabel());
        if (board.hasError()){
            System.out.println("O jogo contém erros");
        } else {
            System.out.println("o jogo não contém erros");
        }
    }

    private static void showCurrentGame() {
        if (isNull(board)){
            System.out.println("O jogo ainda nao foi iniciado");
            return;
        }

        var args = new Object[81];
        var argPos = 0;

        for (int i = 0; i < BOARD_LIMIT; i++) {
            for (var col: board.getSpaces()){
                args[argPos ++] = " " + (((isNull(col.get(i). getActual()))) ? " " : col.get(i).getActual());
            }
        }
        System.out.println("Seu jogo se encontra da seguinte forma");
        System.out.printf((BOARD_GAME) + "%n", args);
    }

    private static void removeNumber() {
        if (isNull(board)){
            System.out.println("O jogo ainda nao foi iniciado");
            return;
        }

        System.out.println("Informe a coluna em que o numero sera removido:");
        var col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha em que o numero sera removido:");
        var row = runUntilGetValidNumber(0, 8);

        if (!board.clearValue(col, row)){
            System.out.printf("A posição [%s,%s] tem um valor fixo\n", col, row);
        }
    }

    private static void inputNumber() {
        if (isNull(board)){
            System.out.println("O jogo ainda nao foi iniciado");
            return;
        }

        System.out.println("Informe a coluna em que o numero sera inserido:");
        var col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha em que o numero sera inserido:");
        var row = runUntilGetValidNumber(0, 8);
        System.out.printf("informe um numero de 0 a 9 que irá entrar na posição [%s,%s]\n", col, row);
        var value = runUntilGetValidNumber(0, 9);

        if (!board.changeValue(col, row, value)){
            System.out.printf("A psosição [%s,%s] tem um valor fixo\n", col, row);
        }
    }

    private static void startGame(Map<String, String> positions) {
        if (nonNull(board)){
            System.out.println("O jogo ja foi iniciado");
            return;
        }

        List<List<Space>> spaces = new ArrayList<>();
        for (int i = 0; i < BOARD_LIMIT; i++) {
            spaces.add(new ArrayList<>());
            for (int j = 0; j < BOARD_LIMIT; j++) {
                var positionConfig = positions.get("%s,%s".formatted(i,j));
                if (positionConfig == null){
                    throw new IllegalArgumentException("A posição " + i + "," + j + " está vazia");
                }
                var expected = Integer.parseInt(positionConfig.split(",")[0]);
                var fixed = Boolean.parseBoolean(positionConfig.split(",")[1]);
                var currentSpace = new Space(expected, fixed);
                spaces.get(i).add(currentSpace);
            }
        }

        board = new Board(spaces);
        System.out.println("O jogo esta pronto para começar");
    }

    private static int runUntilGetValidNumber(final int min, final int max){
        var current = scanner.nextInt();
        while (current < min || current > max){
            System.out.printf("Inform um numero entro %s e %s\n", min, max);
            current = scanner.nextInt();
        }
        return current;
    }
}
