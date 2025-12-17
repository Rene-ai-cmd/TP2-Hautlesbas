package donnees;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface DAO<T> {
    T insert(Connection conn, T entity) throws SQLException;

    void update(Connection conn, T entity) throws SQLException;

    void delete(Connection conn, int id) throws SQLException;

    T findById(Connection conn, int id) throws SQLException;

    List<T> findAll(Connection conn) throws SQLException;

}