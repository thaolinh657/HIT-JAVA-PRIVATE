package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/shop_db";
        String username = "root";
        String password = "12345678";
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            // 1. Thêm T01 và T02 (chưa hoàn thành)
            System.out.println("Thêm T01: " + TaskJdbc.add(connection, new Task("T01", "Ôn tập JDBC", false)));
            System.out.println("Thêm T02: " + TaskJdbc.add(connection, new Task("T02", "Viết báo cáo", false)));
            printTask(TaskJdbc.findById(connection, "T01"), "T01");
            printTask(TaskJdbc.findById(connection, "T99"), "T99");

            System.out.println("Đánh dấu hoàn thành T01: " + TaskJdbc.markDone(connection, "T01"));
            System.out.println("Xóa T02: " + TaskJdbc.deleteById(connection, "T02"));

            System.out.println("--- Danh sách công việc hiện tại ---");
            List<Task> tasks = TaskJdbc.findAll(connection);
            for (Task task : tasks) {
                System.out.println(task);
            }
        } catch (SQLException e) {
            System.out.println("Thao tác thất bại: " + e.getMessage());
        }
    }

    private static void printTask(Task task, String id) {
        if (task == null) {
            System.out.println("Không tìm thấy " + id);
        } else {
            System.out.println("Tìm thấy: " + task);
        }
    }
}