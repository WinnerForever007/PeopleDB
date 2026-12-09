package com.example.peopledb.repository;

import com.example.peopledb.annotation.CrudOperation;
import com.example.peopledb.annotation.SQL;
import com.example.peopledb.model.Address;
import com.example.peopledb.model.Region;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AddressRepository extends CrudRepository<Address>{
    public AddressRepository(Connection connection) throws SQLException {
        super(connection);
    }

    @Override
    @SQL(operationType = CrudOperation.FIND_BY_ID, value = """
            SELECT ID, STREET_ADDRESS, ADDRESS2, CITY, STATE, POSTCODE,
            COUNTY, REGION, COUNTRY
            FROM ADDRESSES
            WHERE ID = ?""")
    Address extractEntityFromResultSet(ResultSet rs) throws SQLException {
        long id = rs.getLong("ID");
        String streetAddress = rs.getString("STREET_ADDRESS");
        String address2 = rs.getString("ADDRESS2");
        String city = rs.getString("CITY");
        String state = rs.getString("STATE");
        String postcode = rs.getString("POSTCODE");
        String county = rs.getString("COUNTY");
        Region region = Region.valueOf(rs.getString("REGION").toUpperCase());
        String country = rs.getString("COUNTRY");
        return new Address(id, streetAddress, address2, city, state,
                postcode, country, county, region);
    }

    @Override
    String getFindByIdSql() {
        return """
            SELECT ID, STREET_ADDRESS, ADDRESS2, CITY, STATE, POSTCODE,
            COUNTY, REGION, COUNTRY
            FROM ADDRESSES
            WHERE ID = ?""";
    }

    @Override
    String getCountSql() {
        return "";
    }

    @Override
    String getFindAllSql() {
        return "";
    }

    @Override
    String getDeleteSql() {
        return "";
    }

    @Override
    String getDeleteInSql() {
        return "";
    }

    @Override
    @SQL(operationType = CrudOperation.SAVE,
    value = """
            INSERT INTO ADDRESSES (STREET_ADDRESS, ADDRESS2, CITY, STATE, POSTCODE,
            COUNTY, REGION, COUNTRY)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)""")
    void mapForSave(Address entity, PreparedStatement ps) throws SQLException {
        ps.setString(1, entity.getStreetAddress());
        ps.setString(2, entity.getAddress2());
        ps.setString(3, entity.getCity());
        ps.setString(4, entity.getState());
        ps.setString(5, entity.getPostcode());
        ps.setString(6, entity.getCounty());
        ps.setString(7, entity.getRegion().toString());
        ps.setString(8, entity.getCountry());
    }

    @Override
    void mapForUpdate(Address entity, PreparedStatement ps) throws SQLException {

    }


}
