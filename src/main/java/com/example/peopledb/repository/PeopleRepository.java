package com.example.peopledb.repository;

import com.example.peopledb.annotation.SQL;
import com.example.peopledb.exception.UnableToSaveException;
import com.example.peopledb.model.Person;

import java.math.BigDecimal;
import java.sql.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Optional;

import static java.util.stream.Collectors.joining;

public class PeopleRepository extends CrudRepository<Person>{
    //private final Connection connection;
    private static final String FIND_BY_ID_SQL =
            "SELECT ID, FIRST_NAME, LAST_NAME, DOB, SALARY FROM PEOPLE WHERE ID = ?";
    private static final String UPDATE_SQL =
            "UPDATE PEOPLE SET FIRST_NAME = ?, LAST_NAME = ?, DOB = ?," +
                    "SALARY = ? WHERE ID = ?";
    private static final String SAVE_PERSON_SQL =
            "INSERT INTO PEOPLE (FIRST_NAME, LAST_NAME, DOB, SALARY) VALUES (?, ?, ?, ?)";
    private static final String COUNT_SQL =
            "SELECT COUNT(*) FROM PEOPLE";
    private static final String FIND_ALL_SQL =
            "SELECT ID, FIRST_NAME, LAST_NAME, DOB, SALARY FROM PEOPLE";
    private static final String DELETE_SQL =
            "DELETE FROM PEOPLE WHERE ID = ?";
    private static final String DELETE_IN_SQL =
            "DELETE FROM PEOPLE WHERE ID IN (:ids)";

    public PeopleRepository(Connection connection) throws SQLException {
        super(connection);
    }

    private static Timestamp convertDobToTimestamp(ZonedDateTime dob) {
        return Timestamp.valueOf(dob.withZoneSameInstant(ZoneId.of("+0"))
                .toLocalDateTime());
    }

    @Override
    String getSaveSql() {
        return SAVE_PERSON_SQL;
    }

    @SQL("INSERT INTO PEOPLE (FIRST_NAME, LAST_NAME, DOB) VALUES (?, ?, ?)")
    @Override
    void mapForSave(Person entity, PreparedStatement ps) throws SQLException {
        ps.setString(1, entity.getFirstName());
        ps.setString(2, entity.getLastName());
        ps.setTimestamp(3, Timestamp.valueOf(
                entity.getDob().withZoneSameInstant(ZoneId.of("+0")).toLocalDateTime()));
        ps.setBigDecimal(4, entity.getSalary());
    }

    @Override
    String getFindByIdSql() {
        return FIND_BY_ID_SQL;
    }

    @Override
    String getCountSql() {
        return COUNT_SQL;
    }

    @Override
    String getFindAllSql() {
        return FIND_ALL_SQL;
    }

    @Override
    String getDeleteSql() {
        return DELETE_SQL;
    }

    @Override
    String getDeleteInSql() {
        return DELETE_IN_SQL;
    }

    @Override
    String getUpdateSql() {
        return UPDATE_SQL;
    }

    @Override
    Person extractEntityFromResultSet(ResultSet rs) throws SQLException {
        long personId = rs.getLong("ID");
        String firstName = rs.getString("FIRST_NAME");
        String lastName = rs.getString("LAST_NAME");
        ZonedDateTime dob = ZonedDateTime.of(
                rs.getTimestamp("DOB").toLocalDateTime(),
                ZoneId.of("+0")
        );
        BigDecimal salary = rs.getBigDecimal("SALARY");

        return new Person(personId, firstName, lastName, dob, salary);
    }

    @Override
    void mapForUpdate(Person person, PreparedStatement ps) throws SQLException {
        ps.setString(1, person.getFirstName());
            ps.setString(2, person.getLastName());
            ps.setTimestamp(3, convertDobToTimestamp(person.getDob()));
            ps.setBigDecimal(4, person.getSalary());
    }
}
