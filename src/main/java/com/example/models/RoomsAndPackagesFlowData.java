package com.example.models;

public class RoomsAndPackagesFlowData {
    private String baseUrl;
    private String cookieBannerTitle;
    private String acceptAllCookiesText;
    private String searchTerm;
    private String expectedHotelUrl;
    private String bookStayText;

    public String getBaseUrl() {
        return baseUrl;
    }
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
    public String getCookieBannerTitle() {
        return cookieBannerTitle;
    }
    public void setCookieBannerTitle(String cookieBannerTitle) {
        this.cookieBannerTitle = cookieBannerTitle;
    }
    public String getAcceptAllCookiesText() {
        return acceptAllCookiesText;
    }
    public void setAcceptAllCookiesText(String acceptAllCookiesText) {
        this.acceptAllCookiesText = acceptAllCookiesText;
    }
    public String getSearchTerm() {
        return searchTerm;
    }
    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }
    public String getExpectedHotelUrl() {
        return expectedHotelUrl;
    }
    public void setExpectedHotelUrl(String expectedHotelUrl) {
        this.expectedHotelUrl = expectedHotelUrl;
    }
    public String getBookStayText() {
        return bookStayText;
    }
    public void setBookStayText(String bookStayText) {
        this.bookStayText = bookStayText;
    }
}
