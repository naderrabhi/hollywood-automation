package com.example.hollywood.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Product Detail Page
 */
public class ProductDetailPage {
    private WebDriver driver;

    private By addToCartButton = By.xpath("//button[@name='add-to-cart']");
    private By cartCounter = By.xpath("//input[@name='quantity']");
    private By cartSubtotal = By.cssSelector("#masthead > div.elementor.elementor-6289 > div.elementor-inner > div.elementor-section-wrap > div.elementor-section.elementor-top-section.elementor-element.elementor-element-7afe405.elementor-section-height-min-height.elementor-section-stretched.elementor-hidden-tablet.elementor-section-boxed.elementor-section-height-default.elementor-section-items-middle:nth-child(2) > div.elementor-container.elementor-column-gap-no > div.elementor-row > div.elementor-column.elementor-col-33.elementor-top-column.elementor-element.elementor-element-f61a5c3.elementor-hidden-tablet.elementor-hidden-phone:nth-child(3) > div.elementor-column-wrap.elementor-element-populated > div.elementor-widget-wrap > div.elementor-element.elementor-element-a082fc4.divider-header-group-action-yes.wishlist-style-content-style-1.cart-style-content-style-1.elementor-widget.elementor-widget-shopic-header-group > div.elementor-widget-container > div.elementor-header-group-wrapper > div.header-group-action > div.site-header-cart.menu:nth-child(2) > a.cart-contents > div.cart-style-2 > span.woocommerce-Price-amount.amount:nth-child(2)");

    public ProductDetailPage(WebDriver driver) {
        this.driver = driver;
    }

    public void clickAddToCart() {
        driver.findElement(addToCartButton).click();
    }

    public int getCartItemCount() {
        return Integer.parseInt(driver.findElement(cartCounter).getAttribute("value"));
    }

    public double getCartSubtotal() {
        String text = driver.findElement(cartSubtotal).getText(); // e.g., "2450,000DT"
        text = text.replace("DT", "").replace(",", ".").trim();
        return Double.parseDouble(text);
    }
}
