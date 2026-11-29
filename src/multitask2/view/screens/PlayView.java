package multitask2.view.screens;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.Model;
import multitask2.model.Slot;
import multitask2.view.Viewers;

/**
 * Vue responsable de l'affichage de l'écran de jeu actif.
 * <p>
 * Elle affiche le temps écoulé en haut de l'écran ainsi que la grille des
 * emplacements ({@link Slot}) contenant les différents mini-jeux actifs ou en
 * attente d'activation.
 */
public class PlayView implements ScreenView {

    /** Hauteur réservée à la zone supérieure de l'interface, en pixels. */
    private static final int HUD_HEIGHT = 50;
    /** Espacement utilisé entre les zones dessinées, en pixels. */
    private static final int PADDING = 10;
    /** Marge autour de la grille et de la zone d'informations, en pixels. */
    private static final int MARGIN = 70;

    /** Registre des vues spécialisées des mini-jeux. */
    private final Viewers viewers;

    /**
     * Crée une nouvelle vue pour l'écran de jeu actif.
     *
     * @param viewers le registre associant chaque mini-jeu à sa vue dédiée
     * @throws NullPointerException si {@code viewers} est {@code null}
     */
    public PlayView(Viewers viewers) {
        this.viewers = Objects.requireNonNull(viewers);
    }

    /**
     * Dessine l'interface de jeu complète : le temps écoulé et la grille des
     * mini-jeux.
     *
     * @param graphics surface graphique de l'image en cours
     * @param model    modèle fournissant le temps écoulé et la liste des slots
     * @param width    largeur de la zone d'affichage en pixels
     * @param height   hauteur de la zone d'affichage en pixels
     * @throws NullPointerException si {@code graphics} ou {@code model} est {@code null}
     */
    @Override
    public void render(Graphics2D graphics, Model model, int width, int height) {
        Objects.requireNonNull(graphics);
        Objects.requireNonNull(model);

        drawScore(graphics, model);
        var slots = model.slots();
        var n = slots.size();
        if (n > 0) {
            var cols = (int) Math.ceil(Math.sqrt(n));
            var rows = (int) Math.ceil((double) n / cols);
            var areaWidth = width - 2 * MARGIN - PADDING;
            var areaHeight = height - HUD_HEIGHT - 2 * MARGIN - PADDING;
            var cellWidth = areaWidth / cols;
            var cellHeight = areaHeight / rows;

            for (var i = 0; i < n; i++) {
                var col = i % cols;
                var row = i / cols;
                var x = PADDING + MARGIN + col * cellWidth;
                var y = HUD_HEIGHT + MARGIN + row * cellHeight;
                var bounds = new Rectangle(x, y, cellWidth - PADDING, cellHeight - PADDING);
                drawSlot(graphics, slots.get(i), model, bounds);
            }
        }
    }

    /**
     * Dessine le temps entier écoulé depuis le début de la partie dans la zone
     * supérieure.
     *
     * @param graphics surface graphique de l'image en cours
     * @param model    modèle fournissant le temps écoulé
     */
    private void drawScore(Graphics2D graphics, Model model) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 18f));
        String text = String.format("Temps : " + model.time() + " s");
        graphics.drawString(text, PADDING + MARGIN, 30 + MARGIN);
    }

    /**
     * Dessine la cellule d'un mini-jeu. Un jeu inactif affiche un compte à rebours
     * ; un jeu actif affiche un contour puis délègue son contenu à la vue
     * spécialisée correspondante.
     *
     * @param graphics surface graphique de l'image en cours
     * @param slot     emplacement contenant le mini-jeu et son état d'activation
     * @param model    modèle utilisé pour calculer le compte à rebours
     * @param bounds   rectangle de la cellule à dessiner
     */
    private void drawSlot(Graphics2D graphics, Slot slot, Model model, Rectangle bounds) {
        graphics.setColor(new Color(40, 42, 54));
        graphics.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);

        if (!slot.active()) {
            var remaining = Math.max(0, slot.activationTime() - model.time());
            graphics.setColor(Color.GRAY);
            graphics.setFont(graphics.getFont().deriveFont(Font.PLAIN, 14f));
            ScreenView.centerText(graphics, "Dans " + remaining + " s...", bounds);
            return;
        }

        graphics.setColor(new Color(90, 200, 120));
        graphics.setStroke(new BasicStroke(3));
        graphics.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);

        var inner = new Rectangle(bounds.x + 10, bounds.y + 26, bounds.width - 20, bounds.height - 52);
        viewers.view(slot.game()).render(graphics, inner);
    }
}