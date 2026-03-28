package com.bank.eip.infrastructure.persistence.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "quick_link")
public class QuickLinkEntity {

    @Id
    @Column(name = "quick_link_id")
    private String quickLinkId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "target_url", nullable = false)
    private String targetUrl;

    @Column(name = "icon_key")
    private String iconKey;

    @Column(name = "role_visibility", nullable = false)
    private String roleVisibility;

    @Column(name = "default_order", nullable = false)
    private int defaultOrder;

    public String getQuickLinkId() {
        return quickLinkId;
    }

    public void setQuickLinkId(String quickLinkId) {
        this.quickLinkId = quickLinkId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public String getIconKey() {
        return iconKey;
    }

    public void setIconKey(String iconKey) {
        this.iconKey = iconKey;
    }

    public String getRoleVisibility() {
        return roleVisibility;
    }

    public void setRoleVisibility(String roleVisibility) {
        this.roleVisibility = roleVisibility;
    }

    public int getDefaultOrder() {
        return defaultOrder;
    }

    public void setDefaultOrder(int defaultOrder) {
        this.defaultOrder = defaultOrder;
    }
}
