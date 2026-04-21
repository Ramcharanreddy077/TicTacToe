import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class App extends JFrame implements ActionListener {
    private JButton[][] buttons = new JButton[3][3];
    private char player = 'X';
    private int moves = 0;
    private JLabel statusLabel;
    private JButton resetButton;

    // Colors for a modern dark theme
    private Color bgColor = new Color(30, 39, 46); // Very dark gray
    private Color boardColor = new Color(72, 84, 96); // Slate
    private Color xColor = new Color(11, 232, 129); // Modern Green for X
    private Color oColor = new Color(255, 94, 87); // Modern Red for O
    private Color textColor = new Color(210, 218, 226); // White-ish text

    public App() {
        setTitle("Tic Tac Toe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 650);
        setLayout(new BorderLayout());
        getContentPane().setBackground(bgColor);
        setMinimumSize(new Dimension(400, 500));

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(bgColor);
        titlePanel.setBorder(new EmptyBorder(25, 0, 15, 0));
        JLabel titleLabel = new JLabel("TIC TAC TOE");
        titleLabel.setForeground(textColor);
        titleLabel.setFont(new Font("Helvetica", Font.BOLD, 42)); // Modern sans font
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);

        // Board Panel Container
        JPanel boardPanelOuter = new JPanel(new BorderLayout());
        boardPanelOuter.setBackground(bgColor);
        boardPanelOuter.setBorder(new EmptyBorder(10, 30, 20, 30));

        // Actual Game Board grid
        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(3, 3, 8, 8)); // 8px gaps for sleek grid lines
        boardPanel.setBackground(boardColor); // Color of the grid lines
        boardPanel.setBorder(BorderFactory.createLineBorder(boardColor, 8));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                JButton btn = new JButton("");
                btn.setFont(new Font("Helvetica", Font.BOLD, 100)); // Large bold text
                btn.setBackground(bgColor);
                btn.setForeground(textColor);
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setOpaque(true);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Add hover effect
                btn.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (btn.getText().equals("") && btn.isEnabled()) {
                            btn.setBackground(new Color(42, 53, 62)); // Slightly lighter on hover
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (btn.getText().equals("") && btn.isEnabled()) {
                            btn.setBackground(bgColor);
                        }
                    }
                });

                btn.addActionListener(this);
                buttons[row][col] = btn;
                boardPanel.add(btn);
            }
        }
        boardPanelOuter.add(boardPanel, BorderLayout.CENTER);
        add(boardPanelOuter, BorderLayout.CENTER);

        // Status and Control Panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BorderLayout());
        controlPanel.setBackground(bgColor);
        controlPanel.setBorder(new EmptyBorder(10, 20, 30, 20));

        statusLabel = new JLabel("Player X's Turn");
        statusLabel.setForeground(xColor);
        statusLabel.setFont(new Font("Helvetica", Font.BOLD, 22));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        controlPanel.add(statusLabel, BorderLayout.CENTER);

        resetButton = new JButton("Restart Game");
        resetButton.setFont(new Font("Helvetica", Font.BOLD, 16));
        resetButton.setBackground(textColor);
        resetButton.setForeground(bgColor);
        resetButton.setFocusPainted(false);
        resetButton.setBorderPainted(false);
        resetButton.setOpaque(true);
        resetButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetButton.setPreferredSize(new Dimension(160, 45));
        
        // Hover effect for reset button
        resetButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                resetButton.setBackground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                resetButton.setBackground(textColor);
            }
        });

        resetButton.addActionListener(e -> resetBoard());
        
        JPanel resetPanel = new JPanel();
        resetPanel.setBackground(bgColor);
        resetPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        resetPanel.add(resetButton);
        controlPanel.add(resetPanel, BorderLayout.SOUTH);

        add(controlPanel, BorderLayout.SOUTH);
        
        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton clickedButton = (JButton) e.getSource();
        
        // If the button is already clicked (not empty), do nothing
        if (!clickedButton.getText().equals("")) {
            return;
        }

        // Set the piece
        clickedButton.setText(String.valueOf(player));
        if (player == 'X') {
            clickedButton.setForeground(xColor);
        } else {
            clickedButton.setForeground(oColor);
        }
        moves++;

        // Check for win or draw
        if (checkWin()) {
            statusLabel.setText("🎉 Player " + player + " Wins! 🎉");
            statusLabel.setForeground(new Color(255, 211, 42)); // Gold color
            disableAllButtons();
        } else if (moves == 9) {
            statusLabel.setText("It's a Draw! 🤝");
            statusLabel.setForeground(textColor);
        } else {
            // Switch player
            player = (player == 'X') ? 'O' : 'X';
            statusLabel.setText("Player " + player + "'s Turn");
            statusLabel.setForeground(player == 'X' ? xColor : oColor);
        }
    }

    private void disableAllButtons() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                buttons[row][col].setEnabled(false);
                // Reduce contrast slightly on disabled buttons
                if (buttons[row][col].getText().equals("")) {
                    buttons[row][col].setBackground(bgColor);
                }
            }
        }
    }

    private boolean checkWin() {
        // Horizontals and Verticals
        for (int i = 0; i < 3; i++) {
            if (checkLine(buttons[i][0], buttons[i][1], buttons[i][2])) return true;
            if (checkLine(buttons[0][i], buttons[1][i], buttons[2][i])) return true;
        }
        
        // Diagonals
        if (checkLine(buttons[0][0], buttons[1][1], buttons[2][2])) return true;
        if (checkLine(buttons[0][2], buttons[1][1], buttons[2][0])) return true;
        
        return false;
    }

    private boolean checkLine(JButton b1, JButton b2, JButton b3) {
        return !b1.getText().equals("") &&
               b1.getText().equals(b2.getText()) &&
               b2.getText().equals(b3.getText());
    }

    private void resetBoard() {
        player = 'X';
        moves = 0;
        statusLabel.setText("Player X's Turn");
        statusLabel.setForeground(xColor);
        
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                buttons[row][col].setText("");
                buttons[row][col].setEnabled(true);
                buttons[row][col].setBackground(bgColor);
            }
        }
    }

    public static void main(String[] args) {
        // Set cross-platform look and feel to ensure consistent rendering across OS
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new App());
    }
}
