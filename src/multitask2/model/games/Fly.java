package multitask2.model.games;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import com.github.forax.zen.KeyboardEvent;

import multitask2.controller.Input;

/**
 * Modèle du mini-jeu Fly : le joueur contrôle l'altitude d'un vaisseau pour
 * esquiver des blocs qui défilent de droite à gauche.
 */
public class Fly implements Game {

    /** Abscisse du bord droit de l'aire de jeu dans les coordonnées du modèle. */
    public static final double WIDTH = 100;

    /** Ordonnée du bord inférieur de l'aire de jeu dans les coordonnées du modèle. */
    public static final double HEIGHT = 100;

    /** Intervalle initial entre deux apparitions de blocs, en secondes. */
    private static final double BASE_SPAWN_INTERVAL = 1.5;

    /** Abscisse fixe du joueur sur l'axe X. */
    public static final double PLAYER_X = 5;

    /** Taille du joueur (largeur et hauteur), dans les coordonnées du modèle. */
    public static final double PLAYER_SIZE = 2;

    /** Accélération gravitationnelle appliquée au joueur, en unités par seconde². */
    private static final double GRAVITY = 120;

    /** Vitesse verticale maximale en chute, en unités par seconde. */
    private static final double MAX_FALL_SPEED = 70;

    /** Vitesse verticale maximale en montée, en unités par seconde. */
    private static final double MAX_UP_SPEED = 80;

    /** Largeur d'un bloc, dans les coordonnées du modèle. */
    public static final double BLOCK_WIDTH = 2;

    /**
     * Représente un bloc obstacle dans l'aire de jeu.
     *
     * @param x      abscisse du bord gauche du bloc
     * @param topY   ordonnée du bord supérieur du bloc
     * @param height hauteur du bloc
     */
    public record Block(double x, double topY, double height) {
        private Block move(double dx) {
            return new Block(x - dx, topY, height);
        }
    }

    /** Blocs actuellement présents dans l'aire de jeu. */
    private final List<Block> blocks = new ArrayList<>();
    /** Temps restant avant l'apparition du prochain bloc, en secondes. */
    private double spawnTimer;
    /** Générateur utilisé pour tirer aléatoirement la position et la hauteur des blocs. */
    private final Random random;
    /** Ordonnée (position verticale) du bord supérieur du joueur. */
    private double playerY;
    /** Vitesse verticale actuelle du joueur, en unités par seconde. */
    private double playerSpeed;

    /**
     * Crée une nouvelle instance du mini-jeu Fly dans son état initial.
     */
    public Fly() {
        super();
        random = new Random();
        reset();
    }

    /**
     * Réinitialise l'état du jeu (position et vitesse du joueur, liste des blocs et minuteur).
     */
    @Override
    public void reset() {
        playerY = HEIGHT / 2;
        blocks.clear();
        spawnTimer = 1;
        playerSpeed = 0;
    }

    /**
     * Met à jour la position du joueur, fait apparaître et avancer les blocs,
     * puis vérifie si une collision a eu lieu.
     *
     * @param dt         durée du pas de simulation, en secondes
     * @param input      état des entrées clavier
     * @param difficulty niveau de difficulté global
     * @return {@code true} si le joueur n'a touché aucun bloc, {@code false} en cas de collision
     * @throws IllegalArgumentException si {@code dt} ou {@code difficulty} est négatif
     * @throws NullPointerException     si {@code input} est {@code null}
     */
    @Override
    public boolean update(double dt, Input input, double difficulty) {
        Game.checkInput(dt, input, difficulty);

        readInput(dt, input);
        spawnBlocks(dt, difficulty);
        moveBlocks(dt, difficulty);
        return !checkCollision();
    }

    /**
     * Met à jour la vitesse et la position verticale du joueur selon l'état de la touche Espace.
     *
     * @param dt    durée du pas de simulation, en secondes
     * @param input état des entrées clavier
     */
    private void readInput(double dt, Input input) {
        if (input.isKeyDown(KeyboardEvent.Key.SPACE)) {
            playerSpeed -= 2.2 * GRAVITY * dt;
        } else {
            playerSpeed += GRAVITY * dt;
        }
        playerSpeed = Game.withinBounds(playerSpeed, -MAX_UP_SPEED, MAX_FALL_SPEED);
        playerY = Game.withinBounds(playerY + playerSpeed * dt, 0, HEIGHT - PLAYER_SIZE);
        
        if (playerY == 0 || playerY == HEIGHT - PLAYER_SIZE) playerSpeed = 0;
    }

    /**
     * Vérifie si le joueur chevauche verticalement le bloc donné.
     *
     * @param b bloc à tester
     * @return {@code true} si le joueur et le bloc se chevauchent sur l'axe Y, {@code false} sinon
     */
    private boolean collideWith(Block b) {
        Objects.requireNonNull(b, "b can't be null");

        return playerY + PLAYER_SIZE > b.topY() && playerY < b.topY() + b.height();
    }

    /**
     * Détecte si le joueur touche l'un des blocs présents et supprime ceux sortis de l'écran.
     *
     * @return {@code true} si le joueur a touché un bloc, {@code false} sinon
     */
    private boolean checkCollision() {
        for (var block : blocks) {
            if (PLAYER_X + PLAYER_SIZE < block.x())
                break;

            if (block.x() + BLOCK_WIDTH >= PLAYER_X && collideWith(block))
                return true;
        }

        blocks.removeIf(b -> b.x() + BLOCK_WIDTH <= 0.0);

        return false;
    }

    /**
     * Diminue le compte à rebours et fait apparaître un bloc de hauteur et position
     * aléatoires lorsqu'il atteint zéro. L'intervalle diminue avec la difficulté
     * sans jamais descendre en dessous de 0,85 seconde.
     *
     * @param dt         durée du pas de simulation, en secondes
     * @param difficulty niveau de difficulté global
     */
    private void spawnBlocks(double dt, double difficulty) {
        spawnTimer -= dt;
        if (spawnTimer <= 0) {
            double height = 10 + random.nextDouble() * 30;
            double topY = random.nextDouble() * (HEIGHT - height);
            blocks.add(new Block(WIDTH, topY, height));
            spawnTimer = Math.max(0.85, BASE_SPAWN_INTERVAL - difficulty * 0.15);
        }
    }

    /**
     * Déplace chaque bloc vers la gauche à une vitesse déterminée par la difficulté,
     * sans jamais dépasser 65 unités par seconde.
     *
     * @param dt         durée du pas de simulation, en secondes
     * @param difficulty niveau de difficulté global
     */
    private void moveBlocks(double dt, double difficulty) {
        var blockSpeed = Math.min(65, 40 + difficulty * 10);
        blocks.replaceAll(b -> b.move(dt * blockSpeed));
    }

    /**
     * Retourne les blocs actuellement présents dans l'aire de jeu.
     *
     * <p>
     * La liste ne peut pas être modifiée par l'appelant, mais elle reflète les
     * modifications effectuées lors des mises à jour suivantes du jeu.
     * </p>
     *
     * @return vue non modifiable de la liste des blocs
     */
    public List<Block> blocks() {
        return Collections.unmodifiableList(blocks);
    }

    /**
     * Retourne l'ordonnée (position verticale) actuelle du joueur.
     *
     * @return position verticale {@code y} du joueur
     */
    public double y() {
        return playerY;
    }
}