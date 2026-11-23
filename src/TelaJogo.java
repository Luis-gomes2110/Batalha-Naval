import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Parte "visual" do jogo: janela com o título, a grade de botões (uma imagem por casa)
 * e o placar de tiros.
 *
 * O que acontece a cada clique (método clicou):
 *   1. o Tabuleiro processa o tiro (água ou acerto);
 *   2. a casa troca de imagem;
 *   3. o placar é atualizado e uma mensagem é exibida;
 *   4. verifica se o jogador ganhou ou perdeu.
 */
public class TelaJogo extends JFrame {

    // ---------- Constantes de aparência ----------
    private static final Color COR_FUNDO = new Color(45, 100, 150);
    private static final Color COR_BORDA = new Color(8, 30, 60);
    private static final Color COR_AGUA_ATRAS_DO_NAVIO = new Color(160, 215, 245);
    private static final int LADO_TABULEIRO = 480; // pixels; cada casa = 480 / n

    // ---------- Dados do jogo ----------
    private final Tabuleiro tabuleiro;
    private final int celula;                // lado de cada casa em pixels (6x6 -> 80 | 8x8 -> 60)

    // ---------- Componentes da tela ----------
    private final JButton[][] botoes;        // um botão por casa
    private final JLabel lblTiros = new JLabel();
    private final JLabel lblNavios = new JLabel();

    // ---------- Imagens das casas ----------
    private final ImageIcon iconeOculto;     // casa ainda não clicada
    private final ImageIcon iconeAgua;       // tiro na água
    private final ImageIcon iconeAcerto;     // tiro que acertou um navio (explosão)

    // =====================================================================
    //  Montagem da janela
    // =====================================================================

    public TelaJogo(String nivel, Tabuleiro tabuleiro) {
        super("Batalha Naval - Nível " + nivel);
        this.tabuleiro = tabuleiro;

        int n = tabuleiro.getTamanho();
        this.botoes = new JButton[n][n];
        this.celula = LADO_TABULEIRO / n;

        iconeOculto = carregar("oculto", false);
        iconeAgua = carregar("agua", true);      // pixel art: não suaviza
        iconeAcerto = carregar("acerto", false);

        // Painel principal: tudo empilhado na vertical
        JPanel raiz = new JPanel();
        raiz.setLayout(new BoxLayout(raiz, BoxLayout.Y_AXIS));
        raiz.setBackground(COR_FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        raiz.add(criarTitulo());
        raiz.add(Box.createVerticalStrut(20));
        raiz.add(criarGrade(n));
        raiz.add(Box.createVerticalStrut(15));
        configurarPlacar();
        raiz.add(lblTiros);
        raiz.add(lblNavios);

        atualizarPlacar();

        setContentPane(raiz);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null); // centraliza na tela
        setVisible(true);
    }

    private JLabel criarTitulo() {
        JLabel titulo = new JLabel("Batalha Naval");
        titulo.setFont(new Font("Arial", Font.BOLD, 38));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(LEFT_ALIGNMENT);
        return titulo;
    }

    /** Cria a grade n x n de botões; cada um começa com a imagem de "casa escondida". */
    private JPanel criarGrade(int n) {
        JPanel grade = new JPanel(new GridLayout(n, n));
        Dimension tamanhoGrade = new Dimension(celula * n, celula * n);
        grade.setPreferredSize(tamanhoGrade);
        grade.setMaximumSize(tamanhoGrade);
        grade.setAlignmentX(LEFT_ALIGNMENT);

        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                JButton b = new JButton(iconeOculto);
                b.setDisabledIcon(iconeOculto); // não fica cinza quando desabilitado
                b.setMargin(new Insets(0, 0, 0, 0));
                b.setBorder(BorderFactory.createLineBorder(COR_BORDA));
                b.setFocusPainted(false);

                // Guarda a posição deste botão para o clique saber qual casa foi escolhida
                final int linha = l, coluna = c;
                b.addActionListener(e -> clicou(linha, coluna));

                botoes[l][c] = b;
                grade.add(b);
            }
        }
        return grade;
    }

    private void configurarPlacar() {
        lblTiros.setFont(new Font("Arial", Font.BOLD, 34));
        lblTiros.setForeground(Color.WHITE);
        lblTiros.setAlignmentX(LEFT_ALIGNMENT);

        lblNavios.setFont(new Font("Arial", Font.PLAIN, 18));
        lblNavios.setForeground(Color.WHITE);
        lblNavios.setAlignmentX(LEFT_ALIGNMENT);
    }

    // =====================================================================
    //  Jogada
    // =====================================================================

    /** Chamado quando o jogador clica em uma casa. */
    private void clicou(int linha, int coluna) {
        if (tabuleiro.jaAtirou(linha, coluna)) {
            return; // casa repetida não gasta tiro
        }

        // 1. O tabuleiro processa o tiro: devolve o navio atingido ou null (água)
        Embarcacao e = tabuleiro.atirar(linha, coluna);
        JButton b = botoes[linha][coluna];
        b.setEnabled(false);

        // 2. Troca a imagem da casa e monta a mensagem
        String mensagem;
        if (e == null) {
            fixarIcone(b, iconeAgua);
            mensagem = "Tiro na água!";
        } else {
            fixarIcone(b, iconeAcerto);
            if (e.estaAfundada()) {
                mostrarNavio(e, false);
                mensagem = "Acertou e AFUNDOU o " + e.getNome() + "!";
            } else {
                mensagem = "Acertou o " + e.getNome() + "! ("
                        + e.getAcertos() + "/" + e.getTamanho() + ")";
            }
        }

        // 3. Atualiza o placar e avisa o jogador (a tela é redesenhada ANTES da mensagem,
        //    para a nova imagem já aparecer atrás da caixa de diálogo)
        atualizarPlacar();
        ((JComponent) getContentPane()).paintImmediately(0, 0, getWidth(), getHeight());
        JOptionPane.showMessageDialog(this, mensagem, "Resultado do tiro",
                JOptionPane.INFORMATION_MESSAGE);

        // 4. Verifica se o jogo acabou
        if (tabuleiro.ganhou()) {
            fimDeJogo("Parabéns, você VENCEU!\nTodas as embarcações foram afundadas.");
        } else if (tabuleiro.perdeu()) {
            revelarEmbarcacoesRestantes();
            fimDeJogo("Seus tiros acabaram. Você PERDEU!\nAinda restavam "
                    + tabuleiro.getEmbarcacoesRestantes() + " embarcação(ões).");
        }
    }

    /** Desabilita o tabuleiro, pergunta se quer jogar de novo e reinicia ou encerra. */
    private void fimDeJogo(String mensagem) {
        int n = tabuleiro.getTamanho();
        for (int l = 0; l < n; l++) {
            for (int c = 0; c < n; c++) {
                botoes[l][c].setEnabled(false);
            }
        }

        int opcao = JOptionPane.showConfirmDialog(this, mensagem + "\n\nDeseja jogar novamente?",
                "Fim de jogo", JOptionPane.YES_NO_OPTION);
        dispose(); // fecha esta janela
        if (opcao == JOptionPane.YES_OPTION) {
            Principal.novoJogo();
        } else {
            System.exit(0);
        }
    }

    private void atualizarPlacar() {
        lblTiros.setText("Tiros: " + tabuleiro.getTirosRestantes());
        lblNavios.setText("Embarcações restantes: " + tabuleiro.getEmbarcacoesRestantes());
    }

    // =====================================================================
    //  Imagens
    // =====================================================================

    /** Ao perder, mostra onde estavam os navios que não foram afundados. */
    private void revelarEmbarcacoesRestantes() {
        for (Embarcacao e : tabuleiro.getEmbarcacoes()) {
            if (!e.estaAfundada()) {
                mostrarNavio(e, true);
            }
        }
    }

    /**
     * Desenha o navio nas casas que ele ocupa.
     *
     * A imagem do navio (imagens/NOME.png) é uma faixa com uma fatia por casa:
     * a fatia 0 vai na primeira casa, a fatia 1 na segunda, e assim por diante.
     * Se o navio está na vertical, cada fatia é girada em 90 graus.
     *
     * @param soNaoAtingidas true = não mexe nas casas que já receberam tiro (usado ao perder)
     */
    private void mostrarNavio(Embarcacao e, boolean soNaoAtingidas) {
        BufferedImage faixa;
        try {
            faixa = ImageIO.read(new File("imagens/" + e.getArquivoImagem() + ".png"));
        } catch (Exception ex) {
            return; // sem imagem: mantém a explosão
        }
        int n = e.getTamanho();
        int larguraFatia = faixa.getWidth() / n;

        for (int i = 0; i < n; i++) {
            int[] pos = e.getPosicoes().get(i);
            if (soNaoAtingidas && tabuleiro.jaAtirou(pos[0], pos[1])) {
                continue;
            }
            BufferedImage fatia = faixa.getSubimage(i * larguraFatia, 0, larguraFatia, faixa.getHeight());
            fixarIcone(botoes[pos[0]][pos[1]], new ImageIcon(desenharCasaComNavio(fatia, e.isHorizontal())));
        }
    }

    /** Monta a imagem de uma casa: fundo de água + fatia do navio (girada se for vertical). */
    private BufferedImage desenharCasaComNavio(BufferedImage fatia, boolean horizontal) {
        BufferedImage casa = new BufferedImage(celula, celula, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = casa.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g.setColor(COR_AGUA_ATRAS_DO_NAVIO);
        g.fillRect(0, 0, celula, celula);

        if (horizontal) {
            g.drawImage(fatia, 0, 0, celula, celula, null);
        } else {
            g.translate(celula / 2.0, celula / 2.0); // gira em torno do centro da casa
            g.rotate(Math.PI / 2);
            g.drawImage(fatia, -celula / 2, -celula / 2, celula, celula, null);
        }
        g.dispose();
        return casa;
    }

    /** Define o ícone também para o estado "desabilitado" (senão o botão fica cinza). */
    private void fixarIcone(JButton b, ImageIcon icone) {
        b.setIcon(icone);
        b.setDisabledIcon(icone);
    }

    /**
     * Carrega imagens/NOME.png e ajusta para o tamanho da casa.
     *
     * @param pixelado true = mantém os pixels nítidos (pixel art); false = suaviza.
     *                 Se o arquivo não existir, usa um quadrado azul para o jogo não quebrar.
     */
    private ImageIcon carregar(String nome, boolean pixelado) {
        BufferedImage casa = new BufferedImage(celula, celula, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = casa.createGraphics();
        try {
            BufferedImage original = ImageIO.read(new File("imagens/" + nome + ".png"));
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, pixelado
                    ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
                    : RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(original, 0, 0, celula, celula, null);
        } catch (Exception ex) {
            System.err.println("Imagem não encontrada: imagens/" + nome + ".png");
            g.setColor(new Color(40, 110, 180));
            g.fillRect(0, 0, celula, celula);
        }
        g.dispose();
        return new ImageIcon(casa);
    }
}
