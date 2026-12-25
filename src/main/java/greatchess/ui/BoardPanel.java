package greatchess.ui;

import greatchess.game.Move;
import greatchess.model.Board;
import greatchess.model.Square;
import greatchess.model.piece.Piece;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Доска 10x10: клетки, координаты, фигуры и подсветка. Панель ничего не знает о правилах -
 * ей только сообщают, что показывать, а о щелчке по клетке она сообщает слушателю.
 */
final class BoardPanel extends JPanel {

    /** Поля с буквами и цифрами вокруг доски, в долях клетки. */
    private static final double MARGIN = 0.45;
    private static final int DEFAULT_SQUARE = 56;

    private Board position = new Board();
    private boolean flipped;
    private Square selected;
    private Set<Square> targets = Set.of();
    private Move lastMove;
    private Move hint;
    private Square checkedKing;
    private Consumer<Square> squareListener = square -> { };

    BoardPanel() {
        setOpaque(true);
        setBackground(Palette.FRAME);
        setToolTipText("");
        int side = (int) (DEFAULT_SQUARE * (Square.SIZE + 2 * MARGIN));
        setPreferredSize(new Dimension(side, side));
        setMinimumSize(new Dimension(side / 2, side / 2));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Square square = squareAt(e.getPoint());
                if (square != null) {
                    squareListener.accept(square);
                }
            }
        });
    }

    void setSquareListener(Consumer<Square> listener) {
        squareListener = listener;
    }

    void setPosition(Board board) {
        position = board;
        repaint();
    }

    Board position() {
        return position;
    }

    /** Перевернуть доску: чёрные снизу. */
    void setFlipped(boolean flipped) {
        this.flipped = flipped;
        repaint();
    }

    boolean isFlipped() {
        return flipped;
    }

    void setSelected(Square square) {
        selected = square;
        repaint();
    }

    Square selected() {
        return selected;
    }

    void setTargets(Set<Square> squares) {
        targets = Set.copyOf(squares);
        repaint();
    }

    Set<Square> targets() {
        return targets;
    }

    void setLastMove(Move move) {
        lastMove = move;
        repaint();
    }

    void setHint(Move move) {
        hint = move;
        repaint();
    }

    void setCheckedKing(Square square) {
        checkedKing = square;
        repaint();
    }

    // ---- геометрия ----------------------------------------------------------------------

    /** Сторона клетки в пикселях при текущем размере панели. */
    int squareSize() {
        double cells = Square.SIZE + 2 * MARGIN;
        return (int) Math.max(8, Math.min(getWidth(), getHeight()) / cells);
    }

    private int originX() {
        return (getWidth() - squareSize() * Square.SIZE) / 2;
    }

    private int originY() {
        return (getHeight() - squareSize() * Square.SIZE) / 2;
    }

    /** Левый верхний угол клетки в пикселях. */
    Point cornerOf(Square square) {
        int size = squareSize();
        int column = flipped ? Square.SIZE - 1 - square.file() : square.file();
        int row = flipped ? square.rank() : Square.SIZE - 1 - square.rank();
        return new Point(originX() + column * size, originY() + row * size);
    }

    /**
     * Клетка под точкой панели.
     *
     * @param point точка в координатах панели
     * @return клетка или {@code null}, если точка вне доски
     */
    Square squareAt(Point point) {
        int size = squareSize();
        int column = Math.floorDiv(point.x - originX(), size);
        int row = Math.floorDiv(point.y - originY(), size);
        if (column < 0 || column >= Square.SIZE || row < 0 || row >= Square.SIZE) {
            return null;
        }
        int file = flipped ? Square.SIZE - 1 - column : column;
        int rank = flipped ? row : Square.SIZE - 1 - row;
        return Square.of(file, rank);
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        Square square = squareAt(event.getPoint());
        if (square == null) {
            return null;
        }
        Piece piece = position.get(square);
        if (piece == null) {
            return square.toString();
        }
        return Text.capitalized(piece.type()) + " (" + Text.name(piece.color()) + "), " + square;
    }

    // ---- рисование ----------------------------------------------------------------------

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int size = squareSize();
            for (Square square : Square.all()) {
                paintSquare(g, square, size);
            }
            paintCoordinates(g, size);
            for (Square square : Square.all()) {
                Piece piece = position.get(square);
                if (piece != null) {
                    Point corner = cornerOf(square);
                    PieceImages.paint(g, piece, corner.x, corner.y, size);
                }
            }
            paintTargets(g, size);
        } finally {
            g.dispose();
        }
    }

    private void paintSquare(Graphics2D g, Square square, int size) {
        Point corner = cornerOf(square);
        g.setColor(square.isLight() ? Palette.LIGHT_SQUARE : Palette.DARK_SQUARE);
        g.fillRect(corner.x, corner.y, size, size);
        if (lastMove != null && (square.equals(lastMove.from()) || square.equals(lastMove.to()))) {
            g.setColor(Palette.LAST_MOVE);
            g.fillRect(corner.x, corner.y, size, size);
        }
        if (hint != null && (square.equals(hint.from()) || square.equals(hint.to()))) {
            g.setColor(Palette.HINT);
            g.fillRect(corner.x, corner.y, size, size);
        }
        if (square.equals(selected)) {
            g.setColor(Palette.SELECTED);
            g.fillRect(corner.x, corner.y, size, size);
        }
        if (square.equals(checkedKing)) {
            g.setColor(Palette.CHECK);
            g.fillOval(corner.x + size / 10, corner.y + size / 10, size * 8 / 10, size * 8 / 10);
        }
    }

    private void paintTargets(Graphics2D g, int size) {
        g.setColor(Palette.TARGET);
        for (Square square : targets) {
            Point corner = cornerOf(square);
            if (position.get(square) == null) {
                int d = size / 3;
                g.fillOval(corner.x + (size - d) / 2, corner.y + (size - d) / 2, d, d);
            } else {
                // взятие: кольцо вокруг фигуры
                g.setStroke(new java.awt.BasicStroke(Math.max(2f, size / 12f)));
                int inset = size / 12;
                g.drawOval(corner.x + inset, corner.y + inset, size - 2 * inset, size - 2 * inset);
            }
        }
    }

    private void paintCoordinates(Graphics2D g, int size) {
        g.setColor(Palette.COORDINATES);
        g.setFont(getFont().deriveFont(Font.BOLD, Math.max(9f, size * 0.28f)));
        FontMetrics metrics = g.getFontMetrics();
        int left = originX();
        int top = originY();
        int boardSide = size * Square.SIZE;
        for (int i = 0; i < Square.SIZE; i++) {
            Square square = Square.of(i, i);
            Point corner = cornerOf(square);
            String file = String.valueOf((char) ('a' + i));
            int fileX = corner.x + (size - metrics.stringWidth(file)) / 2;
            g.drawString(file, fileX, top + boardSide + metrics.getAscent() + size / 10);
            g.drawString(file, fileX, top - size / 10);
            String rank = String.valueOf(i + 1);
            int rankY = corner.y + (size + metrics.getAscent()) / 2 - 2;
            g.drawString(rank, left - metrics.stringWidth(rank) - size / 8, rankY);
            g.drawString(rank, left + boardSide + size / 8, rankY);
        }
    }
}
