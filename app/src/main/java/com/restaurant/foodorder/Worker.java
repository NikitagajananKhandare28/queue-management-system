package com.restaurant.foodorder;

public class Worker {
    private String workerId;
    private String name;
    private String role;
    private String shift;     // Morning / Evening / Night
    private String startTime;
    private String endTime;
    private String phone;
    private boolean active;

    public Worker() {}

    public String getWorkerId()         { return workerId; }
    public void setWorkerId(String v)   { workerId = v; }

    public String getName()             { return name; }
    public void setName(String v)       { name = v; }

    public String getRole()             { return role; }
    public void setRole(String v)       { role = v; }

    public String getShift()            { return shift; }
    public void setShift(String v)      { shift = v; }

    public String getStartTime()        { return startTime; }
    public void setStartTime(String v)  { startTime = v; }

    public String getEndTime()          { return endTime; }
    public void setEndTime(String v)    { endTime = v; }

    public String getPhone()            { return phone; }
    public void setPhone(String v)      { phone = v; }

    public boolean isActive()           { return active; }
    public void setActive(boolean v)    { active = v; }
}