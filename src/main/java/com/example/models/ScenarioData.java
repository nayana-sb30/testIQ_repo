package com.example.models;

public class ScenarioData {
    private String property;
    private String feature;
    private String expectedResult;

    public ScenarioData() {}

    public ScenarioData(String property, String feature, String expectedResult) {
        this.property = property;
        this.feature = feature;
        this.expectedResult = expectedResult;
    }

    public String getProperty() {
        return property;
    }

    public String getFeature() {
        return feature;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }

    public void setExpectedResult(String expectedResult) {
        this.expectedResult = expectedResult;
    }

    @Override
    public String toString() {
        return "ScenarioData{" +
                "property='" + property + '\'' +
                ", feature='" + feature + '\'' +
                ", expectedResult='" + expectedResult + '\'' +
                '}';
    }
}
