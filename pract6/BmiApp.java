package pract6;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class BmiApp {

    private final Scanner scanner;
    private final List<Measurement> history = new ArrayList<>();

    public BmiApp(Scanner scanner) {
        this.scanner = scanner;
    }

    public void run() {
        boolean isRunning = true;
        while (isRunning) {
            showMenu();
            MenuAction action = readMenuAction();

            switch (action) {
                case CALCULATE -> calculate();
                case HISTORY -> showHistory();
                case STATISTICS -> showStatistics();
                case ABOUT -> showAbout();
                case EXIT -> {
                    isRunning = false;
                    System.out.println("\nСпасибо за использование программы!");
                }
            }
        }
    }

    private void calculate() {
        System.out.println("\nРасчёт индекса массы тела (ИМТ)");
        PersonType type = readPersonType();
        try {
            Person person = createPerson(type);
            Measurement m = Measurement.of(person);
            history.add(m);
            printResult(person, m);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void showHistory() {
        System.out.println("\nИстория измерений (по возрастанию ИМТ):");
        if (history.isEmpty()) {
            System.out.println("Пока нет измерений.");
            return;
        }
        List<Measurement> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        for (Measurement m : sorted) {
            System.out.printf("  %-12s %-22s ИМТ %5.2f  %-18s %s%n",
                    m.name(), m.personType().getTitle(), m.bmi(), m.category().getTitle(), m.date());
        }
    }

    private void showStatistics() {
        System.out.println("\nСтатистика по категориям:");
        Map<BmiCategory, Integer> counts = new EnumMap<>(BmiCategory.class);
        for (BmiCategory c : BmiCategory.values()) {
            counts.put(c, 0);
        }
        for (Measurement m : history) {
            counts.merge(m.category(), 1, Integer::sum);
        }
        for (BmiCategory c : BmiCategory.values()) {
            System.out.printf("  %-18s : %d%n", c.getTitle(), counts.get(c));
        }
    }

    private void showAbout() {
        System.out.println("\nИнформация о программе");
        System.out.println("Калькулятор индекса массы тела (ИМТ = вес / рост^2).");
        System.out.println("Учитывает тип человека: для спортсменов и людей 65+ норма своя.");
        System.out.println("Все измерения сохраняются в историю.");
    }

    private Person createPerson(PersonType type) {
        String name = readWord("Введите имя: ");
        double weight = readDouble("Введите вес в кг: ");
        double height = readDouble("Введите рост в см: ");

        return switch (type) {
            case REGULAR -> new Person(name, weight, height);
            case ATHLETE -> {
                String sport = readWord("Вид спорта (одним словом): ");
                double muscle = readDouble("Процент мышечной массы: ");
                yield new Athlete(name, weight, height, sport, muscle);
            }
            case SENIOR -> {
                int age = readInt("Возраст: ");
                yield new Senior(name, weight, height, age);
            }
        };
    }

    private void printResult(Person person, Measurement m) {
        System.out.printf("%nВаш ИМТ: %.2f (%s)%n", m.bmi(), person.getNormDescription());
        System.out.println("Результат: у вас " + m.category().getTitle() + ".");
        System.out.println("Совет: " + m.category().getAdvice());
    }

    private void showMenu() {
        System.out.println("\nГЛАВНОЕ МЕНЮ");
        for (MenuAction a : MenuAction.values()) {
            System.out.println(a.getCode() + ". " + a.getTitle());
        }
    }

    private MenuAction readMenuAction() {
        while (true) {
            int code = readInt("Выберите пункт меню (1-" + MenuAction.values().length + "): ");
            try {
                return MenuAction.fromCode(code);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private PersonType readPersonType() {
        for (PersonType t : PersonType.values()) {
            System.out.println(t.getCode() + ". " + t.getTitle());
        }
        while (true) {
            int code = readInt("Выберите тип: ");
            try {
                return PersonType.fromCode(code);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }
            System.out.println("Ошибка: необходимо ввести целое число");
            scanner.next();
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                return scanner.nextDouble();
            }
            System.out.println("Ошибка: необходимо ввести число");
            scanner.next();
        }
    }

    private String readWord(String prompt) {
        System.out.print(prompt);
        return scanner.next();
    }
}
