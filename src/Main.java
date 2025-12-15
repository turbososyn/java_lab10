import controller.ShapeController;
import logging.LoggerConfig;
import model.*;
import reflection.StringReflectionDemo;
import service.CipherService;
import service.HtmlTagCounter;
import service.ShapesFileService;
import service.TextFileAnalyzer;
import view.ShapeView;

import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.Logger;

public class Main {
    private static ResourceBundle bundle;
    private static Logger logger;

    private static void chooseLanguage(Scanner sc) {
        System.out.println("1 - Українська");
        System.out.println("2 - English");
        System.out.println("3 - Polski");
        String ch = sc.nextLine().trim();

        Locale locale = switch (ch) {
            case "2" -> new Locale("en");
            case "3" -> new Locale("pl");
            default -> new Locale("uk");
        };

        bundle = ResourceBundle.getBundle("location.messages", locale);
    }

    private static Shape[] defaultShapes() {
        return new Shape[]{
                new Rectangle("Red", 4, 5),
                new Circle("Blue", 3),
                new Triangle("Green", 6, 4),
                new Rectangle("Yellow", 2, 8),
                new Circle("Red", 2.5),
                new Triangle("Blue", 10, 3),
                new Rectangle("Green", 7, 3),
                new Circle("Yellow", 4),
                new Triangle("Red", 5, 5),
                new Rectangle("Blue", 1.5, 9)
        };
    }

    private static void shapesMenu(Scanner sc) {
        ShapeView view = new ShapeView();
        ShapesFileService fileService = new ShapesFileService();
        ShapeController controller = new ShapeController(defaultShapes());

        while (true) {
            System.out.println("\n" + bundle.getString("shapes.menu.title"));
            System.out.println("1) " + bundle.getString("shapes.show"));
            System.out.println("2) " + bundle.getString("shapes.draw"));
            System.out.println("3) " + bundle.getString("shapes.total"));
            System.out.println("4) " + bundle.getString("shapes.totalType"));
            System.out.println("5) " + bundle.getString("shapes.sortArea"));
            System.out.println("6) " + bundle.getString("shapes.sortColor"));
            System.out.println("7) " + bundle.getString("shapes.save"));
            System.out.println("8) " + bundle.getString("shapes.load"));
            System.out.println("0) " + bundle.getString("shapes.back"));
            System.out.println(bundle.getString("prompt.choice"));

            String choice = sc.nextLine().trim();
            if (choice.equals("0")) return;

            try {
                switch (choice) {
                    case "1" -> {
                        view.printTitle("ALL SHAPES");
                        view.printShapes(controller.getShapes());
                        logger.info("Shapes printed");
                    }
                    case "2" -> {
                        view.printTitle("DRAW ALL");
                        for (Shape s : controller.getShapes()) s.draw();
                        logger.info("Shapes drawn");
                    }
                    case "3" -> {
                        view.printTitle("TOTAL AREA");
                        view.printMessage(String.format("%.2f", controller.totalArea()));
                        logger.info("Total area calculated");
                    }
                    case "4" -> {
                        System.out.println(bundle.getString("prompt.type"));
                        String t = sc.nextLine().trim().toLowerCase();
                        Class<? extends Shape> cls = switch (t) {
                            case "circle" -> Circle.class;
                            case "rectangle" -> Rectangle.class;
                            case "triangle" -> Triangle.class;
                            default -> throw new IllegalArgumentException("Unknown type");
                        };
                        view.printTitle("TOTAL AREA OF " + t.toUpperCase());
                        view.printMessage(String.format("%.2f", controller.totalAreaByClass(cls)));
                        logger.info("Total area by type calculated: " + t);
                    }
                    case "5" -> {
                        view.printTitle("SORTED BY AREA");
                        view.printShapes(controller.sortedCopy(new ShapeAreaComparator()));
                        logger.info("Sorted by area");
                    }
                    case "6" -> {
                        view.printTitle("SORTED BY COLOR");
                        view.printShapes(controller.sortedCopy(new ShapeColorComparator()));
                        logger.info("Sorted by color");
                    }
                    case "7" -> {
                        System.out.println(bundle.getString("prompt.path.save"));
                        String path = sc.nextLine().trim();
                        fileService.save(controller.getShapes(), path);
                        System.out.println(bundle.getString("msg.saved"));
                        logger.info("Shapes saved to: " + path);
                    }
                    case "8" -> {
                        System.out.println(bundle.getString("prompt.path.load"));
                        String path = sc.nextLine().trim();
                        Shape[] loaded = fileService.load(path);
                        controller = new ShapeController(loaded);
                        System.out.println(bundle.getString("msg.loaded") + " " + loaded.length);
                        logger.info("Shapes loaded from: " + path);
                    }
                    default -> {
                        System.out.println(bundle.getString("err.unknown"));
                        logger.warning("Unknown shapes menu option: " + choice);
                    }
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
                logger.severe("Error in shapes menu: " + ex);
            }
        }
    }

    private static void task3Cipher(Scanner sc) throws Exception {
        CipherService cipher = new CipherService();
        System.out.println("1) Encrypt file");
        System.out.println("2) Decrypt file");
        String op = sc.nextLine().trim();

        System.out.println(bundle.getString("prompt.path.in"));
        String in = sc.nextLine().trim();
        System.out.println(bundle.getString("prompt.path.out"));
        String out = sc.nextLine().trim();
        System.out.println(bundle.getString("prompt.key"));
        String keyStr = sc.nextLine();
        if (keyStr.isEmpty()) throw new IllegalArgumentException("Key is empty");
        char key = keyStr.charAt(0);

        if (op.equals("1")) cipher.encrypt(in, out, key);
        else if (op.equals("2")) cipher.decrypt(in, out, key);
        else {
            System.out.println(bundle.getString("err.unknown"));
            logger.warning("Unknown cipher option: " + op);
            return;
        }

        System.out.println(bundle.getString("msg.done"));
        logger.info("Task3 done: " + op);
    }

    private static void task4Tags(Scanner sc) throws Exception {
        HtmlTagCounter counter = new HtmlTagCounter();
        System.out.println(bundle.getString("prompt.url"));
        String url = sc.nextLine().trim();

        Map<String, Integer> tags = counter.countTags(url);

        System.out.println("\nA) Tags sorted lexicographically:");
        counter.printLexicographic(tags);

        System.out.println("\nB) Tags sorted by frequency ascending:");
        counter.printByFrequency(tags);

        logger.info("Task4 done, url: " + url);
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        logger = LoggerConfig.createLogger("LabLogger");

        System.out.println("Choose language / Оберіть мову / Wybierz język:");
        chooseLanguage(sc);
        logger.info("Language selected");

        while (true) {
            System.out.println("\n" + bundle.getString("menu.title"));
            System.out.println("1) " + bundle.getString("menu.task1"));
            System.out.println("2) " + bundle.getString("menu.task2"));
            System.out.println("3) " + bundle.getString("menu.task3"));
            System.out.println("4) " + bundle.getString("menu.task4"));
            System.out.println("5) " + bundle.getString("menu.taskR"));
            System.out.println("0) " + bundle.getString("menu.exit"));
            System.out.println(bundle.getString("prompt.choice"));

            String choice = sc.nextLine().trim();
            if (choice.equals("0")) break;

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.println(bundle.getString("prompt.path.in"));
                        String path = sc.nextLine().trim();
                        String result = new TextFileAnalyzer().lineWithMaxWords(path);
                        System.out.println(result == null ? "(empty file)" : result);
                        logger.info("Task1 done, file: " + path);
                    }
                    case "2" -> shapesMenu(sc);
                    case "3" -> task3Cipher(sc);
                    case "4" -> task4Tags(sc);
                    case "5" -> {
                        new StringReflectionDemo().run(sc);
                        logger.info("Reflection task done");
                    }
                    default -> {
                        System.out.println(bundle.getString("err.unknown"));
                        logger.warning("Unknown main menu option: " + choice);
                    }
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
                logger.severe("Runtime error: " + ex);
            }
        }

        logger.info("Program finished");
    }
}
