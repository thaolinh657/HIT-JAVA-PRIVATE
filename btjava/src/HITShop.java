import java.util.Scanner;

public class HITShop {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ProductService productService = new ProductServiceImpl();
        OrderService orderService = new OrderServiceImpl();

        int choice = -1;
        do {
            System.out.println("\n===== HITSHOP - QUẢN LÝ ĐƠN HÀNG =====");
            System.out.println("1. Thêm đơn hàng");
            System.out.println("2. Xem danh sách đơn hàng");
            System.out.println("3. Sửa đơn hàng theo ID");
            System.out.println("4. Xóa đơn hàng theo ID");
            System.out.println("5. Kiểm tra sản phẩm có đắt không");
            System.out.println("6. Thanh toán đơn hàng");
            System.out.println("0. Thoát");
            System.out.print("Chọn chức năng: ");

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = -1;
                System.out.println("Lựa chọn phải là số nguyên.");
                continue;
            }

            switch (choice) {
                case 1:
                    try {
                        addNewOrder(scanner, productService, orderService);
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 2:
                    orderService.printOrders();
                    break;
                case 3:
                    System.out.print("Nhập ID đơn hàng cần sửa: ");
                    String updateId = scanner.nextLine();
                    try {
                        orderService.updateOrder(updateId);
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 4:
                    System.out.print("Nhập ID đơn hàng cần xóa: ");
                    String deleteId = scanner.nextLine();
                    try {
                        orderService.deleteOrder(deleteId);
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 5:
                    checkProductPrice(scanner, productService);
                    break;
                case 6:
                    payOrder(scanner);
                    break;
                case 0:
                    System.out.println("Đã thoát chương trình HitShop.");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
            }
        } while (choice != 0);

        scanner.close();
    }

    private static void addNewOrder(Scanner scanner, ProductService productService, OrderService orderService) {
        System.out.print("Nhập ID đơn hàng: ");
        String orderId = scanner.nextLine();

        System.out.print("Nhập ID khách hàng: ");
        String customerId = scanner.nextLine();
        System.out.print("Nhập tên khách hàng: ");
        String customerName = scanner.nextLine();
        System.out.print("Nhập SĐT khách hàng: ");
        String customerPhone = scanner.nextLine();
        Customer customer = new Customer(customerId, customerName, customerPhone);

        System.out.print("Chọn loại sản phẩm (1. Thông thường | 2. Sách | 3. Bánh): ");
        int type = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Nhập ID sản phẩm: ");
        String productId = scanner.nextLine();
        System.out.print("Nhập tên sản phẩm: ");
        String productName = scanner.nextLine();
        System.out.print("Nhập giá sản phẩm: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Nhập số lượng tồn kho: ");
        int stock = Integer.parseInt(scanner.nextLine().trim());

        Product product;
        if (type == 2) {
            System.out.print("Nhập tác giả: ");
            String author = scanner.nextLine();
            product = new Book(productId, productName, price, stock, author);
        } else if (type == 3) {
            System.out.print("Nhập thương hiệu: ");
            String brand = scanner.nextLine();
            product = new Cake(productId, productName, price, stock, brand);
        } else {
            product = new GeneralProduct(productId, productName, price, stock);
        }

        System.out.print("Nhập số lượng mua: ");
        int quantity = Integer.parseInt(scanner.nextLine().trim());

        productService.addProduct(product);
        Order order = new Order(orderId, customer, product, quantity);
        orderService.addOrder(order);
    }

    private static void checkProductPrice(Scanner scanner, ProductService productService) {
        System.out.print("Nhập ID sản phẩm cần kiểm tra: ");
        String productId = scanner.nextLine();
        try {
            Product product = productService.findById(productId);
            if (product.isExpensive()) {
                System.out.println("Sản phẩm \"" + product.getName() + "\" là ĐẮT.");
            } else {
                System.out.println("Sản phẩm \"" + product.getName() + "\" là KHÔNG ĐẮT.");
            }
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void payOrder(Scanner scanner) {
        System.out.print("Nhập ID đơn hàng cần thanh toán: ");
        String orderId = scanner.nextLine();

        System.out.println("Chọn phương thức thanh toán:");
        System.out.println("1. MoMo");
        System.out.println("2. HITBank");
        System.out.print("Lựa chọn: ");
        int method = Integer.parseInt(scanner.nextLine().trim());

        PaymentService paymentService;
        if (method == 1) {
            paymentService = new MomoPaymentService();
        } else if (method == 2) {
            paymentService = new BankPaymentService();
        } else {
            System.out.println("Phương thức thanh toán không hợp lệ.");
            return;
        }

        paymentService.pay(orderId);
    }
}