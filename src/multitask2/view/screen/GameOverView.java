package multitask2.view.screen;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import multitask2.model.Model;

public class GameOverView implements ScreenView {

    @Override
    public void render(Graphics2D graphics, Model model, int width, int height) {
        graphics.setColor(Color.RED);
        graphics.setFont(graphics.getFont().deriveFont(Font.BOLD, 36f));
        ScreenView.centerText(graphics, "GAME OVER", new Rectangle(0, 0, width, height / 2));

        graphics.setColor(Color.WHITE);
        graphics.setFont(graphics.getFont().deriveFont(Font.PLAIN, 24f));
        var score = (int) (model.time() * 10);
        ScreenView.centerText(graphics, "Score final : " + score, new Rectangle(0, 0, width, height));

        graphics.setFont(graphics.getFont().deriveFont(Font.PLAIN, 18f));
        ScreenView.centerText(graphics, "Appuyez sur ECHAP pour revenir au menu", new Rectangle(0, 0, width, height + 80));
        ScreenView.centerText(graphics, "Appuyez sur R pour rejouer", new Rectangle(0, 0, width, height + 120));
        ScreenView.centerText(graphics, "Appuyez sur Q pour quitter", new Rectangle(0, 0, width, height + 160));

    }
}
