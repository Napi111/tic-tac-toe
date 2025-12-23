package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

public class TicTacToe extends JComponent {

    public enum Cell { EMPTY, X, O }

    private Cell[][] field;
    private boolean isXturn;
    private boolean gameActive;

    public TicTacToe() {
        field = new Cell[3][3];
        initGame();

        setPreferredSize(new Dimension(400, 400));
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!gameActive) return;
                if (SwingUtilities.isLeftMouseButton(e)) {
                    handleMouseClick(e);
                }
            }
        });
    }

    private void initGame() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                field[i][j] = Cell.EMPTY;
            }
        }
        isXturn = true;
        gameActive = true;
    }

    private void handleMouseClick(MouseEvent e) {
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        int i = Math.min(2, (int) (e.getX() * 3.0 / width));
        int j = Math.min(2, (int) (e.getY() * 3.0 / height));

        if (field[i][j] == Cell.EMPTY) {
            field[i][j] = isXturn ? Cell.X : Cell.O;
            isXturn = !isXturn;
            repaint();

            GameResult result = checkGameState();
            if (result != GameResult.NONE) {
                gameActive = false;
                showResultDialog(result);
                // После закрытия диалога — новая игра
                SwingUtilities.invokeLater(() -> {
                    initGame();
                    repaint();
                });
            }
        }
    }

    private GameResult checkGameState() {
        // Проверка строк и столбцов
        for (int i = 0; i < 3; i++) {
            // Строка i
            if (field[i][0] != Cell.EMPTY && field[i][0] == field[i][1] && field[i][1] == field[i][2]) {
                return field[i][0] == Cell.X ? GameResult.X_WIN : GameResult.O_WIN;
            }
            // Столбец i
            if (field[0][i] != Cell.EMPTY && field[0][i] == field[1][i] && field[1][i] == field[2][i]) {
                return field[0][i] == Cell.X ? GameResult.X_WIN : GameResult.O_WIN;
            }
        }

        // Главная диагональ
        if (field[0][0] != Cell.EMPTY && field[0][0] == field[1][1] && field[1][1] == field[2][2]) {
            return field[0][0] == Cell.X ? GameResult.X_WIN : GameResult.O_WIN;
        }

        // Побочная диагональ
        if (field[0][2] != Cell.EMPTY && field[0][2] == field[1][1] && field[1][1] == field[2][0]) {
            return field[0][2] == Cell.X ? GameResult.X_WIN : GameResult.O_WIN;
        }

        // Проверка на ничью
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (field[i][j] == Cell.EMPTY) {
                    return GameResult.NONE; // ещё есть ходы
                }
            }
        }
        return GameResult.DRAW;
    }

    private void showResultDialog(GameResult result) {
        String title, message;
        switch (result) {
            case X_WIN:
                title = "Победа!";
                message = "Крестики победили!";
                break;
            case O_WIN:
                title = "Победа!";
                message = "Нолики победили!";
                break;
            case DRAW:
                title = "Ничья";
                message = "Доска заполнена — ничья!";
                break;
            default:
                return;
        }

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        // Настройки качества рендера
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        drawGrid(g2d);
        drawSymbols(g2d);
        drawTurnIndicator(g2d);

        g2d.dispose();
    }

    private void drawGrid(Graphics2D g2d) {
        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h); // делаем поле квадратом
        int offset = (w > h) ? (w - size) / 2 : 0;
        int topOffset = (h > w) ? (h - size) / 2 : 0;

        g2d.setColor(new Color(50, 50, 200));
        g2d.setStroke(new BasicStroke(4));

        int dw = size / 3;
        int dh = size / 3;

        // Вертикальные линии
        for (int i = 1; i < 3; i++) {
            int x = offset + i * dw;
            g2d.drawLine(x, topOffset, x, topOffset + size);
        }

        // Горизонтальные линии
        for (int i = 1; i < 3; i++) {
            int y = topOffset + i * dh;
            g2d.drawLine(offset, y, offset + size, y);
        }
    }

    private void drawSymbols(Graphics2D g2d) {
        int w = getWidth();
        int h = getHeight();
        int size = Math.min(w, h);
        int offset = (w > h) ? (w - size) / 2 : 0;
        int topOffset = (h > w) ? (h - size) / 2 : 0;

        int dw = size / 3;
        int dh = size / 3;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int x = offset + i * dw;
                int y = topOffset + j * dh;

                switch (field[i][j]) {
                    case X:
                        drawX(g2d, x, y, dw, dh);
                        break;
                    case O:
                        drawO(g2d, x, y, dw, dh);
                        break;
                }
            }
        }
    }

    private void drawX(Graphics2D g2d, int x, int y, int dw, int dh) {
        g2d.setColor(new Color(40, 40, 40));
        g2d.setStroke(new BasicStroke(6));

        int pad = Math.min(dw, dh) / 6;
        int x1 = x + pad;
        int y1 = y + pad;
        int x2 = x + dw - pad;
        int y2 = y + dh - pad;

        g2d.draw(new Line2D.Double(x1, y1, x2, y2));
        g2d.draw(new Line2D.Double(x1, y2, x2, y1));
    }

    private void drawO(Graphics2D g2d, int x, int y, int dw, int dh) {
        g2d.setColor(new Color(220, 60, 60));
        g2d.setStroke(new BasicStroke(6));

        int side = Math.min(dw, dh);
        int pad = side / 6;
        int size = side - 2 * pad;

        int cx = x + dw / 2;
        int cy = y + dh / 2;

        g2d.draw(new Ellipse2D.Double(cx - size / 2.0, cy - size / 2.0, size, size));
    }

    private void drawTurnIndicator(Graphics2D g2d) {
        if (!gameActive) return;

        String turnText = isXturn ? "Ход: ✕" : "Ход: ○";
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 20));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(turnText);
        int x = (getWidth() - textWidth) / 2;
        int y = getHeight() - 10;

        g2d.setColor(Color.DARK_GRAY);
        g2d.drawString(turnText, x, y);
    }

    // Вложенный enum для результата игры
    private enum GameResult {
        NONE, X_WIN, O_WIN, DRAW
    }
}
