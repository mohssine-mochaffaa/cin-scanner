package com.scanner.backend.dtos;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CinData {
    public String name;
    public String lastName;
    public String address;
    public String sex;
    public String etatCivilNumber;
    public String cin;
    public String expiryDate;


}