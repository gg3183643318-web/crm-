package com.company.crm.contact;

import java.util.List;
import java.util.Locale;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnProperty(name = "crm.customer.repository", havingValue = "demo")
public class DemoContactRepository implements ContactRepository {

    @Override
    public List<ContactListItemDto> findContacts(Long customerId, String keyword) {
        String normalizedKeyword = normalizeKeyword(keyword);
        return allContacts().stream()
            .filter(contact -> customerId == null || contact.customerId() == customerId)
            .filter(contact -> normalizedKeyword == null || matchesKeyword(contact, normalizedKeyword))
            .toList();
    }

    private static List<ContactListItemDto> allContacts() {
        return List.of(
            new ContactListItemDto(
                103,
                "邓海波",
                "13691768203",
                null,
                "厂长",
                "厂长",
                "关键决策人",
                true,
                3,
                "中心城水厂",
                "水厂",
                "侯志刚",
                "2026-06-07 21:49",
                "拜访中心城水厂，了解加药系统改造计划"
            ),
            new ContactListItemDto(
                101,
                "徐耀琳",
                "13713917218",
                "xyl-water",
                "部长",
                "管网部部长",
                "影响人",
                false,
                3,
                "中心城水厂",
                "水厂",
                "侯志刚",
                "2026-06-07 21:49",
                "拜访中心城水厂，了解加药系统改造计划"
            ),
            new ContactListItemDto(
                102,
                "许龙",
                "13590146030",
                null,
                "部长",
                "生产部部长",
                "使用人",
                false,
                3,
                "中心城水厂",
                "水厂",
                "侯志刚",
                "2026-06-12 10:30",
                "电话确认生产部现有设备情况"
            )
        );
    }

    private static String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean matchesKeyword(ContactListItemDto contact, String keyword) {
        return contains(contact.name(), keyword)
            || contains(contact.mobile(), keyword)
            || contains(contact.wechat(), keyword)
            || contains(contact.title(), keyword)
            || contains(contact.customerName(), keyword);
    }

    private static boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }
}
