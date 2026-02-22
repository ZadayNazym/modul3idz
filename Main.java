import java.io.*;
import java.util.*;
import java.util.concurrent.*;

// ===== SINGLETON =========

class ConfigurationManager {

    private static volatile ConfigurationManager instance;
    private Map<String, String> settings;

    private ConfigurationManager() {
        settings = new HashMap<>();
    }

    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }

    public void setSetting(String key, String value) {
        settings.put(key, value);
    }

    public String getSetting(String key) {
        if (!settings.containsKey(key))
            throw new RuntimeException("Setting not found: " + key);
        return settings.get(key);
    }

    public void saveToFile(String path) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (Map.Entry<String, String> entry : settings.entrySet()) {
                writer.write(entry.getKey() + "=" + entry.getValue());
                writer.newLine();
            }
        }
    }

    public void loadFromFile(String path) throws IOException {
        File file = new File(path);
        if (!file.exists())
            throw new FileNotFoundException("Config file not found");

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("=");
                if (parts.length == 2)
                    settings.put(parts[0], parts[1]);
            }
        }
    }
}

// ===== BUILDER ============

class Report {
    private String header;
    private String content;
    private String footer;

    public void setHeader(String header) { this.header = header; }
    public void setContent(String content) { this.content = content; }
    public void setFooter(String footer) { this.footer = footer; }

    @Override
    public String toString() {
        return header + "\n" + content + "\n" + footer;
    }
}

interface IReportBuilder {
    void setHeader(String header);
    void setContent(String content);
    void setFooter(String footer);
    Report getReport();
}

class TextReportBuilder implements IReportBuilder {
    private Report report = new Report();

    public void setHeader(String header) {
        report.setHeader("*** " + header + " ***");
    }

    public void setContent(String content) {
        report.setContent(content);
    }

    public void setFooter(String footer) {
        report.setFooter("--- " + footer + " ---");
    }

    public Report getReport() {
        return report;
    }
}

class HtmlReportBuilder implements IReportBuilder {
    private Report report = new Report();

    public void setHeader(String header) {
        report.setHeader("<h1>" + header + "</h1>");
    }

    public void setContent(String content) {
        report.setContent("<p>" + content + "</p>");
    }

    public void setFooter(String footer) {
        report.setFooter("<footer>" + footer + "</footer>");
    }

    public Report getReport() {
        return report;
    }
}

class ReportDirector {
    public void constructReport(IReportBuilder builder) {
        builder.setHeader("Monthly Report");
        builder.setContent("Sales increased by 20%");
        builder.setFooter("End of report");
    }
}

// ==========================
// ===== PROTOTYPE =========
// ==========================

class Product implements Cloneable {
    String name;
    double price;
    int quantity;

    public Product(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    @Override
    protected Product clone() {
        return new Product(name, price, quantity);
    }
}

class Discount implements Cloneable {
    String description;
    double amount;

    public Discount(String description, double amount) {
        this.description = description;
        this.amount = amount;
    }

    @Override
    protected Discount clone() {
        return new Discount(description, amount);
    }
}

class Order implements Cloneable {
    List<Product> products = new ArrayList<>();
    List<Discount> discounts = new ArrayList<>();
    double deliveryCost;
    String paymentMethod;

    public double getTotalPrice() {
        double total = deliveryCost;

        for (Product p : products)
            total += p.price * p.quantity;

        for (Discount d : discounts)
            total -= d.amount;

        return total;
    }

    @Override
    protected Order clone() {
        Order cloned = new Order();
        cloned.deliveryCost = deliveryCost;
        cloned.paymentMethod = paymentMethod;

        for (Product p : products)
            cloned.products.add(p.clone());

        for (Discount d : discounts)
            cloned.discounts.add(d.clone());

        return cloned;
    }
}


public class Main {

    public static void main(String[] args) throws Exception {

        System.out.println("===== SINGLETON TEST =====");

        Runnable task = () -> {
            ConfigurationManager config = ConfigurationManager.getInstance();
            System.out.println("Instance hash: " + config.hashCode());
        };

        ExecutorService executor = Executors.newFixedThreadPool(3);
        executor.execute(task);
        executor.execute(task);
        executor.execute(task);
        executor.shutdown();

        ConfigurationManager config = ConfigurationManager.getInstance();
        config.setSetting("language", "Java");
        config.saveToFile("config.txt");

        System.out.println("\n===== BUILDER TEST =====");

        ReportDirector director = new ReportDirector();

        IReportBuilder textBuilder = new TextReportBuilder();
        director.constructReport(textBuilder);
        System.out.println("TEXT REPORT:");
        System.out.println(textBuilder.getReport());

        IReportBuilder htmlBuilder = new HtmlReportBuilder();
        director.constructReport(htmlBuilder);
        System.out.println("\nHTML REPORT:");
        System.out.println(htmlBuilder.getReport());

        System.out.println("\n===== PROTOTYPE TEST =====");

        Order original = new Order();
        original.deliveryCost = 10;
        original.paymentMethod = "Credit Card";
        original.products.add(new Product("Laptop", 1000, 1));
        original.discounts.add(new Discount("Promo", 50));

        Order cloned = original.clone();
        cloned.paymentMethod = "PayPal";
        cloned.products.get(0).quantity = 2;

        System.out.println("Original total: " + original.getTotalPrice());
        System.out.println("Cloned total: " + cloned.getTotalPrice());
    }
}
