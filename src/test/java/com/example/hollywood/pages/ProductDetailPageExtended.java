package com.example.hollywood.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Extended Product Detail Page helper with robust selectors for title, price and image.
 */
public class ProductDetailPageExtended {
    private WebDriver driver;

    private By productTitle = By.cssSelector("h1.product_title, h1.entry-title, .product_title");
    private By productPrice = By.cssSelector(".woocommerce-Price-amount, .price, .product-price, .amount");
    private By productImage = By.cssSelector(".woocommerce-product-gallery__image img, .product img, .gallery img");

    public ProductDetailPageExtended(WebDriver driver) {
        this.driver = driver;
    }

    public String getProductTitle() {
        try {
            WebElement el = driver.findElement(productTitle);
            return el.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public String getProductPriceText() {
        try {
            WebElement el = driver.findElement(productPrice);
            return el.getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isProductImageDisplayed() {
        try {
            WebElement el = driver.findElement(productImage);
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
