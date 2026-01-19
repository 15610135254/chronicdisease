package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.AlertRecord;
import com.example.chronicdisease.dao.AlertRepository;
import com.example.chronicdisease.dao.HealthIndicator;
import com.example.chronicdisease.dao.HealthIndicatorRepository;
import com.example.chronicdisease.dto.AlertStatsDTO;
import com.example.chronicdisease.dto.IndicatorStatsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class StatsService {
    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private HealthIndicatorRepository healthIndicatorRepository;

    public AlertStatsDTO getAlertStats(Long patientId) {
        List<AlertRecord> alerts = patientId == null
                ? alertRepository.findAll()
                : alertRepository.findByPatientIdOrderByAlertTimeDesc(patientId);
        long total = alerts.size();
        long handled = alerts.stream().filter(a -> Boolean.TRUE.equals(a.getIsHandled())).count();
        AlertStatsDTO dto = new AlertStatsDTO();
        dto.setTotal(total);
        dto.setHandled(handled);
        dto.setUnhandled(total - handled);
        return dto;
    }

    public IndicatorStatsDTO getIndicatorStats(Long patientId, Date start, Date end) {
        List<HealthIndicator> indicators = healthIndicatorRepository
                .findByPatientIdAndRecordDateBetween(patientId, start, end);
        IndicatorStatsDTO dto = new IndicatorStatsDTO();
        dto.setAvgBloodSugar(avg(indicators, "bloodSugar"));
        dto.setAvgSystolicPressure(avg(indicators, "systolic"));
        dto.setAvgDiastolicPressure(avg(indicators, "diastolic"));
        dto.setAvgWeight(avg(indicators, "weight"));
        return dto;
    }

    private Double avg(List<HealthIndicator> indicators, String metric) {
        double sum = 0;
        int count = 0;
        for (HealthIndicator indicator : indicators) {
            Double value = null;
            switch (metric) {
                case "bloodSugar":
                    value = indicator.getBloodSugar();
                    break;
                case "systolic":
                    value = indicator.getSystolicPressure();
                    break;
                case "diastolic":
                    value = indicator.getDiastolicPressure();
                    break;
                case "weight":
                    value = indicator.getWeight();
                    break;
                default:
                    break;
            }
            if (value != null) {
                sum += value;
                count++;
            }
        }
        return count == 0 ? null : sum / count;
    }
}
