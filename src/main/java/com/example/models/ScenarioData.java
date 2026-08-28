package com.example.models;

public class ScenarioData {
    private String cookieBannerHeaderText;
    private String cookieAcceptButtonText;
    private String navHotelsResortsText;
    private String locationText;
    private String ctaBookStayText;
    private String ctaContinueText;
    private String expectedCookieBannerDisplayedMessage;
    private String expectedCookieClosedMessage;
    private String expectedNavigatedMessage;
    private String expectedBangkokUrl;
    private String expectedCartMessage;

    public ScenarioData() {}

    public ScenarioData(String cookieBannerHeaderText, String cookieAcceptButtonText, String navHotelsResortsText,
                        String locationText, String ctaBookStayText, String ctaContinueText,
                        String expectedCookieBannerDisplayedMessage, String expectedCookieClosedMessage,
                        String expectedNavigatedMessage, String expectedBangkokUrl, String expectedCartMessage) {
        this.cookieBannerHeaderText = cookieBannerHeaderText;
        this.cookieAcceptButtonText = cookieAcceptButtonText;
        this.navHotelsResortsText = navHotelsResortsText;
        this.locationText = locationText;
        this.ctaBookStayText = ctaBookStayText;
        this.ctaContinueText = ctaContinueText;
        this.expectedCookieBannerDisplayedMessage = expectedCookieBannerDisplayedMessage;
        this.expectedCookieClosedMessage = expectedCookieClosedMessage;
        this.expectedNavigatedMessage = expectedNavigatedMessage;
        this.expectedBangkokUrl = expectedBangkokUrl;
        this.expectedCartMessage = expectedCartMessage;
    }

    public String getCookieBannerHeaderText() { return cookieBannerHeaderText; }
    public String getCookieAcceptButtonText() { return cookieAcceptButtonText; }
    public String getNavHotelsResortsText() { return navHotelsResortsText; }
    public String getLocationText() { return locationText; }
    public String getCtaBookStayText() { return ctaBookStayText; }
    public String getCtaContinueText() { return ctaContinueText; }
    public String getExpectedCookieBannerDisplayedMessage() { return expectedCookieBannerDisplayedMessage; }
    public String getExpectedCookieClosedMessage() { return expectedCookieClosedMessage; }
    public String getExpectedNavigatedMessage() { return expectedNavigatedMessage; }
    public String getExpectedBangkokUrl() { return expectedBangkokUrl; }
    public String getExpectedCartMessage() { return expectedCartMessage; }

    public void setCookieBannerHeaderText(String cookieBannerHeaderText) { this.cookieBannerHeaderText = cookieBannerHeaderText; }
    public void setCookieAcceptButtonText(String cookieAcceptButtonText) { this.cookieAcceptButtonText = cookieAcceptButtonText; }
    public void setNavHotelsResortsText(String navHotelsResortsText) { this.navHotelsResortsText = navHotelsResortsText; }
    public void setLocationText(String locationText) { this.locationText = locationText; }
    public void setCtaBookStayText(String ctaBookStayText) { this.ctaBookStayText = ctaBookStayText; }
    public void setCtaContinueText(String ctaContinueText) { this.ctaContinueText = ctaContinueText; }
    public void setExpectedCookieBannerDisplayedMessage(String expectedCookieBannerDisplayedMessage) { this.expectedCookieBannerDisplayedMessage = expectedCookieBannerDisplayedMessage; }
    public void setExpectedCookieClosedMessage(String expectedCookieClosedMessage) { this.expectedCookieClosedMessage = expectedCookieClosedMessage; }
    public void setExpectedNavigatedMessage(String expectedNavigatedMessage) { this.expectedNavigatedMessage = expectedNavigatedMessage; }
    public void setExpectedBangkokUrl(String expectedBangkokUrl) { this.expectedBangkokUrl = expectedBangkokUrl; }
    public void setExpectedCartMessage(String expectedCartMessage) { this.expectedCartMessage = expectedCartMessage; }
}
