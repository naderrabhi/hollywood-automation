package com.example.hollywood.tests;

import com.example.hollywood.base.BaseTest;
import com.example.hollywood.pages.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Listeners(com.example.hollywood.listeners.TestListener.class)
public class HollywoodAutomationTests extends BaseTest {

    @Test(priority = 1)
    public void searchProductTest() {
        HomePage homePage = new HomePage(driver);
        homePage.searchProduct("Sony");

        String pageTitle = driver.getTitle();
        Assert.assertTrue(pageTitle.contains("Sony"), "Search result page title should contain 'Sony'");
    }

    @Test(priority = 2)
    public void addToCartTest() {
        CategoryPage categoryPage = new CategoryPage(driver);
        driver.get(driver.getCurrentUrl() + "product-category/camera-daction/"); // Navigate to Cameras category
        categoryPage.selectFirstProduct();

        ProductDetailPage productDetailPage = new ProductDetailPage(driver);
        productDetailPage.clickAddToCart();

        Assert.assertEquals(productDetailPage.getCartItemCount(), 1, "Cart should contain 1 item");
        Assert.assertTrue(productDetailPage.getCartSubtotal() > 0, "Cart subtotal should be greater than 0");
    }


    @Test(priority = 3, dataProvider = "quoteData")
    public void devisFormSubmissionTest(String name, String email, String phone, String message, boolean isPositive) {
        driver.get(driver.getCurrentUrl() + "devis-en-ligne");
        QuoteFormPage quoteFormPage = new QuoteFormPage(driver);
        quoteFormPage.fillForm(name, email, phone, message);
        quoteFormPage.submitForm();

        if (isPositive) {
            Assert.assertTrue(quoteFormPage.isSuccessMessageDisplayed(), "Success message should be displayed");
        } else {
            Assert.assertTrue(quoteFormPage.isErrorMessageDisplayed(), "Error message should be displayed");
        }
    }

    @DataProvider(name = "quoteData")
    public Object[][] quoteDataProvider() {
        return new Object[][] {
                {"John Doe", "john@example.com", "+21654987321", "Looking for a quote", true},   // Positive
                {"Jane Doe", "jane@example.com", "", "Incomplete data", false}                  // Negative
        };
    }

    @Test(priority = 4)
    public void categorySortByPriceTest() {
        // Navigate to category page (adjust slug if needed)
        driver.get(driver.getCurrentUrl() + "product-category/camera-daction/");
        CategoryPage categoryPage = new CategoryPage(driver);

        // Wait for the products container to be present
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        By productsContainer = By.cssSelector("ul.products, .products, .product-list");
        wait.until(ExpectedConditions.visibilityOfElementLocated(productsContainer));

        // Read prices before sorting (optional — we will rely on after-sort check)
        List<Double> before = categoryPage.getVisibleProductPrices();

        // Select "Sort by price: low to high" (value = "price")
        categoryPage.selectSortByValue("price");

        // Wait for the page to reload / DOM update; we can wait for the first product price to change OR simply wait for the products container to be refreshed.
        // Strategy: wait until at least one price differs or timeout.
        boolean changed = false;
        long start = System.currentTimeMillis();
        List<Double> after = new ArrayList<>();
        while (System.currentTimeMillis() - start < 8000) { // up to 8s
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            after = categoryPage.getVisibleProductPrices();
            if (!after.isEmpty() && !after.equals(before)) {
                changed = true;
                break;
            }
        }

        // If nothing changed (maybe page didn't reload), still try to assert order on current visible prices
        if (!changed) {
            after = categoryPage.getVisibleProductPrices();
        }

        // Validate we have at least 2 prices to compare ordering
        if (after.size() < 2) {
            // Not enough products visible to validate sorting — mark as inconclusive but fail to highlight test fragility
            Assert.fail("Not enough product prices found to validate sorting. Found: " + after.size());
        }

        // Check ascending order
        List<Double> sorted = new ArrayList<>(after);
        Collections.sort(sorted);

        Assert.assertEquals(after, sorted, "Products should be sorted by price in ascending order after selecting sort by 'price'. Found order: " + after);
    }

    @Test(priority = 5)
    public void addSearchedProductAndOpenCartSidebar() {
        String productToSearch = "DJI Osmo 360"; // <-- change if you want a different product name

        // 1) Search product from HomePage (re-uses your HomePage.searchProduct)
        HomePage homePage = new HomePage(driver);
        homePage.searchProduct(productToSearch);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // 2) Try to click first product that contains the search term in link or title
        // Use several possible selectors to find a product link in the results area
        By productLinksSelectors = By.cssSelector("ul.products li a, .products .product a, .product-item a");
        wait.until(ExpectedConditions.presenceOfElementLocated(productLinksSelectors));
        List<WebElement> links = driver.findElements(productLinksSelectors);

        WebElement chosen = null;
        for (WebElement l : links) {
            String text = (l.getText() == null ? "" : l.getText()).toLowerCase();
            String href = (l.getAttribute("href") == null ? "" : l.getAttribute("href")).toLowerCase();
            if (text.contains(productToSearch.toLowerCase()) || href.contains(productToSearch.toLowerCase().replaceAll("\\s+","-"))) {
                chosen = l;
                break;
            }
        }
        // fallback: choose first product link if no exact match found
        if (chosen == null && !links.isEmpty()) chosen = links.get(0);

        if (chosen == null) {
            Assert.fail("No product link found in search results for: " + productToSearch);
            return;
        }

        chosen.click();

        // 3) On product detail page: capture title and price, then add to cart
        ProductDetailPage productDetailPage = new ProductDetailPage(driver);
        // wait until the add-to-cart button is present
        By addToCartLocator = By.xpath("//button[@name='add-to-cart']");
        wait.until(ExpectedConditions.elementToBeClickable(addToCartLocator));

        // Read title and price (best-effort)
        String productTitle = "";
        try {
            WebElement titleEl = driver.findElement(By.cssSelector("h1.product_title, h1.entry-title, .product_title"));
            productTitle = titleEl.getText().trim();
        } catch (Exception ignored) { }

        String productPriceText = "";
        try {
            WebElement priceEl = driver.findElement(By.cssSelector(".woocommerce-Price-amount.amount, .price, .amount"));
            productPriceText = priceEl.getText().trim(); // e.g., "2450,000DT"
        } catch (Exception ignored) { }

        // Click add to cart
        productDetailPage.clickAddToCart();

        // 4) Click the header cart link (the element you provided)
        By headerCartLink = By.cssSelector("#masthead > div.elementor.elementor-6289 > div.elementor-inner > div.elementor-section-wrap > div.elementor-section.elementor-top-section.elementor-element.elementor-element-7afe405.elementor-section-height-min-height.elementor-section-stretched.elementor-hidden-tablet.elementor-section-boxed.elementor-section-height-default.elementor-section-items-middle:nth-child(2) > div.elementor-container.elementor-column-gap-no > div.elementor-row > div.elementor-column.elementor-col-33.elementor-top-column.elementor-element.elementor-element-f61a5c3.elementor-hidden-tablet.elementor-hidden-phone:nth-child(3) > div.elementor-column-wrap.elementor-element-populated > div.elementor-widget-wrap > div.elementor-element.elementor-element-a082fc4.divider-header-group-action-yes.wishlist-style-content-style-1.cart-style-content-style-1.elementor-widget.elementor-widget-shopic-header-group > div.elementor-widget-container > div.elementor-header-group-wrapper > div.header-group-action > div.site-header-cart.menu:nth-child(2) > a.cart-contents");
        wait.until(ExpectedConditions.elementToBeClickable(headerCartLink));
        driver.findElement(headerCartLink).click();

        // 5) Wait until the sidebar cart is visible (the exact element you gave)
        By cartSidebar = By.cssSelector("div.site-header-cart-side.active");
        wait.until(ExpectedConditions.visibilityOfElementLocated(cartSidebar));

        WebElement sidebar = driver.findElement(cartSidebar);

        // 6) Verify the mini-cart contains the product name (best-effort) and price
        // product name in mini cart item anchor / text
        boolean nameFound = false;
        try {
            List<WebElement> miniItems = sidebar.findElements(By.cssSelector("ul.woocommerce-mini-cart li.mini_cart_item, .woocommerce-mini-cart .mini_cart_item"));
            for (WebElement item : miniItems) {
                String itemText = item.getText().toLowerCase();
                if (!productTitle.isEmpty() && itemText.contains(productTitle.toLowerCase())) {
                    nameFound = true;
                    break;
                }
                if (itemText.contains(productToSearch.toLowerCase())) {
                    nameFound = true;
                    break;
                }
            }
        } catch (Exception ignored) { }

        // 7) Verify the price in mini-cart subtotal or the product quantity line
        boolean priceFound = false;
        String sidebarSubtotalText = "";
        try {
            WebElement subtotal = sidebar.findElement(By.cssSelector(".woocommerce-mini-cart__total.total, .woocommerce-mini-cart__total .amount, .woocommerce-mini-cart__total"));
            sidebarSubtotalText = subtotal.getText();
            // normalize numbers and compare numeric value
            double expected = parsePriceToDouble(productPriceText);
            double actual = parsePriceToDouble(sidebarSubtotalText);
            // allow small tolerance, but for single item expected == actual
            if (expected > 0 && Math.abs(expected - actual) < 0.01) {
                priceFound = true;
            } else if (sidebarSubtotalText.toLowerCase().contains(productPriceText.toLowerCase().replaceAll("\\s+",""))) {
                priceFound = true;
            }
        } catch (Exception ignored) {
            // alternative: check the product line price in the mini-cart item quantity span
            try {
                List<WebElement> itemPrices = sidebar.findElements(By.cssSelector("ul.woocommerce-mini-cart .quantity, ul.woocommerce-mini-cart .woocommerce-Price-amount.amount, .mini_cart_item .woocommerce-Price-amount"));
                for (WebElement p : itemPrices) {
                    double val = parsePriceToDouble(p.getText());
                    double expected = parsePriceToDouble(productPriceText);
                    if (expected > 0 && Math.abs(expected - val) < 0.01) {
                        priceFound = true;
                        break;
                    }
                }
            } catch (Exception ignored2) {}
        }

        // Final assertions
        Assert.assertTrue(nameFound, "Mini-cart sidebar should contain the product name or search term. productTitle='" + productTitle + "', searchTerm='" + productToSearch + "'");
        Assert.assertTrue(priceFound, "Mini-cart sidebar should display the product price or matching subtotal. productPriceText='" + productPriceText + "', sidebarSubtotal='" + sidebarSubtotalText + "'");
    }

     private double parsePriceToDouble(String priceText) {
        if (priceText == null) return 0.0;
        String txt = priceText.replace("\u00A0", "")  // nbsp
                .replace("DT", "")
                .replace("dt", "")
                .replace("TND", "")
                .replace("tnd", "")
                .replace("Subtotal:", "")
                .replace("Subtotal", "")
                .trim();
        // remove currency symbols and letters
        txt = txt.replaceAll("[^0-9,\\.\\-]", "");
        if (txt.isEmpty()) return 0.0;
        // unify decimal separator: if contains both '.' and ',' assume '.' decimal else replace ',' with '.'
        if (txt.contains(",") && !txt.contains(".")) {
            txt = txt.replace(",", ".");
        } else if (txt.contains(",") && txt.contains(".")) {
            // remove thousand separators — heuristics: if comma has length 3 separated parts, remove commas
            txt = txt.replace(",", "");
        }
        try {
            return Double.parseDouble(txt);
        } catch (NumberFormatException e) {
            return 0.0;
        }}


    @Test(priority = 6)
    public void addToWishlistAndVerifyTest() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        Actions actions = new Actions(driver);

        // 1️⃣ Navigate to category page
        driver.get("https://hollywood.tn/product-category/camera-daction/");

        // 2️⃣ Hover on first product to reveal buttons
        WebElement firstProduct = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("li.product:first-child .product-block")
        ));
        actions.moveToElement(firstProduct).perform();

        // 3️⃣ Click "Ajouter à la liste de souhaits"
        WebElement wishlistBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("li.product:first-child .woosw-btn")
        ));
        wishlistBtn.click();

        // 4️⃣ Wait for wishlist popup
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".woosw-popup-content")
        ));

        // 5️⃣ Click "Continuer vos achats"
        WebElement continueShoppingBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".woosw-popup-close")
        ));
        continueShoppingBtn.click();

        // 6️⃣ Click on the wishlist icon in header
        WebElement wishlistIcon = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".site-header-wishlist a.header-wishlist")
        ));
        wishlistIcon.click();

        // 7️⃣ Wait for "Liste de Souhaits" page to load
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[contains(text(), 'Liste de Souhaits')]")
        ));

        // 8️⃣ Verify that the same product exists in the wishlist
        WebElement wishlistItem = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("tr.woosw-item")
        ));

        String productName = wishlistItem.findElement(By.cssSelector(".woosw-item--name a")).getText();
        String productPrice = wishlistItem.findElement(By.cssSelector(".woosw-item--price")).getText();

        Assert.assertTrue(productName.contains("DJI Osmo 360"),
                "The wishlist should contain DJI Osmo 360");

        Assert.assertTrue(productPrice.contains("2450"),
                "The product price in wishlist should be correct");
    }

    @Test(priority = 7)
    public void addAndRemoveItemFromCartTest() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // 1️⃣ Navigate to category and add first product
        driver.get(driver.getCurrentUrl() + "product-category/camera-daction/");
        CategoryPage categoryPage = new CategoryPage(driver);
        categoryPage.selectFirstProduct();

        ProductDetailPage productDetailPage = new ProductDetailPage(driver);
        productDetailPage.clickAddToCart();

        // Wait for WooCommerce notice confirming addition
        WebElement addNotice = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".woocommerce-message")
        ));
        Assert.assertTrue(addNotice.getText().contains("added"), "Product was not added to cart.");

        // 2️⃣ Open cart sidebar
        driver.findElement(By.cssSelector("#masthead > div.elementor.elementor-6289 > div.elementor-inner > div.elementor-section-wrap > div.elementor-section.elementor-top-section.elementor-element.elementor-element-7afe405.elementor-section-height-min-height.elementor-section-stretched.elementor-hidden-tablet.elementor-section-boxed.elementor-section-height-default.elementor-section-items-middle:nth-child(2) > div.elementor-container.elementor-column-gap-no > div.elementor-row > div.elementor-column.elementor-col-33.elementor-top-column.elementor-element.elementor-element-f61a5c3.elementor-hidden-tablet.elementor-hidden-phone:nth-child(3) > div.elementor-column-wrap.elementor-element-populated > div.elementor-widget-wrap > div.elementor-element.elementor-element-a082fc4.divider-header-group-action-yes.wishlist-style-content-style-1.cart-style-content-style-1.elementor-widget.elementor-widget-shopic-header-group > div.elementor-widget-container > div.elementor-header-group-wrapper > div.header-group-action > div.site-header-cart.menu:nth-child(2) > a.cart-contents")).click();

        // Wait until cart sidebar is visible
        WebElement cartSidebar = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("div.site-header-cart-side.active")
        ));

        // 3️⃣ Remove the item from cart
        WebElement removeBtn = driver.findElement(By.xpath("(//a[@aria-label='Remove this item'])[3]"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", removeBtn);
        try { Thread.sleep(500); } catch (InterruptedException ignored) {} // give it a short delay to settle
        removeBtn.click();


        // 5️⃣ Verify the cart is empty
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("(//p[@class='woocommerce-mini-cart__empty-message'])[3]")
        ));

        WebElement emptyMessage = driver.findElement(By.xpath("(//p[@class='woocommerce-mini-cart__empty-message'])[3]"));
        //Assert.assertTrue(emptyMessage.isDisplayed(), "Cart should be empty after removing the item.");
        Assert.assertEquals(emptyMessage.getText(), "Votre panier est vide.", "Empty cart message mismatch.");
    }
}