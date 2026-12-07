package com.example.peopledb.repository;

import com.example.peopledb.exception.UnableToSaveException;
import com.example.peopledb.model.Person;

import java.math.BigDecimal;
import java.sql.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Optional;

import static java.util.stream.Collectors.joining;

public class PeopleRepository {
    private final Connection connection;
    private static final String FIND_BY_ID_SQL =
            "SELECT ID, FIRST_NAME, LAST_NAME, DOB, SALARY FROM PEOPLE WHERE ID = ?";
    private static final String UPDATE_SQL =
            "UPDATE PEOPLE SET FIRST_NAME = ?, LAST_NAME = ?, DOB = ?," +
                    "SALARY = ? WHERE ID = ?";

    public PeopleRepository(Connection connection) {
        this.connection = connection;
    }

    public Person save(Person person) throws UnableToSaveException {
        String sql = "INSERT INTO PEOPLE (FIRST_NAME, LAST_NAME, DOB, SALARY) VALUES (?, ?, ?, ?)";
        try(PreparedStatement ps = connection.prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, person.getFirstName());
            ps.setString(2, person.getLastName());
            ps.setTimestamp(3, Timestamp.valueOf(
                    person.getDob().withZoneSameInstant(ZoneId.of("+0")).toLocalDateTime()));
            ps.setBigDecimal(4, person.getSalary());
            int recordsAffected = ps.executeUpdate();
            System.out.printf("Records affected: %d%n", recordsAffected);

            try(ResultSet rs = ps.getGeneratedKeys()) {
                if(rs.next()) {
                    person.setId(rs.getLong(1));
                }
            }

        } catch (SQLException e) {
            throw new UnableToSaveException("Unable to save " + person, e);
        }
        return person;
    }

    public Optional<Person> findById(Long id) {
        Person person = null;
        try(PreparedStatement ps = connection.prepareStatement(FIND_BY_ID_SQL,
                Statement.RETURN_GENERATED_KEYS)){
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                long personId = rs.getLong("ID");
                String firstName = rs.getString("FIRST_NAME");
                String lastName = rs.getString("LAST_NAME");
                ZonedDateTime dob = ZonedDateTime.of(
                        rs.getTimestamp("DOB").toLocalDateTime(),
                        ZoneId.of("+0")
                );
                BigDecimal salary = rs.getBigDecimal("SALARY");

                person = new Person(id, firstName, lastName, dob, salary);
            }

        } catch (SQLException e) {
            throw new UnableToSaveException("Unable to findById " + person, e);
        }
        return Optional.ofNullable(person);
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM PEOPLE";
        long count = 0;
        try(PreparedStatement ps = connection.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
            if(rs.next()) {
                count = rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new UnableToSaveException("Unable to count", e);
        }
        return count;
    }

    public void delete(Person person) {
        try(PreparedStatement ps = connection.prepareStatement("DELETE FROM PEOPLE WHERE ID = ?"))
        {
            ps.setLong(1, person.getId());
            int affectedRecordCount = ps.executeUpdate();
            System.out.println(affectedRecordCount);
        } catch(SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void delete(Person... people) {
//        for(Person person : people) {
//            delete(person);
//        }
        String placeholders = Arrays.stream(people)
                .map(p -> "?")
                .collect(joining(","));
        String sql = "DELETE FROM PEOPLE WHERE ID IN (" + placeholders + ")";
        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            for(int i = 0; i < people.length; i++) {
               ps.setLong(i + 1, people[i].getId());
            }
            int affectedRecordCount = ps.executeUpdate();
            System.out.println(affectedRecordCount);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(Person person) {
        try(PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {
            ps.setString(1, person.getFirstName());
            ps.setString(2, person.getLastName());
            ps.setTimestamp(3, convertDobToTimestamp(person.getDob()));
            ps.setBigDecimal(4, person.getSalary());
            ps.setLong(5, person.getId());
            ps.executeUpdate();
        } catch(SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static Timestamp convertDobToTimestamp(ZonedDateTime dob) {
        return Timestamp.valueOf(dob.withZoneSameInstant(ZoneId.of("+0"))
                .toLocalDateTime());
    }
}
