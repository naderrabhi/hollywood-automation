package com.example.hollywood.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for header actions: open cart sidebar, open wishlist, read mini-cart subtotal/count.
 * Centralise les sélecteurs du header pour éviter la duplication des longs CSS selectors.
 */
public class HeaderPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Selector plus compact / tolérant pour le lien du panier dans l'en-tête
    private By headerCartLink = By.cssSelector("a.cart-contents, .site-header-cart a.cart-contents, .header-group-action .cart-contents");
    private By cartSidebar = By.cssSelector("div.site-header-cart-side, div.site-header-cart-side.active, .site-header-cart-side.active");
    private By miniCartSubtotal = By.cssSelector(".woocommerce-mini-cart__total .amount, .woocommerce-mini-cart__total, .mini-cart .total .amount");
    private By headerWishlistLink = By.cssSelector(".site-header-wishlist a.header-wishlist, a.header-wishlist");

    public HeaderPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    /**
     * Clicks header cart link and waits for sidebar
     */
    public void openCartSidebar() {
        wait.until(ExpectedConditions.elementToBeClickable(headerCartLink)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartSidebar));
    }

    /**
     * Returns the sidebar WebElement (assumes it's visible)
     */
    public WebElement getCartSidebarElement() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartSidebar));
        return driver.findElement(cartSidebar);
    }

    /**
     * Read mini-cart subtotal text if present.
     */
    public String getMiniCartSubtotalText() {
        try {
            WebElement sidebar = getCartSidebarElement();
            WebElement subtotal = sidebar.findElement(miniCartSubtotal);
            return subtotal.getText().trim();
        } catch (Exception e) {
            // fallback: try global selector
            try {
                return driver.findElement(miniCartSubtotal).getText().trim();
            } catch (Exception ex) {
                return "";
            }
        }
    }

    /**
     * Open wishlist page
     */
    public void openWishlist() {
        wait.until(ExpectedConditions.elementToBeClickable(headerWishlistLink)).click();
    }
}
