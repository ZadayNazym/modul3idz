import java.util.Scanner;

interface IVehicle {
    void drive();
    void refuel();
}


class Car implements IVehicle {
    private String brand;
    private String model;
    private String fuelType;

    public Car(String brand, String model, String fuelType) {
        this.brand = brand;
        this.model = model;
        this.fuelType = fuelType;
    }

    @Override
    public void drive() {
        System.out.println("Автомобиль " + brand + " " + model + " едет.");
    }

    @Override
    public void refuel() {
        System.out.println("Заправка автомобиля топливом: " + fuelType);
    }
}

class Motorcycle implements IVehicle {
    private String type;
    private int engineVolume;

    public Motorcycle(String type, int engineVolume) {
        this.type = type;
        this.engineVolume = engineVolume;
    }

    @Override
    public void drive() {
        System.out.println("Мотоцикл типа " + type + " едет.");
    }

    @Override
    public void refuel() {
        System.out.println("Заправка мотоцикла. Объем двигателя: " + engineVolume + " см³");
    }
}

class Truck implements IVehicle {
    private int loadCapacity;
    private int axles;

    public Truck(int loadCapacity, int axles) {
        this.loadCapacity = loadCapacity;
        this.axles = axles;
    }

    @Override
    public void drive() {
        System.out.println("Грузовик грузоподъемностью " + loadCapacity + " кг едет.");
    }

    @Override
    public void refuel() {
        System.out.println("Заправка грузовика. Количество осей: " + axles);
    }
}


class Bus implements IVehicle {
    private int seats;
    private String routeType;

    public Bus(int seats, String routeType) {
        this.seats = seats;
        this.routeType = routeType;
    }

    @Override
    public void drive() {
        System.out.println("Автобус на маршруте типа: " + routeType + " едет.");
    }

    @Override
    public void refuel() {
        System.out.println("Заправка автобуса. Количество мест: " + seats);
    }
}


abstract class VehicleFactory {
    public abstract IVehicle createVehicle();
}


class CarFactory extends VehicleFactory {
    private String brand;
    private String model;
    private String fuelType;

    public CarFactory(String brand, String model, String fuelType) {
        this.brand = brand;
        this.model = model;
        this.fuelType = fuelType;
    }

    @Override
    public IVehicle createVehicle() {
        return new Car(brand, model, fuelType);
    }
}

class MotorcycleFactory extends VehicleFactory {
    private String type;
    private int engineVolume;

    public MotorcycleFactory(String type, int engineVolume) {
        this.type = type;
        this.engineVolume = engineVolume;
    }

    @Override
    public IVehicle createVehicle() {
        return new Motorcycle(type, engineVolume);
    }
}

class TruckFactory extends VehicleFactory {
    private int loadCapacity;
    private int axles;

    public TruckFactory(int loadCapacity, int axles) {
        this.loadCapacity = loadCapacity;
        this.axles = axles;
    }

    @Override
    public IVehicle createVehicle() {
        return new Truck(loadCapacity, axles);
    }
}

class BusFactory extends VehicleFactory {
    private int seats;
    private String routeType;

    public BusFactory(int seats, String routeType) {
        this.seats = seats;
        this.routeType = routeType;
    }

    @Override
    public IVehicle createVehicle() {
        return new Bus(seats, routeType);
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Выберите тип транспорта:");
        System.out.println("1 - Автомобиль");
        System.out.println("2 - Мотоцикл");
        System.out.println("3 - Грузовик");
        System.out.println("4 - Автобус");

        int choice = sc.nextInt();
        sc.nextLine();

        VehicleFactory factory = null;

        switch (choice) {
            case 1 -> {
                System.out.print("Введите марку: ");
                String brand = sc.nextLine();

                System.out.print("Введите модель: ");
                String model = sc.nextLine();

                System.out.print("Введите тип топлива: ");
                String fuel = sc.nextLine();

                factory = new CarFactory(brand, model, fuel);
            }

            case 2 -> {
                System.out.print("Введите тип мотоцикла (спорт / турист): ");
                String type = sc.nextLine();

                System.out.print("Введите объем двигателя (см³): ");
                int volume = sc.nextInt();

                factory = new MotorcycleFactory(type, volume);
            }

            case 3 -> {
                System.out.print("Введите грузоподъемность (кг): ");
                int load = sc.nextInt();

                System.out.print("Введите количество осей: ");
                int axles = sc.nextInt();

                factory = new TruckFactory(load, axles);
            }

            case 4 -> {
                System.out.print("Введите количество мест: ");
                int seats = sc.nextInt();
                sc.nextLine();

                System.out.print("Введите тип маршрута (городской / междугородний): ");
                String route = sc.nextLine();

                factory = new BusFactory(seats, route);
            }

            default -> System.out.println("Неверный выбор.");
        }

        if (factory != null) {
            IVehicle vehicle = factory.createVehicle();
            vehicle.drive();
            vehicle.refuel();
        }

        sc.close();
    }
}
