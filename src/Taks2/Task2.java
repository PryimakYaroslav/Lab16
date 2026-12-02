package Taks2;

import java.util.*;
import java.time.LocalTime;

// Клас для журналу подій
class Log {
    static void write(String source, String text) {
        System.out.printf("[%s] [%s] %s%n",
                LocalTime.now().withNano(0), source, text);
    }
}

// Ігровий предмет
final class Item {

    private final String name;

    // Чи можна продати предмет
    private final boolean sellable;

    // Чи є предмет квестовим
    private final boolean quest;

    Item(String name, boolean sellable, boolean quest) {
        this.name = name;
        this.sellable = sellable;
        this.quest = quest;
    }

    // Перевірка можливості продажу
    public boolean isSellable() {
        return sellable;
    }

    // Перевірка квестового предмета
    public boolean isQuest() {
        return quest;
    }

    // Повернення назви предмета
    public String toString() {
        return name;
    }
}

// Контейнер для предметів та інших контейнерів
class Container {

    private final List<Item> items = new ArrayList<>();

    // Вкладені контейнери
    private final List<Container> children =
            new ArrayList<>();

    // Додавання предмета
    public void add(Item item) {
        items.add(item);
    }

    // Додавання вкладеного контейнера
    public void add(Container child) {

        // Захист від циклічного вкладення
        if (child.contains(this)) {
            throw new IllegalArgumentException(
                    "Цикл контейнерів");
        }

        children.add(child);
    }

    // Перевірка наявності контейнера всередині
    private boolean contains(Container target) {

        if (this == target) {
            return true;
        }

        for (Container c : children) {
            if (c.contains(target)) {
                return true;
            }
        }

        return false;
    }

    // Рекурсивний збір усіх предметів
    void collect(List<Item> result) {

        result.addAll(items);

        // Обхід вкладених контейнерів
        for (Container c : children) {
            c.collect(result);
        }
    }
}

// Базовий ітератор інвентарю
abstract class InventoryIterator
        implements Iterator<Item> {

    // Предмети, відібрані для обходу
    private final List<Item> selected =
            new ArrayList<>();

    // Поточна позиція ітератора
    private int index = 0;

    // Формування списку предметів для обходу
    protected InventoryIterator(List<Item> items) {

        for (Item item : items) {
            if (accept(item)) {
                selected.add(item);
            }
        }
    }

    // Умова відбору предметів
    protected abstract boolean accept(Item item);

    // Перевірка наявності наступного предмета
    public boolean hasNext() {
        return index < selected.size();
    }

    // Отримання наступного предмета
    public Item next() {

        if (!hasNext()) {
            throw new NoSuchElementException();
        }

        return selected.get(index++);
    }
}

// Ітератор 1 — усі предмети
class AllIterator extends InventoryIterator {

    AllIterator(List<Item> items) {
        super(items);
    }

    protected boolean accept(Item item) {
        return true;
    }
}

// Ітератор 2 — предмети для продажу
class SaleIterator extends InventoryIterator {

    SaleIterator(List<Item> items) {
        super(items);
    }

    protected boolean accept(Item item) {
        return item.isSellable();
    }
}

// Ітератор 3 — квестові предмети
class QuestIterator extends InventoryIterator {

    QuestIterator(List<Item> items) {
        super(items);
    }

    protected boolean accept(Item item) {
        return item.isQuest();
    }
}

// Інвентар персонажа — Aggregate
class Inventory {

    // Основна сумка
    private final Container mainBag = new Container();

    // Банківське сховище
    private final Container bank = new Container();

    // Додаткові сумки
    private final List<Container> extraBags =
            new ArrayList<>();

    // Додавання предмета в основну сумку
    public void addMain(Item item) {
        mainBag.add(item);
    }

    // Додавання предмета в банк
    public void addBank(Item item) {
        bank.add(item);
    }

    // Додавання додаткової сумки
    public void addBag(Container bag) {
        extraBags.add(bag);
    }

    // Збір предметів з усього інвентарю
    private List<Item> snapshot() {

        List<Item> items = new ArrayList<>();

        mainBag.collect(items);

        for (Container bag : extraBags) {
            bag.collect(items);
        }

        bank.collect(items);

        return items;
    }

    // Створення ітератора всіх предметів
    public Iterator<Item> all() {
        return new AllIterator(snapshot());
    }

    // Створення ітератора предметів для продажу
    public Iterator<Item> forSale() {
        return new SaleIterator(snapshot());
    }

    // Створення ітератора квестових предметів
    public Iterator<Item> quests() {
        return new QuestIterator(snapshot());
    }
}

// Головний клас програми
public class Task2 {

    public static void main(String[] args) {
        runDemo();
    }

    // Виведення предметів через ітератор
    private static void print(
            String label, Iterator<Item> it) {

        while (it.hasNext()) {
            Log.write(label, it.next().toString());
        }
    }

    // Демонстраційний сценарій
    public static void runDemo() {

        Inventory inventory = new Inventory();

        // Наповнення основної сумки
        inventory.addMain(
                new Item("Меч", true, false));

        inventory.addMain(
                new Item("Квестовий ключ", false, true));

        // Створення вкладених контейнерів
        Container bag = new Container();
        Container chest = new Container();
        Container pouch = new Container();

        // Предмети в контейнерах
        bag.add(new Item("Зілля", true, false));

        chest.add(
                new Item("Стародавній сувій", false, true));

        pouch.add(new Item("Рубін", true, false));

        // Вкладення контейнерів один в одного
        chest.add(pouch);
        bag.add(chest);
        inventory.addBag(bag);

        // Предмет у банківському сховищі
        inventory.addBank(
                new Item("Щит", true, false));

        // Сценарій 1 — обхід усіх предметів
        Log.write("Demo", "Усі предмети");

        print("All", inventory.all());

        // Сценарій 2 — предмети для продажу
        Log.write("Demo", "Предмети для продажу");

        print("Sale", inventory.forSale());

        // Сценарій 3 — два незалежні обходи
        Log.write("Demo", "Два незалежні обходи");

        Iterator<Item> all = inventory.all();
        Iterator<Item> quests = inventory.quests();

        // Одночасний обхід двома ітераторами
        while (all.hasNext() || quests.hasNext()) {

            if (quests.hasNext()) {
                Log.write("Quest",
                        quests.next().toString());
            }

            if (all.hasNext()) {
                Log.write("All",
                        all.next().toString());
            }
        }

        // Перевірка, що інвентар не змінився
        Log.write("Demo",
                "Інвентар після обходів (без змін)");

        print("All", inventory.all());
    }
}
