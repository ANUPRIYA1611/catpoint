package com.udacity.catpoint.securityservice;
import java.util.HashSet;
import java.util.Set;
public class InMemorySecurityRepository implements SecurityRepository {
    private final Set<Sensor> sensors = new HashSet<>();
    private ArmingStatus armingStatus = ArmingStatus.DISARMED;
    private AlarmStatus alarmStatus = AlarmStatus.NO_ALARM;
    private boolean catSeen = false;

    @Override public Set<Sensor> getSensors(){ return sensors; }
    @Override public void updateSensor(Sensor sensor){ sensors.removeIf(s -> s.getId().equals(sensor.getId())); sensors.add(sensor); }
    @Override public void addSensor(Sensor sensor){ sensors.add(sensor); }
    @Override public void removeSensor(Sensor sensor){ sensors.removeIf(s -> s.getId().equals(sensor.getId())); }
    @Override public void setArmingStatus(ArmingStatus status){ this.armingStatus = status; }
    @Override public ArmingStatus getArmingStatus(){ return this.armingStatus; }
    @Override public void setAlarmStatus(AlarmStatus status){ this.alarmStatus = status; }
    @Override public AlarmStatus getAlarmStatus(){ return this.alarmStatus; }
    @Override public void setCatSeen(boolean seen){ this.catSeen = seen; }
    @Override public boolean isCatSeen(){ return this.catSeen; }
}
