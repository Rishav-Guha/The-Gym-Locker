package com.gymlocker.dao;

import com.gymlocker.config.DBConnection;
import com.gymlocker.model.LockerStatus;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GymLockerDao {

    public void addMember(String name, String phone, String plan) throws SQLException {
        String call = "{CALL sp_add_member(?, ?, ?)}";
        try (Connection con = DBConnection.getConnection();
             CallableStatement cs = con.prepareCall(call)) {
            cs.setString(1, name);
            cs.setString(2, phone);
            cs.setString(3, plan);
            cs.execute();
        }
    }

    public void assignLocker(int memberId, Date assignedOn) throws SQLException {
        String call = "{CALL sp_assign_locker(?, ?)}";
        try (Connection con = DBConnection.getConnection();
             CallableStatement cs = con.prepareCall(call)) {
            cs.setInt(1, memberId);
            cs.setDate(2, assignedOn);
            cs.execute();
        }
    }

    public void releaseLocker(String lockerNo, Date releasedOn) throws SQLException {
        String call = "{CALL sp_release_locker(?, ?)}";
        try (Connection con = DBConnection.getConnection();
             CallableStatement cs = con.prepareCall(call)) {
            cs.setString(1, lockerNo);
            cs.setDate(2, releasedOn);
            cs.execute();
        }
    }

    public List<LockerStatus> viewLockerStatus() throws SQLException {
        String call = "{CALL sp_view_locker_status()}";
        List<LockerStatus> rows = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             CallableStatement cs = con.prepareCall(call);
             ResultSet rs = cs.executeQuery()) {

            while (rs.next()) {
                Integer memberId = (Integer) rs.getObject("member_id");
                rows.add(new LockerStatus(
                    rs.getString("locker_no"),
                    rs.getString("status"),
                    memberId,
                    rs.getString("name"),
                    rs.getString("phone"),
                    rs.getString("plan"),
                    rs.getDate("assigned_on")
                ));
            }
        }
        return rows;
    }
}
