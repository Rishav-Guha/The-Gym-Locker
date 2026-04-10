package com.gymlocker.model;

import java.sql.Date;

public class LockerStatus {
    private final String lockerNo;
    private final String status;
    private final Integer memberId;
    private final String memberName;
    private final String phone;
    private final String plan;
    private final Date assignedOn;

    public LockerStatus(String lockerNo, String status, Integer memberId, String memberName,
                        String phone, String plan, Date assignedOn) {
        this.lockerNo = lockerNo;
        this.status = status;
        this.memberId = memberId;
        this.memberName = memberName;
        this.phone = phone;
        this.plan = plan;
        this.assignedOn = assignedOn;
    }

    public String getLockerNo() {
        return lockerNo;
    }

    public String getStatus() {
        return status;
    }

    public Integer getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public String getPhone() {
        return phone;
    }

    public String getPlan() {
        return plan;
    }

    public Date getAssignedOn() {
        return assignedOn;
    }
}
