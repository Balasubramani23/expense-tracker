package dao;

import model.Expense;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExpenseDAO {
    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (user_id, category, amount, description, date) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, expense.getUserId());
            statement.setString(2, expense.getCategory());
            statement.setBigDecimal(3, expense.getAmount());
            statement.setString(4, expense.getDescription());
            statement.setDate(5, expense.getDate());

            int affectedRows = statement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        expense.setExpenseId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Database error while adding expense: " + e.getMessage());
        }

        return false;
    }

    public List<Expense> getAllExpenses(int userId) {
        String sql = "SELECT expense_id, user_id, category, amount, description, date, created_at FROM expenses WHERE user_id = ? ORDER BY date DESC, expense_id DESC";
        List<Expense> expenses = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    expenses.add(mapExpense(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while fetching expenses: " + e.getMessage());
        }

        return expenses;
    }

    public List<Expense> getByCategory(int userId, String category) {
        String sql = "SELECT expense_id, user_id, category, amount, description, date, created_at FROM expenses WHERE user_id = ? AND category = ? ORDER BY date DESC, expense_id DESC";
        List<Expense> expenses = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, category);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    expenses.add(mapExpense(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while fetching expenses by category: " + e.getMessage());
        }

        return expenses;
    }

    public List<Expense> getByDateRange(int userId, String from, String to) {
        String sql = "SELECT expense_id, user_id, category, amount, description, date, created_at FROM expenses WHERE user_id = ? AND date BETWEEN ? AND ? ORDER BY date DESC, expense_id DESC";
        List<Expense> expenses = new ArrayList<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(from));
            statement.setDate(3, Date.valueOf(to));

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    expenses.add(mapExpense(resultSet));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while fetching expenses by date range: " + e.getMessage());
        }

        return expenses;
    }

    public Map<String, BigDecimal> getMonthlySummary(int userId, int month, int year) {
        String sql = "SELECT category, SUM(amount) AS total FROM expenses WHERE user_id = ? AND MONTH(date) = ? AND YEAR(date) = ? GROUP BY category ORDER BY category";
        Map<String, BigDecimal> summary = new LinkedHashMap<>();

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, month);
            statement.setInt(3, year);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    summary.put(resultSet.getString("category"), resultSet.getBigDecimal("total"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while generating monthly summary: " + e.getMessage());
        }

        return summary;
    }

    public boolean deleteExpense(int expenseId) {
        String sql = "DELETE FROM expenses WHERE expense_id = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, expenseId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Database error while deleting expense: " + e.getMessage());
        }

        return false;
    }

    public BigDecimal getTotalSpending(int userId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM expenses WHERE user_id = ?";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal("total");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while calculating total spending: " + e.getMessage());
        }

        return BigDecimal.ZERO;
    }

    private Expense mapExpense(ResultSet resultSet) throws SQLException {
        return new Expense(
                resultSet.getInt("expense_id"),
                resultSet.getInt("user_id"),
                resultSet.getString("category"),
                resultSet.getBigDecimal("amount"),
                resultSet.getString("description"),
                resultSet.getDate("date"),
                resultSet.getTimestamp("created_at")
        );
    }
}
