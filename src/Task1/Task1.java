package Task1;

import java.util.*;
import java.time.LocalTime;

// Клас для виведення журналу подій
class Log {
    static void write(String source, String text) {
        System.out.printf("[%s] [%s] %s%n",
                LocalTime.now().withNano(0), source, text);
    }
}

// Originator — персонаж, стан якого зберігаємо
class Player {

    // Приватні характеристики персонажа
    private int health = 100;
    private int level = 5;
    private int strength = 20;

    // Поточна позиція персонажа
    private String position = "Село";

    // Інвентар персонажа
    private List<String> inventory = new ArrayList<>(
            Arrays.asList("Меч", "Зілля", "Щит"));

    // Активні квести
    private List<String> quests = new ArrayList<>(
            Arrays.asList("Захист села"));

    // Memento — знімок стану персонажа
    public static final class Memento {

        private final int health, level, strength;
        private final String position;
        private final List<String> inventory, quests;

        // Створення копії поточного стану
        private Memento(Player p) {
            health = p.health;
            level = p.level;
            strength = p.strength;
            position = p.position;

            // Копіюємо списки, щоб збереження не змінювалося
            inventory = new ArrayList<>(p.inventory);
            quests = new ArrayList<>(p.quests);
        }
    }

    // Створення знімка стану
    public Memento save() {
        return new Memento(this);
    }

    // Відновлення персонажа зі знімка
    public void restore(Memento m) {
        health = m.health;
        level = m.level;
        strength = m.strength;
        position = m.position;

        inventory = new ArrayList<>(m.inventory);
        quests = new ArrayList<>(m.quests);
    }

    // Імітація бою та зміни стану персонажа
    public void battle() {
        health = 15;

        inventory.remove("Зілля");
        inventory.remove("Щит");

        position = "Печера";
        quests.add("Знайти вихід");

        Log.write("Player", "Бій завершено поразкою");
    }

    // Виведення поточного стану персонажа
    public void show() {
        Log.write("Player",
                "HP=" + health
                        + ", рівень=" + level
                        + ", сила=" + strength
                        + ", позиція=" + position
                        + ", інвентар=" + inventory
                        + ", квести=" + quests);
    }
}

// Caretaker — менеджер збережень
class SaveManager {

    // Слоти для збереження станів
    private final Map<Integer, Player.Memento> slots =
            new HashMap<>();

    // Збереження персонажа у вибраний слот
    public void save(int slot, Player player) {
        slots.put(slot, player.save());

        Log.write("SaveManager",
                "Збережено слот " + slot);
    }

    // Відновлення персонажа з вибраного слота
    public void restore(int slot, Player player) {

        Player.Memento m = slots.get(slot);

        // Перевірка наявності збереження
        if (m == null) {
            Log.write("SaveManager", "Слот порожній");
            return;
        }

        player.restore(m);

        Log.write("SaveManager",
                "Відновлено слот " + slot);
    }
}

// Головний клас програми
public class Task1 {

    public static void main(String[] args) {
        runDemo();
    }

    // Демонстраційний сценарій
    public static void runDemo() {

        Player p = new Player();
        SaveManager manager = new SaveManager();

        // Початковий стан персонажа
        p.show();

        // Збереження перед боєм у слот 1
        manager.save(1, p);

        // Проведення бою
        p.battle();
        p.show();

        // Збереження після бою у слот 2
        manager.save(2, p);

        // Відновлення стану перед боєм
        manager.restore(1, p);
        p.show();

        // Відновлення стану після бою
        manager.restore(2, p);
        p.show();
    }
}
