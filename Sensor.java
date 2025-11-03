package com.udacity.catpoint.securityservice;
public class Sensor {
    private final String id;
    private boolean active;
    public Sensor(String id){ this.id = id; this.active=false; }
    public String getId(){ return id; }
    public boolean isActive(){ return active; }
    public void setActive(boolean a){ this.active = a; }
}
