import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.*;
import javax.swing.event.*;
import java.awt.*;

public class Main extends JFrame {
    private final JTextField[][] cells = new JTextField[9][9];
    private final JComboBox<String> difficulty = new JComboBox<>(new String[] { "Fácil", "Médio", "Difícil" });
    private final JLabel status = new JLabel(), clock = new JLabel();
    private Board board;
    private int seconds, hints;
    private boolean updating, won;
    private final Timer timer = new Timer(1000, e -> {
        seconds++;
        clock.setText(String.format("%02d:%02d", seconds / 60, seconds % 60));
    });

    public Main() {
        super("Sudoku Java | Marques");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(root);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Dificuldade:"));
        top.add(difficulty);
        top.add(button("Novo jogo", () -> start(true)));
        top.add(clock);
        root.add(top, BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(3, 3, 3, 3));
        grid.setBackground(new Color(42, 58, 69));
        for (int br = 0; br < 3; br++)
            for (int bc = 0; bc < 3; bc++) {
                JPanel block = new JPanel(new GridLayout(3, 3, 1, 1));
                block.setBackground(Color.GRAY);
                for (int i = 0; i < 3; i++)
                    for (int j = 0; j < 3; j++) {
                        JTextField f = new JTextField();
                        cells[br * 3 + i][bc * 3 + j] = f;
                        f.setHorizontalAlignment(JTextField.CENTER);
                        f.setFont(new Font("SansSerif", Font.BOLD, 25));
                        f.setPreferredSize(new Dimension(53, 53));
                        f.setBorder(new EmptyBorder(2, 2, 2, 2));
                        ((AbstractDocument) f.getDocument()).setDocumentFilter(new DocumentFilter() {
                            public void replace(FilterBypass fb, int offset, int length, String text,
                                    AttributeSet attrs) throws BadLocationException {
                                String old = fb.getDocument().getText(0, fb.getDocument().getLength());
                                String next = old.substring(0, offset) + (text == null ? "" : text)
                                        + old.substring(offset + length);
                                if (next.matches("[1-9]?"))
                                    super.replace(fb, offset, length, text, attrs);
                            }

                            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
                                    throws BadLocationException {
                                replace(fb, offset, 0, text, attrs);
                            }
                        });
                        f.getDocument().addDocumentListener(new DocumentListener() {
                            public void insertUpdate(DocumentEvent e) {
                                refresh();
                            }

                            public void removeUpdate(DocumentEvent e) {
                                refresh();
                            }

                            public void changedUpdate(DocumentEvent e) {
                                refresh();
                            }
                        });
                        block.add(f);
                    }
                grid.add(block);
            }
        root.add(grid, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        JPanel actions = new JPanel();
        actions.add(button("Dica", this::hint));
        actions.add(button("Reiniciar", () -> start(false)));
        actions.add(button("Verificar", this::refresh));
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);
        start(true);
        pack();
        setLocationRelativeTo(null);
    }

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void start(boolean fresh) {
        updating = true;
        timer.stop();
        if (fresh)
            board = new Board(new int[] { 35, 45, 52 }[difficulty.getSelectedIndex()]);
        seconds = 0;
        hints = 3;
        won = false;
        clock.setText("00:00");
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                int n = board.initial(r, c);
                cells[r][c].setText(n == 0 ? "" : String.valueOf(n));
                cells[r][c].setEditable(n == 0);
            }
        updating = false;
        refresh();
        timer.start();
    }

    private int value(int r, int c) {
        String s = cells[r][c].getText();
        return s.isEmpty() ? 0 : Integer.parseInt(s);
    }

    private void refresh() {
        if (updating || board == null || won)
            return;
        int[][] a = new int[9][9];
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                a[r][c] = value(r, c);
        boolean complete = true;
        int errors = 0;
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                boolean fixed = board.initial(r, c) != 0;
                boolean wrong = a[r][c] != 0 && a[r][c] != board.answer(r, c);
                if (wrong)
                    errors++;
                if (a[r][c] == 0 || wrong)
                    complete = false;
                cells[r][c].setBackground(
                        wrong ? new Color(255, 210, 210) : fixed ? new Color(218, 228, 235) : Color.WHITE);
                cells[r][c].setForeground(fixed ? Color.BLACK : new Color(24, 83, 145));
            }
        status.setText("Dicas: " + hints + " | Erros: " + errors);
        if (complete) {
            won = true;
            timer.stop();
            status.setText("Parabéns! Sudoku concluído em " + clock.getText());
            SwingUtilities.invokeLater(() -> {
                for (JTextField[] row : cells)
                    for (JTextField f : row)
                        f.setEditable(false);
            });
        }
    }

    private void hint() {
        if (won || hints == 0)
            return;
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (value(r, c) != board.answer(r, c)) {
                    hints--;
                    updating = true;
                    cells[r][c].setText(String.valueOf(board.answer(r, c)));
                    updating = false;
                    refresh();
                    return;
                }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
