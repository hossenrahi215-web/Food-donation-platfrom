import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** Console version of the Food Donation Platform. */
public class Main {
    private final Platform app = new Platform();
    private final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        System.out.println("\nWelcome to the Food Donation Platform!");
        while (true) {
            int choice = menu("Main Menu", "Login", "Register", "Forgot password", "Exit");
            try {
                if (choice == 1) login();
                else if (choice == 2) register();
                else if (choice == 3) forgotPassword();
                else return;
            } catch (RuntimeException e) {
                System.out.println("Sorry, something went wrong: " + e.getMessage());
            }
        }
    }

    private int menu(String title, String... options) {
        while (true) {
            System.out.println("\n--- " + title + " ---");
            for (int i = 0; i < options.length; i++) {
                System.out.println((i + 1) + ". " + options[i]);
            }
            System.out.println("0. Back");
            try {
                int choice = Integer.parseInt(ask("Choose: "));
                if (choice >= 0 && choice <= options.length) return choice;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter one of the menu numbers.");
        }
    }

    private String ask(String question) {
        System.out.print(question);
        return input.hasNextLine() ? input.nextLine().trim() : "0";
    }

    private void login() {
        User user = app.login(ask("Username or email: "), ask("Password: "));
        if (user == null) {
            System.out.println("Login details were not correct. Please try again.");
            return;
        }
        System.out.println("\nHi, " + user.getName() + "! You are logged in as a "
                + user.getRole().toLowerCase(Locale.ROOT) + ".");

        while (true) {
            String[] options = menuFor(user);
            int choice = menu(user.getRole() + " Menu", options);
            if (choice == 0 || choice == options.length) {
                System.out.println("You are now logged out.");
                return;
            }
            try {
                doAction(user, choice);
            } catch (RuntimeException e) {
                System.out.println("Could not finish that action: " + e.getMessage());
            }
        }
    }

    private String[] menuFor(User user) {
        return switch (user.getRole()) {
            case "DONOR" -> new String[]{"Add donation", "My donations", "Update donation", "Cancel donation", "Change password", "Logout"};
            case "RECIPIENT" -> new String[]{"Browse food", "Request food", "My requests", "Cancel request", "Change password", "Logout"};
            case "VOLUNTEER" -> new String[]{"My assignments", "Update delivery", "Change password", "Logout"};
            default -> new String[]{"Dashboard", "Manage users", "Manage donations", "Review requests", "Assign volunteer", "Reports", "Change password", "Logout"};
        };
    }

    private void doAction(User user, int choice) {
        switch (user.getRole()) {
            case "DONOR" -> donorAction(user, choice);
            case "RECIPIENT" -> recipientAction(user, choice);
            case "VOLUNTEER" -> volunteerAction(user, choice);
            default -> adminAction(user, choice);
        }
    }

    private void register() {
        System.out.println("\nCreate an account (admin accounts are set up by the app).");
        User user = app.register(ask("Full name: "), ask("Username: "), ask("Email: "),
                ask("Phone: "), ask("Address: "), ask("Password: "), ask("Confirm password: "),
                ask("Role (Donor, Recipient, or Volunteer): "));
        System.out.println("Account created. Your user ID is " + user.getId() + ".");
    }

    private void forgotPassword() {
        String email = ask("Email on your account: ");
        String code = app.startReset(email);
        System.out.println("Demo reset code (expires in 2 minutes): " + code);
        app.resetPassword(email, ask("Reset code: "), ask("New password: "), ask("Confirm password: "));
        System.out.println("Your password has been changed.");
    }

    private double quantity() {
        while (true) {
            try {
                double amount = Double.parseDouble(ask("Quantity: "));
                if (amount > 0) return amount;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a number greater than zero.");
        }
    }

    private void donorAction(User user, int choice) {
        switch (choice) {
            case 1 -> {
                app.donate(user, ask("Food name: "), ask("Category: "), ask("Description: "), quantity(),
                        ask("Unit (kg, servings, etc.): "), ask("Prepared (YYYY-MM-DD): "),
                        ask("Expiry (YYYY-MM-DD): "), ask("Pickup address: "), ask("Pickup time: "), ask("Instructions: "));
                System.out.println("Thanks! Your donation has been listed.");
            }
            case 2 -> show(app.ownDonations(user).stream().map(Object::toString).toList());
            case 3 -> app.updateDonation(user, ask("Donation ID: "), ask("New food name: "), quantity(), ask("New expiry (YYYY-MM-DD): "));
            case 4 -> app.cancelDonation(user, ask("Donation ID to cancel: "));
            case 5 -> changePassword(user);
            default -> { }
        }
    }

    private void recipientAction(User user, int choice) {
        switch (choice) {
            case 1 -> browseFood();
            case 2 -> {
                browseFood();
                app.request(user, ask("Donation ID: "), quantity(), ask("Needed by (YYYY-MM-DD): "), ask("Purpose or message: "));
                System.out.println("Your request has been sent for review.");
            }
            case 3 -> show(app.ownRequests(user).stream().map(Object::toString).toList());
            case 4 -> app.cancelRequest(user, ask("Request ID to cancel: "));
            case 5 -> changePassword(user);
            default -> { }
        }
    }

    private void browseFood() {
        String search = ask("Search by food, category, or location (Enter for all): ");
        show(app.available(search, null, null, false).stream().map(Object::toString).toList());
    }

    private void volunteerAction(User user, int choice) {
        switch (choice) {
            case 1 -> show(app.ownDeliveries(user).stream().map(Object::toString).toList());
            case 2 -> {
                show(app.ownDeliveries(user).stream().map(Object::toString).toList());
                String id = ask("Delivery ID: ");
                String status = ask("New status (Accepted, Picked Up, On the Way, Delivered, Completed): ");
                app.deliveryStatus(user, id, status);
                System.out.println("Delivery status updated.");
            }
            case 3 -> changePassword(user);
            default -> { }
        }
    }

    private void adminAction(User admin, int choice) {
        switch (choice) {
            case 1 -> app.stats().forEach((name, count) -> System.out.println(name + ": " + count));
            case 2 -> manageUsers(admin);
            case 3 -> manageDonations(admin);
            case 4 -> reviewRequests(admin);
            case 5 -> {
                show(app.deliveries().stream().map(Object::toString).toList());
                app.assign(admin, ask("Delivery ID: "), ask("Volunteer user ID: "));
                System.out.println("Volunteer assigned.");
            }
            case 6 -> reports();
            case 7 -> changePassword(admin);
            default -> { }
        }
    }

    private void manageUsers(User admin) {
        for (User user : app.users()) {
            System.out.println(user.getId() + " | " + user.getName() + " | " + user.getRole()
                    + " | active: " + user.isActive());
        }
        String id = ask("User ID to change (Enter to go back): ");
        if (!id.isBlank()) app.setActive(admin, id, ask("Activate? (y/n): ").equalsIgnoreCase("y"));
    }

    private void manageDonations(User admin) {
        show(app.donations().stream().map(Object::toString).toList());
        String id = ask("Donation ID (Enter to go back): ");
        if (!id.isBlank()) app.setDonationStatus(admin, id, ask("Status (Available, Cancelled, Expired): "));
    }

    private void reviewRequests(User admin) {
        show(app.requests().stream().map(Object::toString).toList());
        String id = ask("Request ID (Enter to go back): ");
        if (!id.isBlank()) {
            boolean approve = ask("Approve it? (y/n): ").equalsIgnoreCase("y");
            app.reviewRequest(admin, id, approve);
            System.out.println(approve ? "Request approved." : "Request declined.");
        }
    }

    private void reports() {
        app.stats().forEach((name, count) -> System.out.println(name + ": " + count));
        try {
            System.out.println("\nPlatform history:");
            Files.readAllLines(Path.of("data/history.txt")).forEach(System.out::println);
        } catch (Exception e) {
            System.out.println("No history has been saved yet.");
        }
    }

    private void changePassword(User user) {
        app.changePassword(user, ask("Current password: "), ask("New password: "), ask("Confirm password: "));
        System.out.println("Password changed.");
    }

    private void show(List<String> lines) {
        if (lines.isEmpty()) System.out.println("Nothing to show right now.");
        else lines.forEach(System.out::println);
    }
}
