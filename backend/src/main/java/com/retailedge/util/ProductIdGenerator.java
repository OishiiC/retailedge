package com.retailedge.util;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ProductIdGenerator implements IdentifierGenerator {

    @Override
    public Serializable generate(SharedSessionContractImplementor session, Object object) {
        String prefix = "P";
        String query = "SELECT MAX(CAST(SUBSTRING(id, 2) AS UNSIGNED)) as max_num FROM products WHERE id LIKE 'P%'";

        try {
            Connection connection = session.getJdbcConnectionAccess().obtainConnection();
            try (Statement statement = connection.createStatement()) {
                ResultSet rs = statement.executeQuery(query);
                if (rs.next()) {
                    Integer maxNum = rs.getInt("max_num");
                    if (maxNum != null && maxNum > 0) {
                        int nextNumber = maxNum + 1;
                        return String.format("%s%03d", prefix, nextNumber);
                    }
                }
                return prefix + "001";
            } finally {
                session.getJdbcConnectionAccess().releaseConnection(connection);
            }
        } catch (Exception e) {
            // Fallback: return a simple ID if generator fails
            return prefix + System.currentTimeMillis();
        }
    }
}
