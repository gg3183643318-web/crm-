package com.company.crm.contact;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "mysql", matchIfMissing = true)
public class ContactMapper {

    private final JdbcTemplate jdbcTemplate;

    public ContactMapper(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ContactListItemDto> findContacts(Long customerId, String keyword) {
        StringBuilder sql = new StringBuilder("""
            SELECT
              ct.id AS contactId,
              ct.name AS name,
              ct.mobile AS mobile,
              ct.wechat AS wechat,
              ct.position AS title,
              ct.contact_role AS role,
              ct.influence_level AS influenceLevel,
              ct.is_primary AS isPrimary,
              ct.customer_id AS customerId,
              c.customer_name AS customerName,
              c.customer_type AS customerType,
              owner.display_name AS ownerName,
              DATE_FORMAT(latest.latest_activity_time, '%Y-%m-%d %H:%i') AS latestActivityTime,
              latest.latest_activity_title AS latestActivityTitle
            FROM crm_contact ct
            JOIN crm_customer c ON c.id = ct.customer_id
            LEFT JOIN sys_user owner ON owner.id = ct.owner_user_id
            LEFT JOIN (
              SELECT
                rel.contact_id,
                MAX(ar.activity_time) AS latest_activity_time,
                SUBSTRING_INDEX(
                  GROUP_CONCAT(ar.title ORDER BY ar.activity_time DESC, ar.id DESC SEPARATOR '||'),
                  '||',
                  1
                ) AS latest_activity_title
              FROM crm_activity_contact_rel rel
              JOIN crm_activity_record ar ON ar.id = rel.activity_id
               AND ar.is_deleted = 0
              GROUP BY rel.contact_id
            ) latest ON latest.contact_id = ct.id
            WHERE ct.status <> '无效'
            """);

        List<Object> params = new ArrayList<>();
        if (customerId != null) {
            sql.append("  AND ct.customer_id = ?\n");
            params.add(customerId);
        }

        String normalizedKeyword = normalizeKeyword(keyword);
        if (normalizedKeyword != null) {
            sql.append("""
                AND (
                  ct.name LIKE ?
                  OR ct.mobile LIKE ?
                  OR ct.wechat LIKE ?
                  OR ct.position LIKE ?
                  OR c.customer_name LIKE ?
                )
                """);
            String pattern = "%" + normalizedKeyword + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append("""
            ORDER BY
              c.id ASC,
              ct.is_primary DESC,
              ct.id ASC
            """);

        return jdbcTemplate.query(sql.toString(), new ContactListItemDtoRowMapper(), params.toArray());
    }

    private static String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }

    private static class ContactListItemDtoRowMapper implements RowMapper<ContactListItemDto> {

        @Override
        public ContactListItemDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new ContactListItemDto(
                resultSet.getLong("contactId"),
                resultSet.getString("name"),
                resultSet.getString("mobile"),
                resultSet.getString("wechat"),
                resultSet.getString("title"),
                resultSet.getString("role"),
                resultSet.getString("influenceLevel"),
                resultSet.getBoolean("isPrimary"),
                resultSet.getLong("customerId"),
                resultSet.getString("customerName"),
                resultSet.getString("customerType"),
                resultSet.getString("ownerName"),
                resultSet.getString("latestActivityTime"),
                resultSet.getString("latestActivityTitle")
            );
        }
    }
}
