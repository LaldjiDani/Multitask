package multitask2.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

import multitask2.model.Model;
import multitask2.view.screen.GameOverView;
import multitask2.view.screen.MenuView;
import multitask2.view.screen.PlayView;
import multitask2.view.screen.ScreenView;

/**
 * Vue générale de la partie : dessine l'arrière-plan, le temps écoulé et une
 * grille contenant les vues de chaque mini-jeu.
 */
public final class GeneralView implements View {

    /** Couleur de fond de la fenêtre. */
    public static final Color BACKGROUND = new Color(24, 26, 32);

    /**
     * Contexte graphique qui fournit la taille d'écran et réalise le rendu des
     * images.
     */
    private final ApplicationContext context;

    /** Largeur de l'écran relevée à la construction, en pixels. */
    private final int width;
    /** Hauteur de l'écran relevée à la construction, en pixels. */
    private final int height;

    private final Map<Model.GameState, ScreenView> screens = new EnumMap<>(Model.GameState.class);

    /**
     * Crée la vue et mémorise les dimensions de l'écran courant.
     *
     * @param context contexte graphique utilisé pour le rendu
     * @param viewers registre permettant de retrouver la vue de chaque mini-jeu
     * @throws NullPointerException si {@code context} ou {@code viewers} est
     *                              {@code null}
     */
    public GeneralView(ApplicationContext context, Viewers viewers) {
        super();

        this.context = Objects.requireNonNull(context);
        var screen = context.getScreenInfo();
        width = screen.width();
        height = screen.height();

        screens.put(Model.GameState.MENU, new MenuView());
        screens.put(Model.GameState.GAME_OVER, new GameOverView());
        screens.put(Model.GameState.PLAY, new PlayView(viewers));

    }

    /**
     * Demande au contexte graphique de dessiner une image représentant l'état
     * actuel du modèle.
     *
     * @param model modèle contenant le temps de partie et les mini-jeux à afficher
     * @throws NullPointerException si {@code model} est {@code null}
     */
    public void render(Model model) {
        Objects.requireNonNull(model);
        context.renderFrame(graphics -> draw(graphics, model));
    }

    /**
     * Dessine le fond, l'affichage du temps puis la grille des mini-jeux. Les
     * cellules sont réparties sur un nombre de colonnes et de lignes visant une
     * grille approximativement carrée.
     *
     * @param graphics surface graphique de l'image en cours
     * @param model    modèle contenant l'état à dessiner
     */
    private void draw(Graphics2D graphics, Model model) {

        Objects.requireNonNull(model);
        Objects.requireNonNull(graphics);

        graphics.setColor(BACKGROUND);
        graphics.fillRect(0, 0, width, height);

        screens.get(model.state()).render(graphics, model, width, height);
    }
}
