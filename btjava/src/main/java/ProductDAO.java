import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public void addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (id, name, price, stock, type, author, brand) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, product.getId());
            ps.setString(2, product.getName());
            ps.setDouble(3, product.getPrice());
            ps.setInt(4, product.getStock());

            if (product instanceof Book) {
                ps.setString(5, "BOOK");
                ps.setString(6, ((Book) product).getAuthor());
                ps.setNull(7, Types.VARCHAR);
            } else if (product instanceof Cake) {
                ps.setString(5, "CAKE");
                ps.setNull(6, Types.VARCHAR);
                ps.setString(7, ((Cake) product).getBrand());
            } else {
                ps.setString(5, "GENERAL");
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            }

            ps.executeUpdate();
        }
    }

    public Product findById(String id) throws SQLException {
        String sql = "SELECT id, name, price, stock, type, author, brand FROM products WHERE id = ?";
        try (Connection conn = DbConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        }
        return null;
    }

    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT id, name, price, stock, type, author, brand FROM products ORDER BY id ASC";
        try (Connection conn = DbConnection.open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
        return products;
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        int stock = rs.getInt("stock");
        String type = rs.getString("type");

        if ("BOOK".equalsIgnoreCase(type)) {
            String author = rs.getString("author");
            return new Book(id, name, price, stock, author);
        } else if ("CAKE".equalsIgnoreCase(type)) {
            String brand = rs.getString("brand");
            return new Cake(id, name, price, stock, brand);
        } else {
            return new GeneralProduct(id, name, price, stock);
        }
    }
}