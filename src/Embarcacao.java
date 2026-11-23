import java.util.ArrayList;
import java.util.List;

/**
 * Representa UMA embarcação do tabuleiro.
 * Cada navio é um objeto próprio, com a sua "barra de acertos".
 * Por isso dois destroieres, por exemplo, nunca compartilham vida:
 * cada um afunda quando os SEUS acertos chegam ao tamanho dele.
 */
public class Embarcacao {

    // ---------- Dados fixos (definidos na criação) ----------
    private final String nome;           // "Submarino", "Cruzador"...
    private final int tamanho;           // casas ocupadas = vida total
    private final String arquivoImagem;  // imagem usada quando o navio afunda

    // ---------- Dados que mudam durante o jogo ----------
    private int acertos = 0;             // partes já atingidas
    private boolean horizontal = true;   // direção sorteada no posicionamento
    private final List<int[]> posicoes = new ArrayList<>(); // casas ocupadas: {linha, coluna}

    public Embarcacao(String nome, int tamanho, String arquivoImagem) {
        this.nome = nome;
        this.tamanho = tamanho;
        this.arquivoImagem = arquivoImagem;
    }

    // ---------- Ações ----------

    /** Guarda uma casa ocupada por este navio (chamado pelo Tabuleiro ao posicioná-lo). */
    public void adicionarPosicao(int linha, int coluna) {
        posicoes.add(new int[] { linha, coluna });
    }

    /** Registra um acerto nesta embarcação. */
    public void acertar() {
        acertos++;
    }

    /** O navio afunda quando todas as suas partes foram atingidas. */
    public boolean estaAfundada() {
        return acertos >= tamanho;
    }

    // ---------- Getters e setters ----------
    public String getNome() { return nome; }
    public int getTamanho() { return tamanho; }
    public int getAcertos() { return acertos; }
    public String getArquivoImagem() { return arquivoImagem; }
    public List<int[]> getPosicoes() { return posicoes; }
    public boolean isHorizontal() { return horizontal; }
    public void setHorizontal(boolean horizontal) { this.horizontal = horizontal; }
}
