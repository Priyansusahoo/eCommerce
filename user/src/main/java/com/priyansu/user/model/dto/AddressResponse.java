package com.priyansu.user.model.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AddressResponse {

    private Long id;

    private String street;

    private String city;

    private String state;

    private String zipCode;

}
