package multitask2.view.screens;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import multitask2.model.Model;

/**
 * Vue responsable de l'affichage du menu principal du jeu.
 * <p>
 * Elle affiche le titre du jeu (« MULTITASK ») ainsi que les différentes options
 * accessibles au clavier (lancer une partie, consulter l'aide ou quitter
 * l'application).
 */
public class MenuView implements ScreenView {

    /**
     * Crée une nouvelle vue pour le menu principal.
     */
    public MenuView() {
    }

    /**
     * Dessine le menu principal centré dans la fenêtre.
     *
     * @param graphics le contexte graphique utilisé pour le rendu
     * @param model    le modèle de l'application
     * @param width    la largeur de la zone d'affichage en pixels
     * @param height   la hauteur de la zone d'affichage en pixels
     */
    @Override
    public void render(Graphics2D graphics, Model model, int width, int height) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 64f));
        ScreenView.centerText(graphics, "MULTITASK", new Rectangle(0, 0, width, height / 2));

        graphics.setFont(graphics.getFont().deriveFont(Font.PLAIN, 20f));
        ScreenView.centerText(graphics, "Appuyez sur ESPACE pour jouer", new Rectangle(0, 0, width, height));
        ScreenView.centerText(graphics, "Appuyez sur H pour l'aide", new Rectangle(0, 40, width, height));
        ScreenView.centerText(graphics, "Appuyez sur Q pour quitter", new Rectangle(0, 80, width, height));
    }
}