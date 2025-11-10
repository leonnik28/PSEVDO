package com.db.bsuir.model;

import jakarta.persistence.*;

@Entity
@Table(name = "militaryunit" , schema = "military_schema")
public class MilitaryUnit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long unitid;

    private String unitName;
    private String address;
    private String phone;
    private String commander;
    private String unitType;

    // Getters and Setters
    public Long getUnitid() {
        return unitid;
    }

    public void setUnitid(Long id) {
        this.unitid = id;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCommander() {
        return commander;
    }

    public void setCommander(String commander) {
        this.commander = commander;
    }

    public String getUnitType() {
        return unitType;
    }

    public void setUnitType(String unitType) {
        this.unitType = unitType;
    }
}