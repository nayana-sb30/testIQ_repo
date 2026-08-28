package com.example.models;

public class ScenarioData {
    private String homeUrl;
    private String cookiePopupHeaderText;
    private String navTriggerText;
    private String destinationText;
    private String bookStayText;
    private String continueText;

    private String expectedCookiePopupMessage;
    private String expectedCookieClosedMessage;
    private String expectedNavigationMessage;
    private String expectedUrlMessage; // The explicit URL to validate
    private String expectedCartMessage;

    public String getHomeUrl() { return homeUrl; }
    public String getCookiePopupHeaderText() { return cookiePopupHeaderText; }
    public String getNavTriggerText() { return navTriggerText; }
    public String getDestinationText() { return destinationText; }
    public String getBookStayText() { return bookStayText; }
    public String getContinueText() { return continueText; }
    public String getExpectedCookiePopupMessage() { return expectedCookiePopupMessage; }
    public String getExpectedCookieClosedMessage() { return expectedCookieClosedMessage; }
    public String getExpectedNavigationMessage() { return expectedNavigationMessage; }
    public String getExpectedUrlMessage() { return expectedUrlMessage; }
    public String getExpectedCartMessage() { return expectedCartMessage; }

    public void setHomeUrl(String homeUrl) { this.homeUrl = homeUrl; }
    public void setCookiePopupHeaderText(String cookiePopupHeaderText) { this.cookiePopupHeaderText = cookiePopupHeaderText; }
    public void setNavTriggerText(String navTriggerText) { this.navTriggerText = navTriggerText; }
    public void setDestinationText(String destinationText) { this.destinationText = destinationText; }
    public void setBookStayText(String bookStayText) { this.bookStayText = bookStayText; }
    public void setContinueText(String continueText) { this.continueText = continueText; }
    public void setExpectedCookiePopupMessage(String expectedCookiePopupMessage) { this.expectedCookiePopupMessage = expectedCookiePopupMessage; }
    public void setExpectedCookieClosedMessage(String expectedCookieClosedMessage) { this.expectedCookieClosedMessage = expectedCookieClosedMessage; }
    public void setExpectedNavigationMessage(String expectedNavigationMessage) { this.expectedNavigationMessage = expectedNavigationMessage; }
    public void setExpectedUrlMessage(String expectedUrlMessage) { this.expectedUrlMessage = expectedUrlMessage; }
    public void setExpectedCartMessage(String expectedCartMessage) { this.expectedCartMessage = expectedCartMessage; }
}
