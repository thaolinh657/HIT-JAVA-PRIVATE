package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TaskJdbc {

    public static boolean add(Connection connection, Task task) throws SQLException {
        String sql = "INSERT INTO tasks(id, title, done) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, task.getId());
            statement.setString(2, task.getTitle());
            statement.setBoolean(3, task.isDone());
            return statement.executeUpdate() == 1;
        }
    }

    public static List<Task> findAll(Connection connection) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT id, title, done FROM tasks ORDER BY id";

        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                tasks.add(new Task(
                        result.getString("id"),
                        result.getString("title"),
                        result.getBoolean("done")
                ));
            }
        }
        return tasks;
    }

    public static Task findById(Connection connection, String id) throws SQLException {
        String sql = "SELECT id, title, done FROM tasks WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Task(
                            result.getString("id"),
                            result.getString("title"),
                            result.getBoolean("done")
                    );
                }
                return null;
            }
        }
    }
    public static boolean markDone(Connection connection, String id) throws SQLException {
        String sql = "UPDATE tasks SET done = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, true);
            statement.setString(2, id);
            return statement.executeUpdate() == 1;
        }
    }

    public static boolean deleteById(Connection connection, String id) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}