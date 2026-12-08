import java.sql.SQLException;
import java.util.List;

public class OrderServiceImpl implements OrderService {
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    public void addOrder(Order order) throws SQLException {
        if (order == null) {
            throw new IllegalArgumentException("Đơn hàng không được null!");
        }
        orderDAO.addOrder(order);
        System.out.println("Đã thêm đơn hàng thành công!");
    }

    @Override
    public void printOrders() throws SQLException {
        List<Order> orders = orderDAO.findAll();
        if (orders.isEmpty()) {
            System.out.println("Danh sách đơn hàng trống.");
            return;
        }
        System.out.println("===== DANH SÁCH ĐƠN HÀNG =====");
        for (Order order : orders) {
            System.out.println(order);
        }
    }

    @Override
    public void updateOrder(String id) throws SQLException {
        Order order = orderDAO.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng có ID: " + id);
        }
        HITShop.updateOrderDetails(order);
        orderDAO.updateOrder(id, order);
        System.out.println("Cập nhật đơn hàng " + id + " thành công!");
    }

    @Override
    public void deleteOrder(String id) throws SQLException {
        orderDAO.deleteOrder(id);
        System.out.println("Đã xóa đơn hàng " + id + " thành công!");
    }

    @Override
    public List<Order> getOrders() throws SQLException {
        return orderDAO.findAll();
    }
}