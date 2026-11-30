import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class OrderServiceImpl implements OrderService {
    private final List<Order> orders = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void addOrder(Order order) {
        orders.add(order);
        System.out.println("Đã thêm đơn hàng thành công!");
    }

    @Override
    public void printOrders() {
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
    public void updateOrder(String id) {
        for (Order order : orders) {
            try {
                System.out.print("Nhập tên khách hàng mới: ");
                String newCustomerName = scanner.nextLine();
                order.getCustomer().setName(newCustomerName);

                System.out.print("Nhập số lượng mới: ");
                int newQuantity = Integer.parseInt(scanner.nextLine());
                order.setQuantity(newQuantity);

                System.out.println("Cập nhật đơn hàng " + id + " thành công!");
                return;

            } catch (Exception e) {
                System.out.println("Khong tim thay don hang khi sua");
            }
        }
    }
        @Override
        public void deleteOrder (String id){
            for (int i = 0; i < orders.size(); i++) {
                try {
                    orders.remove(i);
                    System.out.println("Đã xóa đơn hàng " + id + " thành công!");
                    return;
                } catch (Exception e) {
                    System.out.println("Không tìm thấy đơn hàng có ID: " + id);
                }
            }
        }
    }
