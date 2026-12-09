package com.example.peopledb.model;

import java.util.Objects;

public class Address implements Entity {
    private Long id;
    private String streetAddress;
    private String address2;
    private String city;
    private String state;
    private String postcode;
    private String county;
    private String country;
    private Region region;

    public Address(Long id, String streetAddress, String address2, String city,
                   String state, String postcode, String country, String county,
                   Region region) {
        this.id = id;
        this.streetAddress = streetAddress;
        this.address2 = address2;
        this.city = city;
        this.state = state;
        this.postcode = postcode;
        this.county = county;
        this.country = country;
        this.region = region;

    }

    public Long getId() {
        return id;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public String getAddress2() {
        return address2;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPostcode() {
        return postcode;
    }

    public String getCounty() {
        return county;
    }

    public Region getRegion() {
        return region;
    }

    public String getCountry() {
        return country;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setState(String state) {
        this.state = state;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public void setCounty(String county) {
        this.county = county;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Address) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.streetAddress, that.streetAddress) &&
                Objects.equals(this.address2, that.address2) &&
                Objects.equals(this.city, that.city) &&
                Objects.equals(this.state, that.state) &&
                Objects.equals(this.postcode, that.postcode) &&
                Objects.equals(this.county, that.county) &&
                Objects.equals(this.region, that.region) &&
                Objects.equals(this.country, that.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, streetAddress, address2, city, state, postcode, county, region, country);
    }

    @Override
    public String toString() {
        return "Address[" +
                "id=" + id + ", " +
                "streetAddress=" + streetAddress + ", " +
                "address2=" + address2 + ", " +
                "city=" + city + ", " +
                "state=" + state + ", " +
                "postcode=" + postcode + ", " +
                "county=" + county + ", " +
                "region=" + region + ", " +
                "country=" + country + ']';
    }


}
