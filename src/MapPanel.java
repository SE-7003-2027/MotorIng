package src;

import src.World.World;
import src.Physical.Physical;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.AlphaComposite;
import java.awt.RenderingHints;
import java.awt.Dimension;

/**
 * Swing panel responsible for rendering the game world
 * and displaying interface messages over the map.
 *
 * @version 0.2
 */
public class MapPanel extends JPanel {

    private World world;
    private String message;

    /** Visual settings a game may change. */
    public record MapStyle(int tileSize, Color tileColor, Color messageColor) {
        public static final MapStyle DEFAULT =
                new MapStyle(64, Color.WHITE, new Color(100, 255, 140));

        public MapStyle {
            if (tileSize <= 0 || tileColor == null || messageColor == null) {
                throw new IllegalArgumentException("Invalid map style");
            }
        }
    }

    private final MapStyle style;

    private static final Font MESSAGE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 36);
    private static final Color MESSAGE_BOX_COLOR = Color.BLACK;
    private static final float MESSAGE_BOX_OPACITY = 0.85f;
    private static final int MESSAGE_PADDING = 32;
    private static final int MESSAGE_MARGIN = 20;
    private static final int MESSAGE_CORNER_DIAMETER = 24;

    /**
     * Creates a panel associated with a world.
     *
     * @param world world to render
     */
    public MapPanel(World world) {
        this(world, MapStyle.DEFAULT);
    }

    /**
     * Creates a panel with a custom style.
     *
     * @param world world to render
     * @param style visual settings
     */
    public MapPanel(World world, MapStyle style) {
        this.style = style;
        this.world = world;
        this.message = null;

        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(
                world.getMap().getWidth() * style.tileSize(),
                world.getMap().getHeight() * style.tileSize()
        ));
        setFocusable(true);
    }

    /**
     * Changes the world rendered by this panel.
     *
     * @param world new world
     */
    public void setWorld(World world) {
        this.world = world;
        revalidate();
        repaint();
    }

    /**
     * Returns the world rendered by this panel.
     *
     * @return current world
     */
    public World getWorld() {
        return world;
    }

    /**
     * Changes the message displayed over the map.
     *
     * @param message message to display, or null to hide it
     */
    public void setMessage(String message) {
        this.message = message;
        repaint();
    }

    /**
     * Returns the current interface message.
     *
     * @return current message, or null if no message is displayed
     */
    public String getMessage() {
        return message;
    }

    /**
     * Renders the map, physical objects, and optional message overlay.
     *
     * @param g graphics context used for rendering
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (world == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();

        try {
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            char[][] map = world.getMap().getTiles();

            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, style.tileSize() / 2));
            FontMetrics metrics = g2.getFontMetrics();

            // Draw the static map.
            for (int y = 0; y < map.length; y++) {
                for (int x = 0; x < map[y].length; x++) {
                    drawCharacter(
                            g2,
                            map[y][x],
                            x,
                            y,
                            metrics
                    );
                }
            }

            // Draw physical objects over the map.
            for (Physical physical : world.getPhysicals()) {
                drawCharacter(
                        g2,
                        physical.getSprite(),
                        physical.getX(),
                        physical.getY(),
                        metrics
                );
            }

            // Draw the interface message above everything else.
            if (message != null && !message.isBlank()) {
                drawMessage(g2, message);
            }
        } finally {
            g2.dispose();
        }
    }

    /**
     * Draws a character centered inside a map tile.
     *
     * @param g graphics context
     * @param character character to draw
     * @param x horizontal tile coordinate
     * @param y vertical tile coordinate
     * @param metrics font metrics used for alignment
     */
    private void drawCharacter(
            Graphics2D g,
            char character,
            int x,
            int y,
            FontMetrics metrics) {

        int pixelX = x * style.tileSize()
                + (style.tileSize() - metrics.charWidth(character)) / 2;
        int pixelY = y * style.tileSize()
                + (style.tileSize() - metrics.getHeight()) / 2
                + metrics.getAscent();

        g.setColor(style.tileColor());
        g.drawString(String.valueOf(character), pixelX, pixelY);
    }

    /**
     * Draws a centered message over a translucent dark background.
     *
     * @param g graphics context
     * @param text message to display
     */
    private void drawMessage(Graphics2D g, String text) {
        Font previousFont = g.getFont();

        g.setFont(MESSAGE_FONT);
        FontMetrics metrics = g.getFontMetrics();

        int boxWidth = Math.min(
                getWidth() - MESSAGE_MARGIN * 2,
                metrics.stringWidth(text) + MESSAGE_PADDING * 2
        );
        int boxHeight = metrics.getHeight() + MESSAGE_PADDING;

        int boxX = (getWidth() - boxWidth) / 2;
        int boxY = (getHeight() - boxHeight) / 2;

        // Translucent background.
        g.setComposite(
                AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER,
                        MESSAGE_BOX_OPACITY
                )
        );
        g.setColor(MESSAGE_BOX_COLOR);
        g.fillRoundRect(boxX, boxY, boxWidth, boxHeight,
                MESSAGE_CORNER_DIAMETER, MESSAGE_CORNER_DIAMETER);

        // Message text.
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(style.messageColor());

        int textX = (getWidth() - metrics.stringWidth(text)) / 2;
        int textY = boxY + (boxHeight - metrics.getHeight()) / 2
                + metrics.getAscent();

        g.drawString(text, textX, textY);
        g.setFont(previousFont);
    }
}