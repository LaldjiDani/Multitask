package multitask2.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;

import multitask2.model.Model;
import multitask2.view.screens.GameOverView;
import multitask2.view.screens.MenuView;
import multitask2.view.screens.PlayView;
import multitask2.view.screens.ScreenView;

/**
 * Vue générale de l'application : gère la fenêtre graphique, dessine
 * l'arrière-plan et délègue le rendu de chaque écran à la ScreenView
 * correspondant à l'état courant du model}.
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

    /** Association entre chaque état du jeu et la vue d'écran correspondante. */
    private final Map<Model.GameState, ScreenView> screens = new EnumMap<>(Model.GameState.class);

    /**
     * Crée la vue générale, mémorise les dimensions de l'écran courant et
     * enregistre les vues associées aux différents états du jeu.
     *
     * @param context contexte graphique utilisé pour le rendu
     * @param viewers registre permettant de retrouver la vue de chaque mini-jeu
     * @throws NullPointerException si {@code context} ou {@code viewers} est
     *                              {@code null}
     */
    public GeneralView(ApplicationContext context, Viewers viewers) {
        this.context = Objects.requireNonNull(context);
        Objects.requireNonNull(viewers);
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
     * @param model modèle contenant l'état courant à afficher
     * @throws NullPointerException si {@code model} est {@code null}
     */
    @Override
    public void render(Model model) {
        Objects.requireNonNull(model);
        context.renderFrame(graphics -> draw(graphics, model));
    }

    /**
     * Dessine le fond de la fenêtre puis délègue l'affichage du contenu à la vue
     * d'écran associée à l'état du modèle.
     *
     * @param graphics surface graphique de l'image en cours
     * @param model    modèle contenant l'état à dessiner
     */
    private void draw(Graphics2D graphics, Model model) {
        Objects.requireNonNull(model);
        Objects.requireNonNull(graphics);

        graphics.setColor(BACKGROUND);
        graphics.fillRect(0, 0, width, height);

        var screen = screens.get(model.state());
        if (screen != null) {
            screen.render(graphics, model, width, height);
        }
    }
}