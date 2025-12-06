package com.example.hollywood.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for Quote Form
 */
public class QuoteFormPage {
    private WebDriver driver;

    private By nameField = By.xpath("//input[@name='wpforms[fields][0]']");
    private By emailField = By.xpath("//input[@name='wpforms[fields][2]']");
    private By phoneField = By.xpath("//input[@name='wpf-temp-wpforms[fields][3]']");
    private By messageField = By.xpath("//textarea[@name='wpforms[fields][4]']");
    private By submitButton = By.id("wpforms-submit-3002");
    private By successMessage = By.id("wpforms-confirmation-3002");
    private By errorMessage = By.xpath("//label[text()='Ce champ est nécessaire']");

    public QuoteFormPage(WebDriver driver) {
        this.driver = driver;
    }

    public void fillForm(String name, String email, String phone, String message) {
        driver.findElement(nameField).clear();
        driver.findElement(nameField).sendKeys(name);

        driver.findElement(emailField).clear();
        driver.findElement(emailField).sendKeys(email);

        driver.findElement(phoneField).clear();
        driver.findElement(phoneField).sendKeys(phone);

        driver.findElement(messageField).clear();
        driver.findElement(messageField).sendKeys(message);

        try {
            Thread.sleep(30000); // wait 30 sec for manual CAPTCHA
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void submitForm() {
        driver.findElement(submitButton).click();
    }

    public boolean isSuccessMessageDisplayed() {
        return driver.findElement(successMessage).isDisplayed();
    }

    public boolean isErrorMessageDisplayed() {
        return driver.findElement(errorMessage).isDisplayed();
    }
}
