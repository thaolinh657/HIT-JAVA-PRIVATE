public class GeneralProduct extends Product{
    @Override
    public boolean isExpensive() {
        return getPrice() > 10000;
    }

    public GeneralProduct(String id, String name, double price, int stock) {
        super(id, name, price, stock);
    }

}
