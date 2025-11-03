package com.udacity.catpoint.securityservice;
import java.util.Set;
public interface SecurityRepository {
    Set<Sensor> getSensors();
    void updateSensor(Sensor sensor);
    void addSensor(Sensor sensor);
    void removeSensor(Sensor sensor);
    void setArmingStatus(ArmingStatus status);
    ArmingStatus getArmingStatus();
    void setAlarmStatus(AlarmStatus status);
    AlarmStatus getAlarmStatus();
    void setCatSeen(boolean seen);
    boolean isCatSeen();
}
