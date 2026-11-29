package multitask2.view.games;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;

import multitask2.model.games.Fly;

public class FlyView implements GameView {

    private final Fly fly;

    /**
     * Cree une vue associe au mini-jeu fourni
     * 
     * @param fly le mini-jeu dont l'etat doit etre represente
     * @throws NullPointerException si {@code avoider} est {@code null}
     */

    public FlyView(Fly fly) {
        this.fly = fly;
        super();
    }

    /**
     * Dessine le bord droit de l'aire de jeu, la position du joueur et tous les
     * missiles présents. Les coordonnées du modèle sont mises à l'échelle pour
     * tenir dans le rectangle fourni.
     *
     * @param graphics contexte graphique à utiliser
     * @param area     zone disponible pour le dessin
     * @throws NullPointerException si {@code graphics}, le jeu associé ou
     *                              {@code area} est nul
     */

    @Override
    public void render(Graphics2D graphics, Rectangle area) {
        GameView.checkInput(graphics, fly, area);

        double scaleX = area.width / Fly.WIDTH;
        double scaleY = area.height / Fly.HEIGHT;

        graphics.setColor(Color.ORANGE);
        for (var block : fly.blocks()) {
            double bx = area.x + (block.x() * scaleX);
            double by = area.y + (block.topY() * scaleY);
            double bw = (Fly.BLOCK_WIDTH * scaleX);
            double bh = (block.height() * scaleY);
            graphics.fill(new Rectangle2D.Double(bx, by, bw, bh));
        }

        int px = area.x + (int) (Fly.PLAYER_X * scaleX);
        int py = area.y + (int) (fly.y() * scaleY);
        int pw = (int) (Fly.PLAYER_SIZE * scaleX);
        int ph = (int) (Fly.PLAYER_SIZE * scaleY);

        int[] xPoints = { px, px + pw, px };
        int[] yPoints = { py, py + ph / 2, py + ph };

        graphics.setColor(new Color(90, 200, 220));
        graphics.fillPolygon(xPoints, yPoints, 3);

    }
}
