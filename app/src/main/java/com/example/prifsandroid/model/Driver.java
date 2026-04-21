package com.example.prifsandroid.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Driver extends BasicUser{
    private String licence;
    private LocalDate bDate;
    private VehicleType vehicleType;
    private List<FoodOrder> foodOrders;

    public Driver(String login, String password, String name, String surname, String phoneNumber, String address, String licence, LocalDate bDate, VehicleType vehicleType) {
        super(login, password, name, surname, phoneNumber, address);
        this.licence = licence;
        this.bDate = bDate;
        this.vehicleType = vehicleType;
    }

    public String getLicence() {
        return licence;
    }

    public LocalDate getbDate() {
        return bDate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }
}
