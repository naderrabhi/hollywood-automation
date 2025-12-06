package com.example.hollywood.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object for Cart Page actions and verifications
 */
public class CartPage {
    private WebDriver driver;

    private By cartItems = By.cssSelector(".cart_item, .woocommerce-cart-form__cart-item, tr.cart_item");
    private By quantityInput = By.cssSelector("input.qty, input[name*='quantity']");
    private By updateCartButton = By.cssSelector("button[name='update_cart'], button.update_cart, input[name='update_cart']");
    private By removeItemButtons = By.cssSelector("a.remove, .remove, button.remove");
    private By cartEmptyMessage = By.cssSelector(".cart-empty, .woocommerce-info, .cart-empty.woocommerce, .no-products");

    // header cart count (for quick check)
    private By headerCartCount = By.cssSelector(".cart-contents .count, .header-cart .count, .mini-cart-count");

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    public int getCartItemCount() {
        try {
            List<WebElement> items = driver.findElements(cartItems);
            return items.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public String getHeaderCartCountText() {
        try {
            return driver.findElement(headerCartCount).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public void updateFirstItemQuantity(int newQty) {
        try {
            WebElement qty = driver.findElement(quantityInput);
            qty.clear();
            qty.sendKeys(String.valueOf(newQty));
            List<WebElement> updateBtns = driver.findElements(updateCartButton);
            if (!updateBtns.isEmpty()) {
                updateBtns.get(0).click();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to update quantity: " + e.getMessage(), e);
        }
    }

    public void removeFirstItem() {
        try {
            List<WebElement> removes = driver.findElements(removeItemButtons);
            if (!removes.isEmpty()) removes.get(0).click();
        } catch (Exception e) {
            throw new RuntimeException("Failed to remove item: " + e.getMessage(), e);
        }
    }

    public boolean isCartEmptyMessageDisplayed() {
        try {
            WebElement el = driver.findElement(cartEmptyMessage);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
