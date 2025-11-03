package com.udacity.catpoint.securityservice;

import com.udacity.catpoint.imageservice.ImageService;

import java.util.Objects;

/**
 * SecurityService implementing application behaviors.
 */
public class SecurityService {

    private final SecurityRepository repository;
    private final ImageService imageService;

    public SecurityService(SecurityRepository repository, ImageService imageService) {
        this.repository = Objects.requireNonNull(repository);
        this.imageService = Objects.requireNonNull(imageService);
    }

    public AlarmStatus getAlarmStatus() { return repository.getAlarmStatus(); }
    public ArmingStatus getArmingStatus() { return repository.getArmingStatus(); }

    public void setArmingStatus(ArmingStatus status) {
        repository.setArmingStatus(status);
        if (status == ArmingStatus.DISARMED) {
            repository.setAlarmStatus(AlarmStatus.NO_ALARM);
            return;
        }
        // When arming, reset sensors to inactive
        for (Sensor s : repository.getSensors()) {
            if (s.isActive()) {
                s.setActive(false);
                repository.updateSensor(s);
            }
        }
        // If armed home and a cat was seen earlier, set alarm
        if (status == ArmingStatus.ARMED_HOME && repository.isCatSeen()) {
            repository.setAlarmStatus(AlarmStatus.ALARM);
        }
    }

    public void changeSensorActivationStatus(Sensor sensor, boolean active) {
        boolean prev = sensor.isActive();
        sensor.setActive(active);
        repository.updateSensor(sensor);

        AlarmStatus current = repository.getAlarmStatus();
        ArmingStatus arm = repository.getArmingStatus();

        if (active && !prev) {
            if (arm != ArmingStatus.DISARMED) {
                if (current == AlarmStatus.NO_ALARM) {
                    repository.setAlarmStatus(AlarmStatus.PENDING_ALARM);
                } else if (current == AlarmStatus.PENDING_ALARM) {
                    repository.setAlarmStatus(AlarmStatus.ALARM);
                }
            }
        }

        if (!active && prev) {
            boolean anyActive = repository.getSensors().stream().anyMatch(Sensor::isActive);
            if (!anyActive && repository.getAlarmStatus() == AlarmStatus.PENDING_ALARM) {
                repository.setAlarmStatus(AlarmStatus.NO_ALARM);
            }
        }
    }

    public void processImage(byte[] image, boolean filenameSuggestsCat) {
        ImageService.ImageLabel label = imageService.analyze(image);
        boolean isCat = label == ImageService.ImageLabel.CAT || filenameSuggestsCat;
        repository.setCatSeen(isCat);

        if (isCat && repository.getArmingStatus() == ArmingStatus.ARMED_HOME) {
            repository.setAlarmStatus(AlarmStatus.ALARM);
        } else {
            boolean anyActive = repository.getSensors().stream().anyMatch(Sensor::isActive);
            if (!anyActive) repository.setAlarmStatus(AlarmStatus.NO_ALARM);
        }
    }

    public void disarm() {
        setArmingStatus(ArmingStatus.DISARMED);
    }
}
