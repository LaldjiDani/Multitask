package multitask2.view.screens;

import java.awt.Graphics2D;
import java.awt.Rectangle;

import multitask2.model.Model;


public interface ScreenView {

    
    void render(Graphics2D graphics, Model model, int width, int height);
    
    /**
     * Dessine un texte horizontalement centré dans un rectangle, à mi-hauteur de
     * celui-ci.
     *
     * @param graphics surface graphique utilisée pour le dessin
     * @param text     texte à afficher
     * @param bounds   rectangle dans lequel centrer le texte
     */
    static void centerText(Graphics2D graphics, String text, Rectangle bounds) {
      var fm = graphics.getFontMetrics();
      var x = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
      var y = bounds.y + bounds.height / 2;
      graphics.drawString(text, x, y);
    }
  }

