package multitask2.view.screen;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import multitask2.model.Model;

public class MenuView implements ScreenView{
    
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

