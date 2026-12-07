package com.example.peopledb.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    @BeforeEach
    void setUp() {
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void testForEquality() {
        Person p1 = new Person("p1", "smith",
                ZonedDateTime.of(2000, 9, 1, 12,
                        12, 0, 0, ZoneId.of("+0")));
        Person p2 = new Person("p1", "smith",
                ZonedDateTime.of(2000, 9, 1, 12,
                        12, 0, 0, ZoneId.of("+0")));
        assertThat(p1).isEqualTo(p2);
    }

    @Test
    void testForInequality() {
        Person p1 = new Person("p1", "smith",
                ZonedDateTime.of(2000, 9, 1, 12,
                        12, 0, 0, ZoneId.of("+0")));
        Person p2 = new Person("p2", "smith",
                ZonedDateTime.of(2000, 9, 1, 12,
                        12, 0, 0, ZoneId.of("+0")));
        assertThat(p1).isNotEqualTo(p2);
    }
}