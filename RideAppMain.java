import java.util.*;

// Base class: User
abstract class User {
    protected int id;
    protected String name;
    protected String phone;

    public User(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public abstract void display();  // Overridden by Rider/Driver
}

// Rider class
class Rider extends User {
    private String preferredPayment;
    private double rating;
    private List<String> tripHistory;

    public Rider(int id, String name, String phone, String preferredPayment) {
        super(id, name, phone);
        this.preferredPayment = preferredPayment;
        this.rating = 5.0;
        this.tripHistory = new ArrayList<>();
    }

    public String getPreferredPayment() { return preferredPayment; }
    public void setPreferredPayment(String payment) { this.preferredPayment = payment; }
    public double getRating() { return rating; }
    public void updateRating(double newRating) {
        this.rating = (this.rating + newRating) / 2.0; // simple avg
    }

    public void addTripHistory(String trip) {
        tripHistory.add(trip);
    }

    public void showTripHistory() {
        System.out.println("Trip history for " + name + ":");
        for (String trip : tripHistory) {
            System.out.println(" - " + trip);
        }
    }

    @Override
    public void display() {
        System.out.println("Rider: " + name + ", Phone: " + phone + ", Rating: " + rating);
    }
}

// Driver class
class Driver extends User {
    private String vehicleNo;
    private String vehicleType;
    private boolean available;
    private double rating;
    private double earnings;

    public Driver(int id, String name, String phone, String vehicleNo, String vehicleType) {
        super(id, name, phone);
        this.vehicleNo = vehicleNo;
        this.vehicleType = vehicleType;
        this.available = true;
        this.rating = 5.0;
        this.earnings = 0.0;
    }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public double getRating() { return rating; }
    public void updateRating(double newRating) { this.rating = (this.rating + newRating) / 2.0; }
    public double getEarnings() { return earnings; }
    public void addEarnings(double fare) { this.earnings += fare; }

    @Override
    public void display() {
        System.out.println("Driver: " + name + " (" + vehicleType + "), Available: " + available + ", Rating: " + rating);
    }
}

// RideService class
class RideService {
    private List<Rider> riders = new ArrayList<>();
    private List<Driver> drivers = new ArrayList<>();

    public void registerRider(Rider rider) {
        riders.add(rider);
        System.out.println("Registered rider: " + rider.getName());
    }

    public void registerDriver(Driver driver) {
        drivers.add(driver);
        System.out.println("Registered driver: " + driver.getName());
    }

    // Request ride
    public void requestRide(Rider rider, double distance, double time) {
        Driver driver = findAvailableDriver();
        if (driver == null) {
            System.out.println("No drivers available now!");
            return;
        }

        driver.setAvailable(false);
        double fare = fare(distance); // Overloaded method (distance only)
        double finalFare = fare(distance, time, 20); // Overloaded method with surcharge

        System.out.println("Ride assigned! Driver: " + driver.getName() + ", Fare: " + finalFare);
        completeRide(rider, driver, finalFare);
    }

    // Assign nearest available driver (simple first-available)
    private Driver findAvailableDriver() {
        for (Driver d : drivers) {
            if (d.isAvailable()) {
                return d;
            }
        }
        return null;
    }

    // Complete ride
    private void completeRide(Rider rider, Driver driver, double fare) {
        driver.addEarnings(fare);
        driver.setAvailable(true);

        rider.addTripHistory("Ride with " + driver.getName() + " | Fare: " + fare);

        // update ratings randomly for demo
        rider.updateRating(4.5);
        driver.updateRating(4.7);

        System.out.println("Ride completed. Rider & Driver ratings updated.");
    }

    // Fare calculation methods (Overloading)
    public double fare(double distance) {
        return distance * 10; // base fare: 10 per km
    }

    public double fare(double distance, double time, double surcharge) {
        return (distance * 10) + (time * 2) + surcharge;
    }

    // Print driver leaderboard
    public void printDriverLeaderboard() {
        System.out.println("\n--- Driver Leaderboard by Earnings ---");
        drivers.sort((a, b) -> Double.compare(b.getEarnings(), a.getEarnings()));
        for (Driver d : drivers) {
            System.out.println(d.getName() + " | Earnings: " + d.getEarnings());
        }
    }
}

public class RideAppMain {
    public static void main(String[] args) {
        RideService service = new RideService();

        // Register riders
        Rider r1 = new Rider(1, "Alice", "9991112222", "UPI");
        Rider r2 = new Rider(2, "Bob", "8883334444", "Card");
        service.registerRider(r1);
        service.registerRider(r2);

        // Register drivers
        Driver d1 = new Driver(1, "Charlie", "7775556666", "TN01AB1234", "Car");
        Driver d2 = new Driver(2, "David", "6664445555", "TN09XY5678", "Bike");
        service.registerDriver(d1);
        service.registerDriver(d2);

        // Request rides
        service.requestRide(r1, 12, 25);
        service.requestRide(r2, 5, 10);

        // Show histories
        r1.showTripHistory();
        r2.showTripHistory();

        // Show leaderboard
        service.printDriverLeaderboard();
    }

}
