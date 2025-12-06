package com.example.hollywood.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page Object to interact with search results / no-results indicator.
 */
public class SearchResultsPage {
    private WebDriver driver;

    // container of products
    private By productsContainer = By.cssSelector(".products, .product-list, .products.columns, ul.products");
    private By productItem = By.cssSelector(".product, .product-item, li.product, .product-block");
    private By noResultsMessage = By.cssSelector(".woocommerce-info, .no-products, .no-results, .search-no-results");

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean hasResults() {
        try {
            WebElement container = driver.findElement(productsContainer);
            List<WebElement> items = container.findElements(productItem);
            if (!items.isEmpty()) return true;
        } catch (Exception ignored) { }
        // fallback: check product items globally
        try {
            List<WebElement> items = driver.findElements(productItem);
            return !items.isEmpty();
        } catch (Exception ignored) { }
        return false;
    }

    public boolean hasNoResultsMessage() {
        try {
            WebElement msg = driver.findElement(noResultsMessage);
            String text = msg.getText().trim().toLowerCase();
            return text.length() > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
