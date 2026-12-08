package com.example.peopledb.repository;

import com.example.peopledb.model.Person;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;

public class PeopleRepositoryTest {
    private Connection connection;
    private PeopleRepository repo;


    @BeforeEach
    void setUp() throws SQLException{
        connection = DriverManager
                .getConnection("jdbc:h2:D:\\Projects\\DB\\peopletest");
        repo = new PeopleRepository(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if(connection != null) connection.close();
    }

    @Test
    void canSaveOnePerson() throws SQLException {
        PeopleRepository repo = new PeopleRepository(connection);
        Person john = new Person("John", "Smith",
                ZonedDateTime.of(1980, 11, 15, 15, 15, 0, 0, ZoneId.of("-6")));
        Person savedPerson = repo.save(john);
        assertThat(savedPerson.getId()).isGreaterThan(0);
    }

    @Test
    void canSaveTwoPeople() throws SQLException {
        PeopleRepository repo = new PeopleRepository(connection);
        Person john = new Person("John", "Smith",
                ZonedDateTime.of(1980, 11, 15, 15,
                        15, 0, 0, ZoneId.of("-6")));
        Person bobby = new Person("Bobby", "Smith",
                ZonedDateTime.of(1982, 9, 13, 13,
                        13, 0, 0, ZoneId.of("-8")));
        Person savedPerson1 = repo.save(john);
        Person savedPerson2 = repo.save(bobby);
        assertThat(savedPerson1.getId()).isNotEqualTo(savedPerson2.getId());
    }

    @Test
    void testSetBigDecimal() {
        Person john = new Person("John", "Smith",
                ZonedDateTime.of(1980, 11, 15, 15,
                        15, 0, 0, ZoneId.of("-6")));
        john.setBigDecimal(new BigDecimal("1500"));
        assertThat(john.getSalary()).isEqualByComparingTo("1500");
    }

    @Test
    void canFindPersonById() {
        Person savedPerson = repo.save(new Person("test", "jackson",
                ZonedDateTime.now()));
        Person foundPerson = repo.findById(savedPerson.getId()).get();
        assertThat(foundPerson).isEqualTo(savedPerson);

    }

    @Test
    void testPersonIdNotFound() {
        Optional<Person> foundPerson = repo.findById(-1L);
        assertThat(foundPerson).isEmpty();
    }

    @Test
    void canDelete() {
        Person savedPerson = repo.save(new Person("test", "jackson",
                ZonedDateTime.now()));
        long startCount = repo.count();
        repo.delete(savedPerson);
        long endCount = repo.count();
        assertThat(endCount).isEqualTo(startCount - 1);
    }

    @Test
    void canDeleteMultiplePeople() {
        Person p1 = repo.save(new Person("test1", "jackson",
                ZonedDateTime.now()));
        Person p2 = repo.save(new Person("test2", "jackson",
                ZonedDateTime.now()));
        long startCount = repo.count();
        repo.delete(p1, p2);
        long endCount = repo.count();
        assertThat(endCount).isEqualTo(startCount - 2);
    }

    @Test
    void experiment() {
        Person[] people = {
                new Person(10L, null, null, null),
                new Person(20L, null, null, null),
                new Person(30L, null, null, null)};

        String ids = Arrays.stream(people)
                .map(Person::getId)
                .map(String::valueOf)
                .collect(joining(","));
        System.out.println(ids);
    }

    @Test
    void canUpdate() {
        Person savedPerson = repo.save(new Person("test", "jackson",
                ZonedDateTime.now()));
        Person p1 = repo.findById(savedPerson.getId()).get();
        savedPerson.setSalary(new BigDecimal("73000.04"));
        repo.update(savedPerson);
        Person p2 = repo.findById(savedPerson.getId()).get();
        assertThat(p2.getSalary()).isNotEqualTo(p1.getSalary());
    }

    //Exercise 3.4 on Databases
    @Test
    void testHashCodeConsistency() {
        Person person1 = new Person("test", "jackson",
                ZonedDateTime.of(1980, 11, 15, 15,
                        15, 0, 0, ZoneId.of("-6")));
        Person person2 = new Person("test", "jackson",
                ZonedDateTime.of(1980, 11, 15, 23,
                        15, 0, 0, ZoneId.of("+2")));
        assertThat(person1).isEqualTo(person2);
        assertThat(person1.hashCode()).isEqualTo(person2.hashCode());
        Set<Person> people = new HashSet<>();
        people.add(person1);
        people.add(person2);
        assertThat(people).hasSize(1);
    }

    //Exercise 3.6 on Databases
    @Test
    void canNotFindDeletedPerson() {
        Person p1 = repo.save(new Person("test1", "jackson",
                ZonedDateTime.now()));
        long startCount = repo.count();
        repo.delete(p1);
        long endCount = repo.count();
        assertThat(endCount).isEqualTo(startCount - 1);
        assertThat(repo.findById(p1.getId())).isEmpty();
    }

    //Exercise 3.9 on Databases
    @Test
    void canSavePersonWithSalary() {
        Person person = new Person("test", "jackson",
                ZonedDateTime.of(1980, 11, 15, 15,
                        15, 0, 0, ZoneId.of("-6")));
        person.setBigDecimal(new BigDecimal("73000.04"));
        Person savedPerson = repo.save(person);
        Person foundPerson = repo.findById(savedPerson.getId()).get();
        assertThat(foundPerson.getSalary()).isEqualByComparingTo("73000.04");
    }
}
