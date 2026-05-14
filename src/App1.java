import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Collections;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class App1 {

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

    // ── Paleta ─────────────────────────────────────────────────────────────────
    private static final Color BG = new Color(0xF5F5F0);
    private static final Color TEXT_DARK = new Color(0x2C2C2A);
    private static final Color TEXT_MUTED = new Color(0x888780);
    private static final Color SUCCESS_FG = new Color(0x3B6D11);
    private static final Color SUCCESS_BG = new Color(0xEAF3DE);
    private static final Color SUCCESS_BORDER = new Color(0x639922);
    private static final Color DANGER_FG = new Color(0xA32D2D);
    private static final Color CARD_HIDDEN_BG = new Color(0x3C3489);
    private static final Color CARD_HIDDEN_FG = new Color(0xCECBF6);
    private static final Color STATUS_BG = new Color(0xE8E7E2);
    private static final Color STATUS_BORDER = new Color(0xD3D1C7);

    private static final Color VERMELHO_BG = new Color(0xFAECE7);
    private static final Color VERMELHO_FG = new Color(0x993C1D);
    private static final Color VERMELHO_QUAD = new Color(0xD85A30);
    private static final Color VERMELHO_BORDER = new Color(0xD85A30);
    private static final Color VERDE_BG = new Color(0xEAF3DE);
    private static final Color VERDE_FG = new Color(0x0F6E56);
    private static final Color VERDE_QUAD = new Color(0x1D9E75);
    private static final Color VERDE_BORDER = new Color(0x639922);

    // ── Estado (lógica original preservada) ───────────────────────────────────
    private static ArrayList<Bloco> blocos = new ArrayList<>();
    private static int encontrado = 0;

    private static CartaPanel[] cartas;
    private static boolean[] revelado;
    private static boolean[] matched;
    private static int primeiroIdx = -1;
    private static boolean aguardando = false;
    private static int tentativas = 0;

    private static JLabel labelPares;
    private static JLabel labelTentativas;
    private static JLabel labelStatus;
    private static JPanel winPanel;
    private static JLabel winSub;

    // ── Painel de carta customizado (sem HTML, sem emoji) ──────────────────────
    static class CartaPanel extends JPanel {
        private boolean virada = false;
        private boolean concluida = false;
        private Bloco bloco;

        CartaPanel() {
            setPreferredSize(new Dimension(155, 155));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setLayout(new BorderLayout());
        }

        void setBloco(Bloco b) {
            this.bloco = b;
            this.virada = false;
            this.concluida = false;
            repaint();
        }

        void revelar() {
            virada = true;
            repaint();
        }

        void esconder() {
            virada = false;
            repaint();
        }

        void concluir() {
            concluida = true;
            repaint();
        }

        boolean isAtiva() {
            return !virada && !concluida;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            FontMetrics fm;

            if (!virada && !concluida) {
                // ── Carta fechada ──
                g2.setColor(CARD_HIDDEN_BG);
                g2.fillRoundRect(0, 0, w, h, 16, 16);

                // ID da carta no centro
                g2.setColor(CARD_HIDDEN_FG);
                g2.setFont(new Font("SansSerif", Font.BOLD, 32));
                fm = g2.getFontMetrics();
                String txt = String.valueOf(bloco.id);
                g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, h / 2 + fm.getAscent() / 2 - 4);

            } else {
                // ── Carta revelada ──
                Color bg, fg, quadColor, border;
                String labelCor, labelNum;
                if ("vermelho".equals(bloco.cor)) {
                    bg = VERMELHO_BG;
                    fg = VERMELHO_FG;
                    quadColor = VERMELHO_QUAD;
                    border = VERMELHO_BORDER;
                    labelCor = "Vermelho";
                } else {
                    bg = VERDE_BG;
                    fg = VERDE_FG;
                    quadColor = VERDE_QUAD;
                    border = VERDE_BORDER;
                    labelCor = "Verde";
                }
                labelNum = String.valueOf(bloco.numero);

                // Fundo
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, w, h, 16, 16);

                // Borda
                g2.setColor(border);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, w - 2, h - 2, 16, 16);

                // Quadrado colorido sólido
                int qSize = 52;
                int qx = (w - qSize) / 2;
                int qy = 22;
                g2.setColor(quadColor);
                g2.fillRoundRect(qx, qy, qSize, qSize, 8, 8);

                // Número
                g2.setColor(fg);
                g2.setFont(new Font("SansSerif", Font.BOLD, 26));
                fm = g2.getFontMetrics();
                g2.drawString(labelNum, (w - fm.stringWidth(labelNum)) / 2, qy + qSize + 30);

                // Nome da cor
                g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
                fm = g2.getFontMetrics();
                g2.drawString(labelCor, (w - fm.stringWidth(labelCor)) / 2, qy + qSize + 50);
            }
        }
    }

    // ── Entrada ────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(App1::criarJanela);
    }

    // ── Janela ─────────────────────────────────────────────────────────────────
    private static void criarJanela() {
        JFrame frame = new JFrame("Jogo da Memória");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel titulo = new JLabel("Jogo da Memória");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(TEXT_DARK);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Encontre os pares de blocos com mesma cor e número");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 6));
        statusBar.setBackground(STATUS_BG);
        statusBar.setBorder(new CompoundBorder(
                new LineBorder(STATUS_BORDER, 1, true),
                new EmptyBorder(2, 16, 2, 16)));
        statusBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        labelPares = makeStatusLabel("Pares: 0 / 2");
        labelTentativas = makeStatusLabel("Tentativas: 0");
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setPreferredSize(new Dimension(1, 16));
        sep.setForeground(STATUS_BORDER);
        statusBar.add(labelPares);
        statusBar.add(sep);
        statusBar.add(labelTentativas);

        // Tabuleiro 2x2
        JPanel board = new JPanel(new GridLayout(2, 2, 12, 12));
        board.setBackground(BG);
        board.setMaximumSize(new Dimension(350, 350));
        board.setPreferredSize(new Dimension(350, 350));
        board.setAlignmentX(Component.CENTER_ALIGNMENT);

        cartas = new CartaPanel[4];
        revelado = new boolean[4];
        matched = new boolean[4];

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            CartaPanel carta = new CartaPanel();
            carta.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mousePressed(java.awt.event.MouseEvent e) {
                    onCardClick(idx);
                }
            });
            cartas[i] = carta;
            board.add(carta);
        }

        // Feedback
        labelStatus = new JLabel(" ");
        labelStatus.setFont(new Font("SansSerif", Font.PLAIN, 13));
        labelStatus.setForeground(TEXT_MUTED);
        labelStatus.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Painel de vitória
        winPanel = new JPanel();
        winPanel.setLayout(new BoxLayout(winPanel, BoxLayout.Y_AXIS));
        winPanel.setBackground(SUCCESS_BG);
        winPanel.setBorder(new CompoundBorder(
                new LineBorder(SUCCESS_BORDER, 1, true),
                new EmptyBorder(16, 24, 16, 24)));
        winPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        winPanel.setVisible(false);

        JLabel winTitulo = new JLabel("Parabéns! Você venceu!");
        winTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        winTitulo.setForeground(SUCCESS_FG);
        winTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        winSub = new JLabel(" ");
        winSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        winSub.setForeground(SUCCESS_FG);
        winSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnReiniciar = new JButton("Jogar novamente");
        btnReiniciar.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnReiniciar.setFocusPainted(false);
        btnReiniciar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnReiniciar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnReiniciar.addActionListener(e -> iniciarJogo());

        winPanel.add(winTitulo);
        winPanel.add(Box.createVerticalStrut(4));
        winPanel.add(winSub);
        winPanel.add(Box.createVerticalStrut(12));
        winPanel.add(btnReiniciar);

        root.add(titulo);
        root.add(Box.createVerticalStrut(4));
        root.add(sub);
        root.add(Box.createVerticalStrut(16));
        root.add(statusBar);
        root.add(Box.createVerticalStrut(16));
        root.add(board);
        root.add(Box.createVerticalStrut(10));
        root.add(labelStatus);
        root.add(Box.createVerticalStrut(10));
        root.add(winPanel);

        frame.add(root);
        frame.pack();
        frame.setMinimumSize(new Dimension(430, 540));
        frame.setLocationRelativeTo(null);

        iniciarJogo();
        frame.setVisible(true);
    }

    // ── Iniciar / reiniciar ────────────────────────────────────────────────────
    private static void iniciarJogo() {
        blocos.clear();
        Collections.addAll(blocos,
                new Bloco(1, 1, "vermelho"),
                new Bloco(2, 2, "verde"),
                new Bloco(3, 1, "vermelho"),
                new Bloco(4, 2, "verde"));
        Collections.shuffle(blocos);

        encontrado = 0;
        tentativas = 0;
        primeiroIdx = -1;
        aguardando = false;

        for (int i = 0; i < 4; i++) {
            revelado[i] = false;
            matched[i] = false;
            cartas[i].setBloco(blocos.get(i));
        }

        atualizarStatus();
        setStatus(" ", TEXT_MUTED);
        winPanel.setVisible(false);
    }

    // ── Clique na carta ────────────────────────────────────────────────────────
    private static void onCardClick(int idx) {
        if (aguardando || !cartas[idx].isAtiva())
            return;

        revelado[idx] = true;
        cartas[idx].revelar();

        if (primeiroIdx == -1) {
            primeiroIdx = idx;
            return;
        }

        int numero1 = primeiroIdx;
        int numero2 = idx;
        tentativas++;
        aguardando = true;

        if (blocos.get(numero1).cor == blocos.get(numero2).cor) {
            encontrado += 1;
            matched[numero1] = true;
            matched[numero2] = true;
            cartas[numero1].concluir();
            cartas[numero2].concluir();
            atualizarStatus();
            setStatus("Blocos iguais!", SUCCESS_FG);
            primeiroIdx = -1;
            aguardando = false;
            if (encontrado >= 2)
                mostrarVitoria();
        } else {
            setStatus("Blocos diferentes!", DANGER_FG);
            atualizarStatus();
            final int idx1 = numero1, idx2 = numero2;
            Timer timer = new Timer(900, e -> {
                revelado[idx1] = false;
                revelado[idx2] = false;
                cartas[idx1].esconder();
                cartas[idx2].esconder();
                primeiroIdx = -1;
                aguardando = false;
                setStatus(" ", TEXT_MUTED);
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    // ── Vitória ────────────────────────────────────────────────────────────────
    private static void mostrarVitoria() {
        winSub.setText("Você encontrou todos os pares em " + tentativas
                + (tentativas == 1 ? " tentativa!" : " tentativas!"));
        winPanel.setVisible(true);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────
    private static void atualizarStatus() {
        labelPares.setText("Pares: " + encontrado + " / 2");
        labelTentativas.setText("Tentativas: " + tentativas);
    }

    private static void setStatus(String msg, Color cor) {
        labelStatus.setText(msg);
        labelStatus.setForeground(cor);
    }

    private static JLabel makeStatusLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }
}