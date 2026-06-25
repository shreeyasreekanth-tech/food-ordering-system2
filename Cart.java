package model;

public class Cart {
    private int cartId;
    private int userId;
    private FoodItem foodItem;
    private int quantity;

    public Cart() {
    }

    public Cart(int cartId, int userId, FoodItem foodItem, int quantity) {
        this.cartId = cartId;
        this.userId = userId;
        this.foodItem = foodItem;
        this.quantity = quantity;
    }

    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public FoodItem getFoodItem() {
        return foodItem;
    }

    public void setFoodItem(FoodItem foodItem) {
        this.foodItem = foodItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return foodItem.getPrice() * quantity;
    }
}
