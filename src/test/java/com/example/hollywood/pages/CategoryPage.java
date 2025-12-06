package com.example.hollywood.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for Category Listing Page
 */
public class CategoryPage {
    private WebDriver driver;

    private By firstProduct = By.xpath("//ul[@class='products columns-3']//li[1]");
    private By sortSelect = By.cssSelector("form.woocommerce-ordering select.orderby");
    private By productPriceElements = By.cssSelector("ul.products li .price, ul.products li .woocommerce-Price-amount, ul.products li .product .price, ul.products li span.price");

    public CategoryPage(WebDriver driver) {
        this.driver = driver;
    }

    public void selectFirstProduct() {
        driver.findElement(firstProduct).click();
    }

    public void selectSortByValue(String value) {
        WebElement selectEl = driver.findElement(sortSelect);
        Select select = new Select(selectEl);
        select.selectByValue(value);
    }

    public List<Double> getVisibleProductPrices() {
        List<Double> prices = new ArrayList<>();
        List<WebElement> els = driver.findElements(productPriceElements);
        for (WebElement e : els) {
            try {
                String text = e.getText();
                if (text == null || text.trim().isEmpty()) continue;
                // Keep only digits, dots and commas and minus sign
                // Replace common thousands separators (space, non-breaking space) with empty and comma decimal to dot
                text = text.replace("\u00A0", "") // non-breaking space
                        .replace(" ", "")
                        .replace("DT", "")
                        .replace("dt", "")
                        .replace("TND", "")
                        .replace("tnd", "")
                        .trim();
                // if it contains comma and dot, assume dot decimal and comma thousands (rare) -> remove commas
                if (text.matches(".*\\d[.,]\\d.*")) {
                    // unify comma -> dot
                    text = text.replace(",", ".");
                } else {
                    text = text.replace(",", ".");
                }
                // remove any non-digit/non-dot chars
                text = text.replaceAll("[^0-9.\\-]", "");
                if (text.isEmpty()) continue;
                double v = Double.parseDouble(text);
                prices.add(v);
            } catch (Exception ignore) {
                // skip unparsable entries
            }
        }
        return prices;
    }

    public String getCategoryTitle() {
        return driver.getTitle();
    }
}
