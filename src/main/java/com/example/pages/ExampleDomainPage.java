package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ExampleDomainPage extends BasePage {

    private final By headingH1 = By.xpath("//h1[normalize-space()='Example Domain']");

    public ExampleDomainPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAt() {
        // The Browser-use run shows title "Example Domain" for https://example.com/login
        boolean titleOk = driver.getTitle() != null && driver.getTitle().contains("Example Domain");
        boolean headingOk = isPresentAndVisible(headingH1);
        log.info("ExampleDomainPage - titleOk=" + titleOk + ", headingOk=" + headingOk + ", url=" + driver.getCurrentUrl());
        return titleOk && headingOk;
    }

    public String getHeadingText() {
        return waitVisible(headingH1).getText();
    }
}
