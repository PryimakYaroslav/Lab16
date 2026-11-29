package Task3;

import java.util.ArrayList;
import java.util.List;

interface GameObject {
    void accept(GameVisitor visitor);
}

interface GameVisitor {
    void visit(Player player);
    void visit(Monster monster);
    void visit(Trader trader);
    void visit(Chest chest);
    void visit(Trap trap);
}

class Player implements GameObject {
    String name;
    int health;

    public Player(String name, int health) {
        this.name = name;
        this.health = health;
    }

    @Override
    public void accept(GameVisitor visitor) {
        visitor.visit(this);
    }
}

class Monster implements GameObject {
    String name;
    int health;

    public Monster(String name, int health) {
        this.name = name;
        this.health = health;
    }

    @Override
    public void accept(GameVisitor visitor) {
        visitor.visit(this);
    }
}

class Trader implements GameObject {
    String name;
    int money;

    public Trader(String name, int money) {
        this.name = name;
        this.money = money;
    }

    @Override
    public void accept(GameVisitor visitor) {
        visitor.visit(this);
    }
}

class Chest implements GameObject {
    String name;
    boolean opened;

    public Chest(String name) {
        this.name = name;
        this.opened = false;
    }

    @Override
    public void accept(GameVisitor visitor) {
        visitor.visit(this);
    }
}

class Trap implements GameObject {
    String name;
    boolean activated;

    public Trap(String name) {
        this.name = name;
        this.activated = false;
    }

    @Override
    public void accept(GameVisitor visitor) {
        visitor.visit(this);
    }
}

class ExplosionVisitor implements GameVisitor {

    @Override
    public void visit(Player player) {
        player.health -= 30;
        System.out.println(
                player.name + " отримав 30 шкоди. Здоров'я: " + player.health
        );
    }

    @Override
    public void visit(Monster monster) {
        monster.health -= 50;
        System.out.println(
                monster.name + " отримав 50 шкоди. Здоров'я: " + monster.health
        );
    }

    @Override
    public void visit(Trader trader) {
        System.out.println(trader.name + " злякався вибуху та втік!");
    }

    @Override
    public void visit(Chest chest) {
        chest.opened = true;
        System.out.println(chest.name + " відкрилася від вибуху!");
    }

    @Override
    public void visit(Trap trap) {
        trap.activated = true;
        System.out.println(trap.name + " активувалася від вибуху!");
    }
}

class StatisticsVisitor implements GameVisitor {

    private int players = 0;
    private int monsters = 0;
    private int traders = 0;
    private int chests = 0;
    private int traps = 0;

    @Override
    public void visit(Player player) {
        players++;
    }

    @Override
    public void visit(Monster monster) {
        monsters++;
    }

    @Override
    public void visit(Trader trader) {
        traders++;
    }

    @Override
    public void visit(Chest chest) {
        chests++;
    }

    @Override
    public void visit(Trap trap) {
        traps++;
    }

    public void showStatistics() {
        System.out.println("\nСтатистика локації:");
        System.out.println("Гравців: " + players);
        System.out.println("Монстрів: " + monsters);
        System.out.println("Торговців: " + traders);
        System.out.println("Скринь: " + chests);
        System.out.println("Пасток: " + traps);

        int total = players + monsters + traders + chests + traps;
        System.out.println("Усього об'єктів: " + total);
    }
}

class SaveWorldVisitor implements GameVisitor {

    @Override
    public void visit(Player player) {
        System.out.println(
                "Збережено гравця: " + player.name +
                        ", здоров'я: " + player.health
        );
    }

    @Override
    public void visit(Monster monster) {
        System.out.println(
                "Збережено монстра: " + monster.name +
                        ", здоров'я: " + monster.health
        );
    }

    @Override
    public void visit(Trader trader) {
        System.out.println(
                "Збережено торговця: " + trader.name +
                        ", гроші: " + trader.money
        );
    }

    @Override
    public void visit(Chest chest) {
        System.out.println(
                "Збережено скриню: " + chest.name +
                        ", відкрита: " + chest.opened
        );
    }

    @Override
    public void visit(Trap trap) {
        System.out.println(
                "Збережено пастку: " + trap.name +
                        ", активована: " + trap.activated
        );
    }
}

class Location {

    private List<GameObject> objects = new ArrayList<>();

    public void addObject(GameObject object) {
        objects.add(object);
    }

    public void executeOperation(GameVisitor visitor) {
        for (GameObject object : objects) {
            object.accept(visitor);
        }
    }
}

public class Task3 {

    public static void main(String[] args) {

        Location location = new Location();

        location.addObject(new Player("Артур", 100));
        location.addObject(new Player("Ліана", 80));

        location.addObject(new Monster("Гоблін", 90));
        location.addObject(new Monster("Орк", 150));

        location.addObject(new Trader("Торговець Борис", 500));

        location.addObject(new Chest("Стара скриня"));

        location.addObject(new Trap("Вогняна пастка"));

        System.out.println("=== ВИБУХ НА ЛОКАЦІЇ ===");
        location.executeOperation(new ExplosionVisitor());

        System.out.println("\n=== СТАТИСТИКА ===");
        StatisticsVisitor statistics = new StatisticsVisitor();
        location.executeOperation(statistics);
        statistics.showStatistics();

        System.out.println("\n=== ЗБЕРЕЖЕННЯ СВІТУ ===");
        location.executeOperation(new SaveWorldVisitor());
    }
}