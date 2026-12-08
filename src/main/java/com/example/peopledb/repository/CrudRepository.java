package com.example.peopledb.repository;

import com.example.peopledb.exception.UnableToSaveException;
import com.example.peopledb.model.Entity;
import com.example.peopledb.model.Person;


import java.math.BigDecimal;
import java.sql.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.joining;

public abstract class CrudRepository<T extends Entity> {
    protected Connection connection;
    PreparedStatement ps;

    public CrudRepository(Connection connection) throws SQLException {
        this.connection = connection;
    }

    public T save(T entity) throws UnableToSaveException {
        String sql = "INSERT INTO PEOPLE (FIRST_NAME, LAST_NAME, DOB, SALARY) VALUES (?, ?, ?, ?)";
        try(PreparedStatement ps = connection.prepareStatement(getSaveSql(),
                Statement.RETURN_GENERATED_KEYS)) {
            mapForSave(entity, ps);
            int recordsAffected = ps.executeUpdate();
            System.out.printf("Records affected: %d%n", recordsAffected);

            try(ResultSet rs = ps.getGeneratedKeys()) {
                if(rs.next()) {
                    entity.setId(rs.getLong(1));
                }
            }

        } catch (SQLException e) {
            throw new UnableToSaveException("Unable to save " + entity, e);
        }
        return entity;
    }

    public Optional<T> findById(Long id) {
        T entity = null;
        try(PreparedStatement ps = connection.prepareStatement(getFindByIdSql(),
                Statement.RETURN_GENERATED_KEYS)){
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) {
                entity = extractEntityFromResultSet(rs);
            }

        } catch (SQLException e) {
            throw new UnableToSaveException("Unable to findById " + entity, e);
        }
        return Optional.ofNullable(entity);
    }

    public long count() {
        long count = 0;
        try(PreparedStatement ps = connection.prepareStatement(getCountSql());
            ResultSet rs = ps.executeQuery()) {
            if(rs.next()) {
                count = rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new UnableToSaveException("Unable to count", e);
        }
        return count;
    }

    public List<T> findAll() {
        List<T> entities = new ArrayList<>();
        try(PreparedStatement ps = connection.prepareStatement(getFindAllSql());
        ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                entities.add(extractEntityFromResultSet(rs));
            }
        } catch(SQLException e) {
            throw new UnableToSaveException("Unable to findALL", e);
        }
        return entities;
    }

    public void delete(T entity) {
        try(PreparedStatement ps = connection.prepareStatement(getDeleteSql()))
        {
            ps.setLong(1, entity.getId());
            int affectedRecordCount = ps.executeUpdate();
            System.out.println(affectedRecordCount);
        } catch(SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @SafeVarargs
    public final void delete(T... entities) {
        String placeholders = Arrays.stream(entities)
                .map(p -> "?")
                .collect(joining(","));
        String sql = "DELETE FROM PEOPLE WHERE ID IN (" + placeholders + ")";
        try(PreparedStatement ps = connection.prepareStatement(sql)) {
            for(int i = 0; i < entities.length; i++) {
                ps.setLong(i + 1, entities[i].getId());
            }
            int affectedRecordCount = ps.executeUpdate();
            System.out.println(affectedRecordCount);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void update(T entity) {
        try(PreparedStatement ps = connection.prepareStatement(getUpdateSql())) {
            mapForUpdate(entity, ps);
            int idInd = ps.getParameterMetaData().getParameterCount();
            ps.setLong(idInd, entity.getId());
            ps.executeUpdate();
        } catch(SQLException e) {
            throw new RuntimeException(e);
        }
    }

    abstract T extractEntityFromResultSet(ResultSet rs) throws SQLException;

    /**
     * @return a SQL string for retrieving one entity. The SQL must contain one
     * parameter, a question mark, which will be bound to the entity's ID.
     */
    abstract String getFindByIdSql();

    abstract String getCountSql();
    abstract String getFindAllSql();
    abstract String getDeleteSql();

    /**
     * @return a SQL string like "DELETE FROM PEOPLE WHERE ID IN(:ids)".
     * Be sure to include the named parameter :ids
     */
    abstract String getDeleteInSql();

    abstract String getUpdateSql();

    abstract String getSaveSql();
    abstract void mapForSave(T entity, PreparedStatement ps) throws SQLException;
    abstract void mapForUpdate(T entity, PreparedStatement ps) throws SQLException;
}
