package com.company.crm.publicpool;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "mysql", matchIfMissing = true)
public class PublicPoolMapper {

    private final JdbcTemplate jdbcTemplate;

    public PublicPoolMapper(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<PublicPoolCustomerDto> findCurrentPublicPoolCustomers() {
        String sql = """
            SELECT
              c.id AS customerId,
              c.customer_name AS customerName,
              c.customer_type AS customerType,
              c.customer_level AS customerLevel,
              c.customer_source AS customerSource,
              owner.display_name AS ownerName,
              c.status AS status,
              DATE_FORMAT(c.last_follow_time, '%Y-%m-%d %H:%i') AS lastFollowTime,
              pool.enter_reason AS enterReason,
              DATE_FORMAT(pool.enter_time, '%Y-%m-%d %H:%i') AS enterTime,
              enter_user.display_name AS enterByName,
              approval.id AS approvalId,
              approval.status AS approvalStatus
            FROM crm_customer c
            JOIN crm_public_pool_record pool ON pool.customer_id = c.id
            LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
            LEFT JOIN sys_user enter_user ON enter_user.id = pool.enter_by
            LEFT JOIN crm_approval_request approval ON approval.id = pool.approval_id
            WHERE c.status = '公海'
              AND pool.exit_time IS NULL
            ORDER BY pool.enter_time DESC, c.id DESC
            """;

        return jdbcTemplate.query(sql, new PublicPoolCustomerDtoRowMapper());
    }

    private static Long getNullableLong(ResultSet resultSet, String columnLabel) throws SQLException {
        long value = resultSet.getLong(columnLabel);
        return resultSet.wasNull() ? null : value;
    }

    private static class PublicPoolCustomerDtoRowMapper implements RowMapper<PublicPoolCustomerDto> {

        @Override
        public PublicPoolCustomerDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new PublicPoolCustomerDto(
                resultSet.getLong("customerId"),
                resultSet.getString("customerName"),
                resultSet.getString("customerType"),
                resultSet.getString("customerLevel"),
                resultSet.getString("customerSource"),
                resultSet.getString("ownerName"),
                resultSet.getString("status"),
                resultSet.getString("lastFollowTime"),
                resultSet.getString("enterReason"),
                resultSet.getString("enterTime"),
                resultSet.getString("enterByName"),
                getNullableLong(resultSet, "approvalId"),
                resultSet.getString("approvalStatus")
            );
        }
    }
}
