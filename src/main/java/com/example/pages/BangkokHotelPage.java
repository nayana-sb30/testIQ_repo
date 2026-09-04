package com.example.pages;

import java.time.Duration;
import java.util.logging.Logger;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class BangkokHotelPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Logger log = Logger.getLogger(BangkokHotelPage.class.getName());

    public BangkokHotelPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public boolean isAt() {
        String url = driver.getCurrentUrl();
        String title = driver.getTitle() != null ? driver.getTitle() : "";
        log.info("Validating Bangkok page. URL: " + url + " | Title: " + title);
        boolean urlOk = url.contains("/en/bangkok/chao-phraya-river");
        boolean titleOk = title.contains("Mandarin Oriental, Bangkok") || title.contains("Chao Phraya River");
        return urlOk && titleOk;
    }
}
