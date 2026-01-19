package com.example.chronicdisease.dto;

public class IndicatorStatsDTO {
    private Double avgBloodSugar;
    private Double avgSystolicPressure;
    private Double avgDiastolicPressure;
    private Double avgWeight;

    public Double getAvgBloodSugar() {
        return avgBloodSugar;
    }

    public void setAvgBloodSugar(Double avgBloodSugar) {
        this.avgBloodSugar = avgBloodSugar;
    }

    public Double getAvgSystolicPressure() {
        return avgSystolicPressure;
    }

    public void setAvgSystolicPressure(Double avgSystolicPressure) {
        this.avgSystolicPressure = avgSystolicPressure;
    }

    public Double getAvgDiastolicPressure() {
        return avgDiastolicPressure;
    }

    public void setAvgDiastolicPressure(Double avgDiastolicPressure) {
        this.avgDiastolicPressure = avgDiastolicPressure;
    }

    public Double getAvgWeight() {
        return avgWeight;
    }

    public void setAvgWeight(Double avgWeight) {
        this.avgWeight = avgWeight;
    }
}
