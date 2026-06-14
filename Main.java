import model.Expense;
import model.User;
import service.ExpenseService;
import service.UserService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final UserService USER_SERVICE = new UserService();
    private static final ExpenseService EXPENSE_SERVICE = new ExpenseService();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("          Expense Tracker");
        System.out.println("========================================");

        boolean running = true;
        while (running) {
            printPreLoginMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    register();
                    break;
                case 2:
                    User user = login();
                    if (user != null) {
                        runExpenseMenu(user);
                    }
                    break;
                case 3:
                    running = false;
                    System.out.println("Thank you for using Expense Tracker.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void printPreLoginMenu() {
        System.out.println();
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
    }

    private static void printPostLoginMenu(String username) {
        System.out.println();
        System.out.println("Logged in as: " + username);
        System.out.println("1. Add Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. View Expenses by Category");
        System.out.println("4. View Expenses by Date Range");
        System.out.println("5. Monthly Summary");
        System.out.println("6. Delete Expense");
        System.out.println("7. Total Spending");
        System.out.println("8. Logout");
    }

    private static void register() {
        System.out.print("Enter username: ");
        String username = SCANNER.nextLine();
        System.out.print("Enter password: ");
        String password = SCANNER.nextLine();

        if (USER_SERVICE.registerUser(username, password)) {
            System.out.println("Registration successful. You can now log in.");
        } else {
            System.out.println("Registration failed.");
        }
    }

    private static User login() {
        System.out.print("Enter username: ");
        String username = SCANNER.nextLine();
        System.out.print("Enter password: ");
        String password = SCANNER.nextLine();

        User user = USER_SERVICE.loginUser(username, password);
        if (user == null) {
            System.out.println("Login failed. Check your username and password.");
        } else {
            System.out.println("Login successful. Welcome, " + user.getUsername() + ".");
        }
        return user;
    }

    private static void runExpenseMenu(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            printPostLoginMenu(user.getUsername());
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addExpense(user.getUserId());
                    break;
                case 2:
                    printExpenses(EXPENSE_SERVICE.getAllExpenses(user.getUserId()));
                    break;
                case 3:
                    viewByCategory(user.getUserId());
                    break;
                case 4:
                    viewByDateRange(user.getUserId());
                    break;
                case 5:
                    monthlySummary(user.getUserId());
                    break;
                case 6:
                    deleteExpense();
                    break;
                case 7:
                    BigDecimal total = EXPENSE_SERVICE.getTotalSpending(user.getUserId());
                    System.out.printf("Total spending: %.2f%n", total);
                    break;
                case 8:
                    loggedIn = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addExpense(int userId) {
        printCategories();
        System.out.print("Enter category: ");
        String category = normalizeCategory(SCANNER.nextLine());
        BigDecimal amount = readAmount("Enter amount: ");
        System.out.print("Enter description: ");
        String description = SCANNER.nextLine();
        System.out.print("Enter date (yyyy-MM-dd): ");
        String date = SCANNER.nextLine();

        if (EXPENSE_SERVICE.addExpense(userId, category, amount, description, date)) {
            System.out.println("Expense added successfully.");
        } else {
            System.out.println("Expense was not added.");
        }
    }

    private static void viewByCategory(int userId) {
        printCategories();
        System.out.print("Enter category: ");
        String category = normalizeCategory(SCANNER.nextLine());
        printExpenses(EXPENSE_SERVICE.getByCategory(userId, category));
    }

    private static void viewByDateRange(int userId) {
        System.out.print("Enter from date (yyyy-MM-dd): ");
        String from = SCANNER.nextLine();
        System.out.print("Enter to date (yyyy-MM-dd): ");
        String to = SCANNER.nextLine();
        printExpenses(EXPENSE_SERVICE.getByDateRange(userId, from, to));
    }

    private static void monthlySummary(int userId) {
        int month = readInt("Enter month (1-12): ");
        int year = readInt("Enter year (yyyy): ");
        Map<String, BigDecimal> summary = EXPENSE_SERVICE.getMonthlySummary(userId, month, year);

        if (summary.isEmpty()) {
            System.out.println("No expenses found for this month.");
            return;
        }

        System.out.println("+-----------------+--------------+");
        System.out.println("| Category        | Total Amount |");
        System.out.println("+-----------------+--------------+");
        for (Map.Entry<String, BigDecimal> entry : summary.entrySet()) {
            System.out.printf("| %-15s | %12.2f |%n", entry.getKey(), entry.getValue());
        }
        System.out.println("+-----------------+--------------+");
        System.out.println("Monthly summary displayed successfully.");
    }

    private static void deleteExpense() {
        int expenseId = readInt("Enter expense ID to delete: ");
        if (EXPENSE_SERVICE.deleteExpense(expenseId)) {
            System.out.println("Expense deleted successfully.");
        } else {
            System.out.println("Expense was not deleted. Check the expense ID.");
        }
    }

    private static void printExpenses(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }

        System.out.println("+------+---------------+------------+------------------------------+------------+");
        System.out.println("| ID   | Category      | Amount     | Description                  | Date       |");
        System.out.println("+------+---------------+------------+------------------------------+------------+");
        for (Expense expense : expenses) {
            String description = expense.getDescription() == null ? "" : expense.getDescription();
            if (description.length() > 28) {
                description = description.substring(0, 25) + "...";
            }
            System.out.printf("| %-4d | %-13s | %10.2f | %-28s | %-10s |%n",
                    expense.getExpenseId(),
                    expense.getCategory(),
                    expense.getAmount(),
                    description,
                    expense.getDate());
        }
        System.out.println("+------+---------------+------------+------------------------------+------------+");
        System.out.println("Expenses displayed successfully.");
    }

    private static void printCategories() {
        System.out.println("Categories: Food, Travel, Shopping, Bills, Entertainment, Other");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine();
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static BigDecimal readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = SCANNER.nextLine();
            try {
                return new BigDecimal(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    private static String normalizeCategory(String category) {
        String trimmed = category == null ? "" : category.trim();
        if (trimmed.equalsIgnoreCase("food")) {
            return "Food";
        }
        if (trimmed.equalsIgnoreCase("travel")) {
            return "Travel";
        }
        if (trimmed.equalsIgnoreCase("shopping")) {
            return "Shopping";
        }
        if (trimmed.equalsIgnoreCase("bills")) {
            return "Bills";
        }
        if (trimmed.equalsIgnoreCase("entertainment")) {
            return "Entertainment";
        }
        if (trimmed.equalsIgnoreCase("other")) {
            return "Other";
        }
        return trimmed;
    }
}
