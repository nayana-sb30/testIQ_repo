package com.example.models;

public class ScenarioData {
    private String cookieHeading;
    private String acceptCookiesText;
    private String hotelsAndResortsText;
    private String cityName;
    private String bookStayText;
    private String continueText;
    private String expectedResult;

    public ScenarioData() {}

    public ScenarioData(String cookieHeading, String acceptCookiesText, String hotelsAndResortsText,
                        String cityName, String bookStayText, String continueText, String expectedResult) {
        this.cookieHeading = cookieHeading;
        this.acceptCookiesText = acceptCookiesText;
        this.hotelsAndResortsText = hotelsAndResortsText;
        this.cityName = cityName;
        this.bookStayText = bookStayText;
        this.continueText = continueText;
        this.expectedResult = expectedResult;
    }

    public String getCookieHeading() { return cookieHeading; }
    public String getAcceptCookiesText() { return acceptCookiesText; }
    public String getHotelsAndResortsText() { return hotelsAndResortsText; }
    public String getCityName() { return cityName; }
    public String getBookStayText() { return bookStayText; }
    public String getContinueText() { return continueText; }
    public String getExpectedResult() { return expectedResult; }

    public void setCookieHeading(String cookieHeading) { this.cookieHeading = cookieHeading; }
    public void setAcceptCookiesText(String acceptCookiesText) { this.acceptCookiesText = acceptCookiesText; }
    public void setHotelsAndResortsText(String hotelsAndResortsText) { this.hotelsAndResortsText = hotelsAndResortsText; }
    public void setCityName(String cityName) { this.cityName = cityName; }
    public void setBookStayText(String bookStayText) { this.bookStayText = bookStayText; }
    public void setContinueText(String continueText) { this.continueText = continueText; }
    public void setExpectedResult(String expectedResult) { this.expectedResult = expectedResult; }
}
