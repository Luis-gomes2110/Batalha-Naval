import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Parte "lógica" do jogo (não tem nada de tela aqui).
 *
 * Responsabilidades:
 *  - guardar a matriz do tabuleiro;
 *  - sortear a posição de cada embarcação;
 *  - processar os tiros e controlar vitória e derrota.
 */
public class Tabuleiro {

    // Os tipos de navio, sempre nesta ordem (os vetores abaixo usam o mesmo índice):
    // 0 = Submarino, 1 = Destroier, 2 = Cruzador, 3 = Encouraçado, 4 = Porta-aviões
    private static final String[] NOMES = { "Submarino", "Destroier", "Cruzador", "Encouraçado", "Porta-aviões" };
    private static final int[] TAMANHOS = { 1, 2, 3, 4, 5 };
    private static final String[] IMAGENS = { "submarino", "destroier", "cruzador", "encouracado", "porta_avioes" };

    private final int tamanho;                 // lado da matriz (6 ou 8)
    private final Embarcacao[][] grade;        // cada casa guarda o navio que está nela (null = água)
    private final boolean[][] atirado;         // casas que já receberam tiro
    private final List<Embarcacao> embarcacoes = new ArrayList<>();
    private final Random sorteio = new Random();

    // Contadores que definem o fim do jogo
    private int tirosRestantes;                // chegou a 0 sem ganhar -> derrota
    private int partesRestantes;               // chegou a 0 -> vitória
    private int embarcacoesRestantes;          // só para mostrar no placar

    /**
     * @param tamanho     lado da matriz (6 ou 8)
     * @param quantidades quantos navios de cada tipo, na ordem de NOMES
     * @param tiros       total de tiros disponíveis
     */
    public Tabuleiro(int tamanho, int[] quantidades, int tiros) {
        this.tamanho = tamanho;
        this.tirosRestantes = tiros;
        this.grade = new Embarcacao[tamanho][tamanho];
        this.atirado = new boolean[tamanho][tamanho];

        criarEmbarcacoes(quantidades);
        posicionarTodas();
    }

    // =====================================================================
    //  Preparação do tabuleiro
    // =====================================================================

    /** Cria um objeto Embarcacao para cada navio (do maior para o menor, que é mais fácil de encaixar). */
    private void criarEmbarcacoes(int[] quantidades) {
        for (int tipo = NOMES.length - 1; tipo >= 0; tipo--) {
            for (int i = 0; i < quantidades[tipo]; i++) {
                embarcacoes.add(new Embarcacao(NOMES[tipo], TAMANHOS[tipo], IMAGENS[tipo]));
                partesRestantes += TAMANHOS[tipo];
            }
        }
        embarcacoesRestantes = embarcacoes.size();
    }

    /**
     * Posicionamento aleatório: para cada navio, sorteia linha, coluna e direção
     * e repete até encontrar um lugar onde ele caiba sem bater em outro navio.
     */
    private void posicionarTodas() {
        for (Embarcacao e : embarcacoes) {
            boolean colocou = false;
            while (!colocou) {
                int linha = sorteio.nextInt(tamanho);
                int coluna = sorteio.nextInt(tamanho);
                boolean horizontal = sorteio.nextBoolean();

                if (cabe(e.getTamanho(), linha, coluna, horizontal)) {
                    e.setHorizontal(horizontal);
                    for (int i = 0; i < e.getTamanho(); i++) {
                        // horizontal: anda nas colunas | vertical: anda nas linhas
                        int l = horizontal ? linha : linha + i;
                        int c = horizontal ? coluna + i : coluna;
                        grade[l][c] = e;
                        e.adicionarPosicao(l, c);
                    }
                    colocou = true;
                }
            }
        }
    }

    /** Verifica se o navio fica dentro do tabuleiro e se todas as casas estão livres. */
    private boolean cabe(int tam, int linha, int coluna, boolean horizontal) {
        for (int i = 0; i < tam; i++) {
            int l = horizontal ? linha : linha + i;
            int c = horizontal ? coluna + i : coluna;
            if (l >= tamanho || c >= tamanho || grade[l][c] != null) {
                return false;
            }
        }
        return true;
    }

    // =====================================================================
    //  Jogada
    // =====================================================================

    /**
     * Efetua um tiro: gasta um tiro e devolve a embarcação atingida,
     * ou null se o tiro caiu na água.
     */
    public Embarcacao atirar(int linha, int coluna) {
        atirado[linha][coluna] = true;
        tirosRestantes--;

        Embarcacao e = grade[linha][coluna];
        if (e != null) {
            e.acertar();
            partesRestantes--;
            if (e.estaAfundada()) {
                embarcacoesRestantes--;
            }
        }
        return e;
    }

    // =====================================================================
    //  Consultas (usadas pela tela)
    // =====================================================================
    public boolean jaAtirou(int linha, int coluna) { return atirado[linha][coluna]; }
    public boolean ganhou() { return partesRestantes == 0; }
    public boolean perdeu() { return tirosRestantes <= 0 && partesRestantes > 0; }

    public int getTamanho() { return tamanho; }
    public int getTirosRestantes() { return tirosRestantes; }
    public int getPartesRestantes() { return partesRestantes; }
    public int getEmbarcacoesRestantes() { return embarcacoesRestantes; }
    public List<Embarcacao> getEmbarcacoes() { return embarcacoes; }
}
