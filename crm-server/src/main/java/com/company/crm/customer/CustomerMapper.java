package com.company.crm.customer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "mysql", matchIfMissing = true)
public class CustomerMapper {

    private static final DateTimeFormatter SECOND_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String CUSTOMER_COLUMNS = """
        c.id AS id,
        c.customer_name AS customerName,
        c.customer_short_name AS customerShortName,
        c.customer_type AS customerType,
        c.parent_customer_id AS parentCustomerId,
        c.unified_social_credit_code AS unifiedSocialCreditCode,
        c.phone AS phone,
        c.industry AS industry,
        c.province AS province,
        c.city AS city,
        c.district AS district,
        c.address AS address,
        c.customer_level AS customerLevel,
        c.customer_source AS customerSource,
        COALESCE(
          JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat')),
          JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.enterpriseWechat')),
          JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.companyWechat')),
          JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.officialAccount'))
        ) AS wechat,
        owner.display_name AS ownerName,
        c.status AS status,
        DATE_FORMAT(c.last_follow_time, '%Y-%m-%d %H:%i') AS lastFollowTime,
        DATE_FORMAT(c.next_follow_time, '%Y-%m-%d %H:%i') AS nextFollowTime,
        DATE_FORMAT(c.created_time, '%Y-%m-%d %H:%i') AS createdTime,
        c.remark AS remark,
        CASE
          WHEN (
            COALESCE(contact_stats.contact_count, 0)
            + COALESCE(activity_stats.activity_count, 0)
            + COALESCE(opportunity_stats.opportunity_count, 0)
            + COALESCE(task_stats.task_count, 0)
            + COALESCE(approval_stats.approval_count, 0)
            + COALESCE(pool_stats.pool_count, 0)
          ) > 0 THEN 'CUSTOMER'
          ELSE 'ORGANIZATION'
        END AS nodeType,
        CASE
          WHEN (
            COALESCE(contact_stats.contact_count, 0)
            + COALESCE(activity_stats.activity_count, 0)
            + COALESCE(opportunity_stats.opportunity_count, 0)
            + COALESCE(task_stats.task_count, 0)
            + COALESCE(approval_stats.approval_count, 0)
            + COALESCE(pool_stats.pool_count, 0)
          ) > 0 THEN 1
          ELSE 0
        END AS isRealCustomer,
        COALESCE(contact_stats.contact_count, 0) AS contactCount,
        CASE
          WHEN (
            COALESCE(contact_stats.contact_count, 0)
            + COALESCE(activity_stats.activity_count, 0)
            + COALESCE(opportunity_stats.opportunity_count, 0)
            + COALESCE(task_stats.task_count, 0)
            + COALESCE(approval_stats.approval_count, 0)
            + COALESCE(pool_stats.pool_count, 0)
          ) > 0 THEN 1
          ELSE 0
        END AS hasBusinessActivity,
        DATE_FORMAT(activity_stats.latest_activity_time, '%Y-%m-%d %H:%i') AS latestActivityTime
        """;

    private static final String CUSTOMER_FROM = """
        FROM crm_customer c
        LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
        LEFT JOIN (
          SELECT
            customer_id,
            COUNT(*) AS contact_count
          FROM crm_contact
          WHERE status <> '无效'
          GROUP BY customer_id
        ) contact_stats ON contact_stats.customer_id = c.id
        LEFT JOIN (
          SELECT
            customer_id,
            COUNT(*) AS activity_count,
            MAX(activity_time) AS latest_activity_time
          FROM crm_activity_record
          WHERE is_deleted = 0
          GROUP BY customer_id
        ) activity_stats ON activity_stats.customer_id = c.id
        LEFT JOIN (
          SELECT
            customer_id,
            COUNT(*) AS opportunity_count
          FROM crm_opportunity
          GROUP BY customer_id
        ) opportunity_stats ON opportunity_stats.customer_id = c.id
        LEFT JOIN (
          SELECT
            customer_id,
            COUNT(*) AS task_count
          FROM crm_task
          GROUP BY customer_id
        ) task_stats ON task_stats.customer_id = c.id
        LEFT JOIN (
          SELECT
            target_id AS customer_id,
            COUNT(*) AS approval_count
          FROM crm_approval_request
          WHERE target_type = '客户'
          GROUP BY target_id
        ) approval_stats ON approval_stats.customer_id = c.id
        LEFT JOIN (
          SELECT
            customer_id,
            COUNT(*) AS pool_count
          FROM crm_public_pool_record
          WHERE exit_time IS NULL
          GROUP BY customer_id
        ) pool_stats ON pool_stats.customer_id = c.id
        """;

    private final JdbcTemplate jdbcTemplate;

    public CustomerMapper(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CustomerDto> findVisibleCustomersForTree() {
        String sql = """
            SELECT
            %s
            %s
            WHERE c.is_public_visible = 1
              AND c.status <> '废弃'
            ORDER BY
              c.parent_customer_id IS NOT NULL,
              c.parent_customer_id,
              c.customer_type,
              c.id
            """.formatted(CUSTOMER_COLUMNS, CUSTOMER_FROM);

        return jdbcTemplate.query(sql, new CustomerDtoRowMapper());
    }

    public Optional<CustomerDto> findById(long id) {
        String sql = """
            SELECT
            %s
            %s
            WHERE c.id = ?
            """.formatted(CUSTOMER_COLUMNS, CUSTOMER_FROM);

        return jdbcTemplate.query(sql, new CustomerDtoRowMapper(), id).stream()
            .findFirst();
    }

    public List<ContactDto> findContactsByCustomerId(long customerId) {
        String sql = """
            SELECT
              ct.id AS id,
              ct.customer_id AS customerId,
              ct.name AS name,
              ct.mobile AS mobile,
              ct.phone AS phone,
              ct.wechat AS wechat,
              ct.department_name AS departmentName,
              ct.position AS position,
              ct.contact_role AS contactRole,
              ct.influence_level AS influenceLevel,
              ct.is_primary AS isPrimary,
              ct.status AS status
            FROM crm_contact ct
            WHERE ct.customer_id = ?
              AND ct.status <> '无效'
            ORDER BY
              ct.is_primary DESC,
              ct.id ASC
            """;

        return jdbcTemplate.query(sql, new ContactDtoRowMapper(), customerId);
    }

    public List<ActivityRecordDto> findActivityRecordsByCustomerId(long customerId) {
        String sql = """
            SELECT
              a.id AS id,
              a.customer_id AS customerId,
              a.opportunity_id AS opportunityId,
              a.title AS title,
              a.activity_type AS activityType,
              a.activity_purpose AS activityPurpose,
              DATE_FORMAT(a.activity_time, '%Y-%m-%d %H:%i') AS activityTime,
              a.content AS content,
              a.customer_feedback AS customerFeedback,
              a.follow_result AS followResult,
              DATE_FORMAT(a.next_follow_time, '%Y-%m-%d %H:%i') AS nextFollowTime,
              creator.display_name AS creatorName
            FROM crm_activity_record a
            LEFT JOIN sys_user creator ON creator.id = a.created_by
            WHERE a.customer_id = ?
              AND a.is_deleted = 0
            ORDER BY
              a.activity_time DESC,
              a.id DESC
            """;

        List<ActivityRecordRow> rows = jdbcTemplate.query(sql, new ActivityRecordRowMapper(), customerId);
        if (rows.isEmpty()) {
            return List.of();
        }

        List<Long> activityIds = rows.stream()
            .map(ActivityRecordRow::id)
            .toList();
        Map<Long, List<Long>> contactIdsByActivityId = findContactIdsByActivityIds(activityIds).stream()
            .collect(Collectors.groupingBy(
                ActivityContactRelRow::activityId,
                Collectors.mapping(ActivityContactRelRow::contactId, Collectors.toCollection(ArrayList::new))
            ));

        return rows.stream()
            .map(row -> new ActivityRecordDto(
                row.id(),
                row.customerId(),
                row.opportunityId(),
                contactIdsByActivityId.getOrDefault(row.id(), List.of()),
                row.title(),
                row.activityType(),
                row.activityPurpose(),
                row.activityTime(),
                row.content(),
                row.customerFeedback(),
                row.followResult(),
                row.nextFollowTime(),
                row.creatorName()
            ))
            .toList();
    }

    public Optional<ActivityRecordDto> findActivityRecordById(long activityId) {
        String sql = """
            SELECT
              a.id AS id,
              a.customer_id AS customerId,
              a.opportunity_id AS opportunityId,
              a.title AS title,
              a.activity_type AS activityType,
              a.activity_purpose AS activityPurpose,
              DATE_FORMAT(a.activity_time, '%Y-%m-%d %H:%i') AS activityTime,
              a.content AS content,
              a.customer_feedback AS customerFeedback,
              a.follow_result AS followResult,
              DATE_FORMAT(a.next_follow_time, '%Y-%m-%d %H:%i') AS nextFollowTime,
              creator.display_name AS creatorName
            FROM crm_activity_record a
            LEFT JOIN sys_user creator ON creator.id = a.created_by
            WHERE a.id = ?
              AND a.is_deleted = 0
            """;

        return jdbcTemplate.query(sql, new ActivityRecordRowMapper(), activityId).stream()
            .findFirst()
            .map(row -> new ActivityRecordDto(
                row.id(),
                row.customerId(),
                row.opportunityId(),
                findContactIdsByActivityIds(List.of(row.id())).stream()
                    .map(ActivityContactRelRow::contactId)
                    .toList(),
                row.title(),
                row.activityType(),
                row.activityPurpose(),
                row.activityTime(),
                row.content(),
                row.customerFeedback(),
                row.followResult(),
                row.nextFollowTime(),
                row.creatorName()
            ));
    }

    public boolean isEnabledActivityType(String activityType) {
        String sql = """
            SELECT COUNT(*)
            FROM sys_dict_item
            WHERE dict_code = 'activity_type'
              AND item_value = ?
              AND enabled = 1
            """;

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, activityType);
        return count != null && count > 0;
    }

    public List<Long> findExistingContactIdsByCustomerId(long customerId, List<Long> contactIds) {
        if (contactIds.isEmpty()) {
            return List.of();
        }

        String placeholders = contactIds.stream()
            .map(ignored -> "?")
            .collect(Collectors.joining(", "));
        String sql = """
            SELECT ct.id
            FROM crm_contact ct
            WHERE ct.customer_id = ?
              AND ct.id IN (%s)
              AND ct.status <> '无效'
            ORDER BY ct.id
            """.formatted(placeholders);

        List<Object> args = new ArrayList<>();
        args.add(customerId);
        args.addAll(contactIds);
        return jdbcTemplate.queryForList(sql, Long.class, args.toArray());
    }

    public boolean opportunityBelongsToCustomer(long customerId, long opportunityId) {
        String sql = """
            SELECT COUNT(*)
            FROM crm_opportunity o
            WHERE o.customer_id = ?
              AND o.id = ?
            """;

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, customerId, opportunityId);
        return count != null && count > 0;
    }

    public boolean taskBelongsToCustomer(long customerId, long taskId) {
        String sql = """
            SELECT COUNT(*)
            FROM crm_task t
            WHERE t.customer_id = ?
              AND t.id = ?
            """;

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, customerId, taskId);
        return count != null && count > 0;
    }

    public boolean userExists(long userId) {
        String sql = """
            SELECT COUNT(*)
            FROM sys_user u
            WHERE u.id = ?
              AND u.status = '正常'
            """;

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        return count != null && count > 0;
    }

    public void insertActivity(ActivityRecordInsertCommand command) {
        String sql = """
            INSERT INTO crm_activity_record (
              id,
              title,
              customer_id,
              opportunity_id,
              task_id,
              activity_type,
              activity_purpose,
              activity_time,
              content,
              customer_feedback,
              follow_result,
              next_follow_time,
              location_text,
              created_by,
              created_time
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())
            """;

        jdbcTemplate.update(
            sql,
            command.id(),
            command.title(),
            command.customerId(),
            command.opportunityId(),
            command.taskId(),
            command.activityType(),
            command.activityPurpose(),
            formatSecond(command.activityTime()),
            command.content(),
            command.customerFeedback(),
            command.followResult(),
            formatSecond(command.nextFollowTime()),
            command.locationText(),
            command.creatorId()
        );
    }

    public void insertActivityContacts(long activityId, List<Long> contactIds) {
        if (contactIds.isEmpty()) {
            return;
        }

        String sql = "INSERT INTO crm_activity_contact_rel (activity_id, contact_id) VALUES (?, ?)";
        jdbcTemplate.batchUpdate(
            sql,
            contactIds,
            contactIds.size(),
            (preparedStatement, contactId) -> {
                preparedStatement.setLong(1, activityId);
                preparedStatement.setLong(2, contactId);
            }
        );
    }

    private List<ActivityContactRelRow> findContactIdsByActivityIds(List<Long> activityIds) {
        if (activityIds.isEmpty()) {
            return List.of();
        }

        String placeholders = activityIds.stream()
            .map(ignored -> "?")
            .collect(Collectors.joining(", "));
        String sql = """
            SELECT
              rel.activity_id AS activityId,
              rel.contact_id AS contactId
            FROM crm_activity_contact_rel rel
            WHERE rel.activity_id IN (%s)
            ORDER BY
              rel.activity_id,
              rel.contact_id
            """.formatted(placeholders);

        return jdbcTemplate.query(sql, new ActivityContactRelRowMapper(), activityIds.toArray());
    }

    public List<OpportunityDto> findOpportunitiesByCustomerId(long customerId) {
        String sql = """
            SELECT
              o.id AS id,
              o.customer_id AS customerId,
              o.opportunity_name AS opportunityName,
              owner.display_name AS ownerName,
              o.amount AS amount,
              DATE_FORMAT(o.expected_close_date, '%Y-%m-%d') AS expectedCloseDate,
              o.stage AS stage,
              CAST(o.win_rate AS UNSIGNED) AS winRate,
              o.status AS status,
              o.opportunity_source AS opportunitySource,
              o.next_action AS nextAction,
              DATE_FORMAT(latest.latest_activity_time, '%Y-%m-%d %H:%i') AS latestActivityTime
            FROM crm_opportunity o
            LEFT JOIN sys_user owner ON owner.id = o.owner_user_id
            LEFT JOIN (
              SELECT
                opportunity_id,
                MAX(activity_time) AS latest_activity_time
              FROM crm_activity_record
              WHERE is_deleted = 0
                AND opportunity_id IS NOT NULL
              GROUP BY opportunity_id
            ) latest ON latest.opportunity_id = o.id
            WHERE o.customer_id = ?
            ORDER BY
              CASE o.status
                WHEN '进行中' THEN 0
                WHEN '暂停' THEN 1
                WHEN '赢单' THEN 2
                ELSE 3
              END,
              o.expected_close_date ASC,
              o.id DESC
            """;

        return jdbcTemplate.query(sql, new OpportunityDtoRowMapper(), customerId);
    }

    public List<TaskDto> findTasksByCustomerId(long customerId) {
        String sql = """
            SELECT
              t.id AS id,
              t.customer_id AS customerId,
              t.opportunity_id AS opportunityId,
              t.task_title AS taskTitle,
              t.task_type AS taskType,
              assigner.display_name AS assignerName,
              executor.display_name AS executorName,
              DATE_FORMAT(t.due_time, '%Y-%m-%d %H:%i') AS dueTime,
              t.status AS status,
              t.priority AS priority,
              t.task_content AS taskContent,
              t.next_action AS nextAction
            FROM crm_task t
            LEFT JOIN sys_user assigner ON assigner.id = t.assigner_user_id
            LEFT JOIN sys_user executor ON executor.id = t.executor_user_id
            WHERE t.customer_id = ?
            ORDER BY
              CASE t.status
                WHEN '逾期' THEN 0
                WHEN '待处理' THEN 1
                WHEN '进行中' THEN 2
                WHEN '已完成' THEN 3
                ELSE 4
              END,
              CASE t.priority
                WHEN '紧急' THEN 0
                WHEN '重要' THEN 1
                WHEN '普通' THEN 2
                ELSE 3
              END,
              t.due_time IS NULL,
              t.due_time ASC,
              t.id DESC
            """;

        return jdbcTemplate.query(sql, new TaskDtoRowMapper(), customerId);
    }

    public List<ApprovalRequestDto> findApprovalsByCustomerId(long customerId) {
        String sql = """
            SELECT
              ar.id AS id,
              ar.target_id AS customerId,
              applicant.display_name AS applicantName,
              ar.approval_type AS approvalType,
              ar.apply_reason AS reason,
              ar.status AS status,
              DATE_FORMAT(ar.created_time, '%Y-%m-%d %H:%i') AS applyTime,
              approver.display_name AS approverName,
              ar.approve_comment AS remark
            FROM crm_approval_request ar
            LEFT JOIN sys_user applicant ON applicant.id = ar.applicant_user_id
            LEFT JOIN sys_user approver ON approver.id = ar.approver_user_id
            WHERE ar.target_type = '客户'
              AND ar.target_id = ?
            ORDER BY
              CASE ar.status
                WHEN '待审批' THEN 0
                WHEN '已通过' THEN 1
                WHEN '已驳回' THEN 2
                WHEN '已撤回' THEN 3
                ELSE 4
              END,
              ar.created_time DESC,
              ar.id DESC
            """;

        return jdbcTemplate.query(sql, new ApprovalRequestDtoRowMapper(), customerId);
    }

    public List<CustomerDuplicateMatchDto> findDuplicateByNameAndParent(
        String customerName,
        Long parentCustomerId,
        Long excludedCustomerId
    ) {
        String sql = """
            SELECT
              c.id AS customerId,
              c.customer_name AS customerName,
              c.parent_customer_id AS parentCustomerId,
              parent.customer_name AS parentCustomerName,
              c.customer_short_name AS customerShortName,
              owner.display_name AS ownerName,
              c.status AS status,
              c.customer_name AS matchedValue
            FROM crm_customer c
            LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
            LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
            WHERE c.customer_name = ?
              AND (
                (? IS NULL AND c.parent_customer_id IS NULL)
                OR c.parent_customer_id = ?
              )
              AND (? IS NULL OR c.id <> ?)
            ORDER BY c.id
            """;

        return jdbcTemplate.query(
            sql,
            new DuplicateMatchRowMapper("NAME_PARENT", "STRONG", "customerName", null, null),
            customerName,
            parentCustomerId,
            parentCustomerId,
            excludedCustomerId,
            excludedCustomerId
        );
    }

    public List<CustomerDuplicateMatchDto> findDuplicateByContactMobile(
        String contactMobile,
        Long excludedCustomerId
    ) {
        String sql = """
            SELECT
              c.id AS customerId,
              c.customer_name AS customerName,
              c.parent_customer_id AS parentCustomerId,
              parent.customer_name AS parentCustomerName,
              c.customer_short_name AS customerShortName,
              owner.display_name AS ownerName,
              c.status AS status,
              ct.mobile AS matchedValue,
              ct.id AS contactId,
              ct.name AS contactName
            FROM crm_contact ct
            JOIN crm_customer c ON c.id = ct.customer_id
            LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
            LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
            WHERE ct.mobile = ?
              AND (? IS NULL OR c.id <> ?)
            ORDER BY c.id, ct.id
            """;

        return jdbcTemplate.query(
            sql,
            new DuplicateMatchRowMapper("CONTACT_MOBILE", "STRONG", "contactMobile", "contactId", "contactName"),
            contactMobile,
            excludedCustomerId,
            excludedCustomerId
        );
    }

    public List<CustomerDuplicateMatchDto> findDuplicateByUnifiedSocialCreditCode(
        String unifiedSocialCreditCode,
        Long excludedCustomerId
    ) {
        String sql = """
            SELECT
              c.id AS customerId,
              c.customer_name AS customerName,
              c.parent_customer_id AS parentCustomerId,
              parent.customer_name AS parentCustomerName,
              c.customer_short_name AS customerShortName,
              owner.display_name AS ownerName,
              c.status AS status,
              c.unified_social_credit_code AS matchedValue
            FROM crm_customer c
            LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
            LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
            WHERE c.unified_social_credit_code = ?
              AND c.unified_social_credit_code IS NOT NULL
              AND c.unified_social_credit_code <> ''
              AND (? IS NULL OR c.id <> ?)
            ORDER BY c.id
            """;

        return jdbcTemplate.query(
            sql,
            new DuplicateMatchRowMapper("CREDIT_CODE", "STRONG", "unifiedSocialCreditCode", null, null),
            unifiedSocialCreditCode,
            excludedCustomerId,
            excludedCustomerId
        );
    }

    public List<CustomerDuplicateMatchDto> findDuplicateByShortName(
        String customerShortName,
        Long excludedCustomerId
    ) {
        String sql = """
            SELECT
              c.id AS customerId,
              c.customer_name AS customerName,
              c.parent_customer_id AS parentCustomerId,
              parent.customer_name AS parentCustomerName,
              c.customer_short_name AS customerShortName,
              owner.display_name AS ownerName,
              c.status AS status,
              c.customer_short_name AS matchedValue
            FROM crm_customer c
            LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
            LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
            WHERE c.customer_short_name IS NOT NULL
              AND c.customer_short_name <> ''
              AND c.customer_short_name LIKE CONCAT('%', ?, '%')
              AND (? IS NULL OR c.id <> ?)
            ORDER BY c.id
            """;

        return jdbcTemplate.query(
            sql,
            new DuplicateMatchRowMapper("SHORT_NAME", "WEAK", "customerShortName", null, null),
            customerShortName,
            excludedCustomerId,
            excludedCustomerId
        );
    }

    public List<Long> findParentCustomerIdsByName(String parentCustomerName) {
        String sql = """
            SELECT c.id
            FROM crm_customer c
            WHERE c.customer_name = ?
            ORDER BY c.id
            LIMIT 2
            """;

        return jdbcTemplate.queryForList(sql, Long.class, parentCustomerName);
    }

    private static Long getNullableLong(ResultSet resultSet, String columnLabel) throws SQLException {
        long value = resultSet.getLong(columnLabel);
        return resultSet.wasNull() ? null : value;
    }

    private static String formatSecond(LocalDateTime value) {
        return value == null ? null : value.format(SECOND_FORMATTER);
    }

    private static class CustomerDtoRowMapper implements RowMapper<CustomerDto> {

        @Override
        public CustomerDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new CustomerDto(
                resultSet.getLong("id"),
                resultSet.getString("customerName"),
                resultSet.getString("customerShortName"),
                resultSet.getString("customerType"),
                getNullableLong(resultSet, "parentCustomerId"),
                resultSet.getString("unifiedSocialCreditCode"),
                resultSet.getString("phone"),
                resultSet.getString("industry"),
                resultSet.getString("province"),
                resultSet.getString("city"),
                resultSet.getString("district"),
                resultSet.getString("address"),
                resultSet.getString("customerLevel"),
                resultSet.getString("customerSource"),
                resultSet.getString("wechat"),
                resultSet.getString("ownerName"),
                resultSet.getString("status"),
                resultSet.getString("lastFollowTime"),
                resultSet.getString("nextFollowTime"),
                resultSet.getString("createdTime"),
                resultSet.getString("remark"),
                resultSet.getString("nodeType"),
                resultSet.getBoolean("isRealCustomer"),
                resultSet.getInt("contactCount"),
                resultSet.getBoolean("hasBusinessActivity"),
                resultSet.getString("latestActivityTime")
            );
        }

    }

    private static class ContactDtoRowMapper implements RowMapper<ContactDto> {

        @Override
        public ContactDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new ContactDto(
                resultSet.getLong("id"),
                resultSet.getLong("customerId"),
                resultSet.getString("name"),
                resultSet.getString("mobile"),
                resultSet.getString("phone"),
                resultSet.getString("wechat"),
                resultSet.getString("departmentName"),
                resultSet.getString("position"),
                resultSet.getString("contactRole"),
                resultSet.getString("influenceLevel"),
                resultSet.getBoolean("isPrimary"),
                resultSet.getString("status")
            );
        }
    }

    private record ActivityRecordRow(
        long id,
        long customerId,
        Long opportunityId,
        String title,
        String activityType,
        String activityPurpose,
        String activityTime,
        String content,
        String customerFeedback,
        String followResult,
        String nextFollowTime,
        String creatorName
    ) {
    }

    private record ActivityContactRelRow(
        long activityId,
        long contactId
    ) {
    }

    private static class ActivityRecordRowMapper implements RowMapper<ActivityRecordRow> {

        @Override
        public ActivityRecordRow mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new ActivityRecordRow(
                resultSet.getLong("id"),
                resultSet.getLong("customerId"),
                getNullableLong(resultSet, "opportunityId"),
                resultSet.getString("title"),
                resultSet.getString("activityType"),
                resultSet.getString("activityPurpose"),
                resultSet.getString("activityTime"),
                resultSet.getString("content"),
                resultSet.getString("customerFeedback"),
                resultSet.getString("followResult"),
                resultSet.getString("nextFollowTime"),
                resultSet.getString("creatorName")
            );
        }
    }

    private static class ActivityContactRelRowMapper implements RowMapper<ActivityContactRelRow> {

        @Override
        public ActivityContactRelRow mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new ActivityContactRelRow(
                resultSet.getLong("activityId"),
                resultSet.getLong("contactId")
            );
        }
    }

    private static class OpportunityDtoRowMapper implements RowMapper<OpportunityDto> {

        @Override
        public OpportunityDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new OpportunityDto(
                resultSet.getLong("id"),
                resultSet.getLong("customerId"),
                resultSet.getString("opportunityName"),
                resultSet.getString("ownerName"),
                resultSet.getBigDecimal("amount"),
                resultSet.getString("expectedCloseDate"),
                resultSet.getString("stage"),
                resultSet.getInt("winRate"),
                resultSet.getString("status"),
                resultSet.getString("opportunitySource"),
                resultSet.getString("nextAction"),
                resultSet.getString("latestActivityTime")
            );
        }
    }

    private static class TaskDtoRowMapper implements RowMapper<TaskDto> {

        @Override
        public TaskDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new TaskDto(
                resultSet.getLong("id"),
                resultSet.getLong("customerId"),
                getNullableLong(resultSet, "opportunityId"),
                resultSet.getString("taskTitle"),
                resultSet.getString("taskType"),
                resultSet.getString("assignerName"),
                resultSet.getString("executorName"),
                resultSet.getString("dueTime"),
                resultSet.getString("status"),
                resultSet.getString("priority"),
                resultSet.getString("taskContent"),
                resultSet.getString("nextAction")
            );
        }
    }

    private static class ApprovalRequestDtoRowMapper implements RowMapper<ApprovalRequestDto> {

        @Override
        public ApprovalRequestDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new ApprovalRequestDto(
                resultSet.getLong("id"),
                resultSet.getLong("customerId"),
                resultSet.getString("applicantName"),
                resultSet.getString("approvalType"),
                resultSet.getString("reason"),
                resultSet.getString("status"),
                resultSet.getString("applyTime"),
                resultSet.getString("approverName"),
                resultSet.getString("remark")
            );
        }
    }

    private static class DuplicateMatchRowMapper implements RowMapper<CustomerDuplicateMatchDto> {

        private final String matchType;
        private final String duplicateLevel;
        private final String matchedField;
        private final String contactIdColumn;
        private final String contactNameColumn;

        DuplicateMatchRowMapper(
            String matchType,
            String duplicateLevel,
            String matchedField,
            String contactIdColumn,
            String contactNameColumn
        ) {
            this.matchType = matchType;
            this.duplicateLevel = duplicateLevel;
            this.matchedField = matchedField;
            this.contactIdColumn = contactIdColumn;
            this.contactNameColumn = contactNameColumn;
        }

        @Override
        public CustomerDuplicateMatchDto mapRow(ResultSet resultSet, int rowNum) throws SQLException {
            return new CustomerDuplicateMatchDto(
                matchType,
                duplicateLevel,
                null,
                resultSet.getLong("customerId"),
                resultSet.getString("customerName"),
                getNullableLong(resultSet, "parentCustomerId"),
                resultSet.getString("parentCustomerName"),
                resultSet.getString("customerShortName"),
                matchedField,
                resultSet.getString("matchedValue"),
                contactIdColumn == null ? null : getNullableLong(resultSet, contactIdColumn),
                contactNameColumn == null ? null : resultSet.getString(contactNameColumn),
                resultSet.getString("ownerName"),
                resultSet.getString("status"),
                List.of(),
                null,
                0
            );
        }
    }
}
