package com.udacity.catpoint.securityservice;

import com.udacity.catpoint.imageservice.ImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class SecurityServiceTest {

    private SecurityRepository repo;
    private ImageService imageService;
    private SecurityService service;
    private Set<Sensor> sensors;

    @BeforeEach
    void setup() {
        repo = Mockito.mock(SecurityRepository.class);
        imageService = Mockito.mock(ImageService.class);
        sensors = new HashSet<>();
        when(repo.getSensors()).thenReturn(sensors);
        when(repo.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        when(repo.getArmingStatus()).thenReturn(ArmingStatus.DISARMED);
        service = new SecurityService(repo, imageService);
    }

    @Test
    void armed_sensorActivated_setsPending() {
        when(repo.getArmingStatus()).thenReturn(ArmingStatus.ARMED_AWAY);
        when(repo.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);

        Sensor s = new Sensor("s1"); sensors.add(s);
        service.changeSensorActivationStatus(s,true);

        verify(repo).updateSensor(s);
        verify(repo).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }

    @Test
    void armed_pendingSensorActivated_setsAlarm() {
        when(repo.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(repo.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);

        Sensor s = new Sensor("s2"); sensors.add(s);
        service.changeSensorActivationStatus(s,true);

        verify(repo).setAlarmStatus(AlarmStatus.ALARM);
    }

    @Test
    void pending_andAllInactive_returnsNoAlarm() {
        when(repo.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        Sensor s = new Sensor("s3"); s.setActive(true); sensors.add(s);
        when(repo.getSensors()).thenReturn(sensors);
        service.changeSensorActivationStatus(s,false);
        verify(repo).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    @Test
    void imageWithCat_whenArmedHome_setsAlarm() {
        when(repo.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(imageService.analyze(any())).thenReturn(ImageService.ImageLabel.CAT);
        service.processImage(new byte[]{0x7f}, false);
        verify(repo).setAlarmStatus(AlarmStatus.ALARM);
    }
}
