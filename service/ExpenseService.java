package service;

import dao.ExpenseDAO;
import model.Expense;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Map;

public class ExpenseService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

    private final ExpenseDAO expenseDAO;

    public ExpenseService() {
        this.expenseDAO = new ExpenseDAO();
    }

    public boolean addExpense(int userId, String category, BigDecimal amount, String description, String dateText) {
        if (!isValidCategory(category)) {
            System.out.println("Invalid category. Choose Food, Travel, Shopping, Bills, Entertainment, or Other.");
            return false;
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Amount must be greater than 0.");
            return false;
        }

        LocalDate localDate = parseDate(dateText);
        if (localDate == null) {
            return false;
        }

        Expense expense = new Expense(userId, category, amount, description, Date.valueOf(localDate));
        return expenseDAO.addExpense(expense);
    }

    public List<Expense> getAllExpenses(int userId) {
        return expenseDAO.getAllExpenses(userId);
    }

    public List<Expense> getByCategory(int userId, String category) {
        if (!isValidCategory(category)) {
            System.out.println("Invalid category. Choose Food, Travel, Shopping, Bills, Entertainment, or Other.");
            return List.of();
        }

        return expenseDAO.getByCategory(userId, category);
    }

    public List<Expense> getByDateRange(int userId, String from, String to) {
        LocalDate fromDate = parseDate(from);
        LocalDate toDate = parseDate(to);

        if (fromDate == null || toDate == null) {
            return List.of();
        }

        if (fromDate.isAfter(toDate)) {
            System.out.println("From date cannot be after to date.");
            return List.of();
        }

        return expenseDAO.getByDateRange(userId, fromDate.toString(), toDate.toString());
    }

    public Map<String, BigDecimal> getMonthlySummary(int userId, int month, int year) {
        if (month < 1 || month > 12) {
            System.out.println("Month must be between 1 and 12.");
            return Map.of();
        }

        if (year < 1000 || year > 9999) {
            System.out.println("Year must be a four-digit year.");
            return Map.of();
        }

        return expenseDAO.getMonthlySummary(userId, month, year);
    }

    public boolean deleteExpense(int expenseId) {
        if (expenseId <= 0) {
            System.out.println("Expense ID must be a positive number.");
            return false;
        }

        return expenseDAO.deleteExpense(expenseId);
    }

    public BigDecimal getTotalSpending(int userId) {
        return expenseDAO.getTotalSpending(userId);
    }

    private LocalDate parseDate(String dateText) {
        try {
            return LocalDate.parse(dateText, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use yyyy-MM-dd.");
            return null;
        }
    }

    private boolean isValidCategory(String category) {
        return "Food".equals(category)
                || "Travel".equals(category)
                || "Shopping".equals(category)
                || "Bills".equals(category)
                || "Entertainment".equals(category)
                || "Other".equals(category);
    }
}
