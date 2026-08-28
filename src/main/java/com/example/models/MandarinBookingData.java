package com.example.models;

public class MandarinBookingData {
    private String siteUrl;
    private String hotel;
    private String expectedBangkokUrl;
    private String checkInDate; // e.g., "15 September 2026"
    private String cookieOption;
    private String cta;
    private String button;
    private String expectedResult;

    public String getSiteUrl() {
        return siteUrl;
    }

    public void setSiteUrl(String siteUrl) {
        this.siteUrl = siteUrl;
    }

    public String getHotel() {
        return hotel;
    }

    public void setHotel(String hotel) {
        this.hotel = hotel;
    }

    public String getExpectedBangkokUrl() {
        return expectedBangkokUrl;
    }

    public void setExpectedBangkokUrl(String expectedBangkokUrl) {
        this.expectedBangkokUrl = expectedBangkokUrl;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(String checkInDate) {
        this.checkInDate = checkInDate;
    }

    public String getCookieOption() {
        return cookieOption;
    }

    public void setCookieOption(String cookieOption) {
        this.cookieOption = cookieOption;
    }

    public String getCta() {
        return cta;
    }

    public void setCta(String cta) {
        this.cta = cta;
    }

    public String getButton() {
        return button;
    }

    public void setButton(String button) {
        this.button = button;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    public void setExpectedResult(String expectedResult) {
        this.expectedResult = expectedResult;
    }
}
