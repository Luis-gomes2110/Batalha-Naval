import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Ponto de entrada do programa.
 * Mostra a escolha de dificuldade (JOptionPane) e abre a tela do jogo.
 */
public class Principal {

    // Configuração de cada nível.
    // Quantidades na ordem: Submarino, Destroier, Cruzador, Encouraçado, Porta-aviões
    private static final int LADO_FACIL = 6;
    private static final int[] NAVIOS_FACIL = { 4, 2, 1, 1, 1 };
    private static final int TIROS_FACIL = 30;

    private static final int LADO_DIFICIL = 8;
    private static final int[] NAVIOS_DIFICIL = { 6, 2, 2, 2, 1 };
    private static final int TIROS_DIFICIL = 40;

    public static void main(String[] args) {
        // Swing deve ser iniciado na thread própria da interface gráfica
        SwingUtilities.invokeLater(Principal::novoJogo);
    }

    /** Pergunta a dificuldade e cria a tela do jogo (também usado ao "jogar novamente"). */
    public static void novoJogo() {
        String[] opcoes = { "Fácil (6x6)", "Difícil (8x8)", "Sair" };
        int escolha = JOptionPane.showOptionDialog(null,
                "Encontre todas as embarcações com o menor número de tiros!\n"
                + "Escolha a dificuldade:",
                "Batalha Naval",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opcoes, opcoes[0]);

        if (escolha == 0) {
            new TelaJogo("Fácil", new Tabuleiro(LADO_FACIL, NAVIOS_FACIL, TIROS_FACIL));
        } else if (escolha == 1) {
            new TelaJogo("Difícil", new Tabuleiro(LADO_DIFICIL, NAVIOS_DIFICIL, TIROS_DIFICIL));
        } else {
            System.exit(0); // "Sair" ou janela fechada
        }
    }
}
