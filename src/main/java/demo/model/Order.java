package demo.model;
public record Order(long id, String owner, String item, int quantity, Product product) {
    public record Product(String name) {}
    public static Order migrate(long id, String owner, String item, int quantity) {
        return new Order(id, owner, item, quantity, new Product(item));
    }
    public static Order create(long id, String owner, Product product, int quantity) {
        return new Order(id, owner, product.name(), quantity, product);
    }
}
