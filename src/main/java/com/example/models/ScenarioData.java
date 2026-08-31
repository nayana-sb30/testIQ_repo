package com.example.models;

public class ScenarioData {
    private String cookieBannerText;
    private String acceptCookiesCta;
    private String hotelsAndResortsText;
    private String cityName;
    private String bookStayCta;
    private String continueCta;

    private String expectedCookiePopupDisplayed;
    private String expectedCookiePopupClosed;
    private String expectedBangkokUrl;
    private String expectedProductInCart;

    public String getCookieBannerText() { return cookieBannerText; }
    public void setCookieBannerText(String cookieBannerText) { this.cookieBannerText = cookieBannerText; }

    public String getAcceptCookiesCta() { return acceptCookiesCta; }
    public void setAcceptCookiesCta(String acceptCookiesCta) { this.acceptCookiesCta = acceptCookiesCta; }

    public String getHotelsAndResortsText() { return hotelsAndResortsText; }
    public void setHotelsAndResortsText(String hotelsAndResortsText) { this.hotelsAndResortsText = hotelsAndResortsText; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getBookStayCta() { return bookStayCta; }
    public void setBookStayCta(String bookStayCta) { this.bookStayCta = bookStayCta; }

    public String getContinueCta() { return continueCta; }
    public void setContinueCta(String continueCta) { this.continueCta = continueCta; }

    public String getExpectedCookiePopupDisplayed() { return expectedCookiePopupDisplayed; }
    public void setExpectedCookiePopupDisplayed(String expectedCookiePopupDisplayed) { this.expectedCookiePopupDisplayed = expectedCookiePopupDisplayed; }

    public String getExpectedCookiePopupClosed() { return expectedCookiePopupClosed; }
    public void setExpectedCookiePopupClosed(String expectedCookiePopupClosed) { this.expectedCookiePopupClosed = expectedCookiePopupClosed; }

    public String getExpectedBangkokUrl() { return expectedBangkokUrl; }
    public void setExpectedBangkokUrl(String expectedBangkokUrl) { this.expectedBangkokUrl = expectedBangkokUrl; }

    public String getExpectedProductInCart() { return expectedProductInCart; }
    public void setExpectedProductInCart(String expectedProductInCart) { this.expectedProductInCart = expectedProductInCart; }
}
