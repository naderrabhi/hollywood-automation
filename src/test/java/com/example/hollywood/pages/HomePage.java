package com.example.hollywood.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Home Page
 */
public class HomePage {
    private WebDriver driver;

    private By searchBox = By.id("woocommerce-product-search-field-0");
    private By searchButton = By.xpath("//button[@value='Search']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void searchProduct(String productName) {
        driver.findElement(searchBox).sendKeys(productName);
        driver.findElement(searchButton).click();
    }
}
