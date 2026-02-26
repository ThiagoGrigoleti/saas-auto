package com.vehicledealer.inventory.audit;

import com.vehicledealer.core.context.TenantContext;
import org.hibernate.envers.RevisionListener;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuditRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        CustomRevisionEntity rev = (CustomRevisionEntity) revisionEntity;

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            rev.setUserId(authentication.getName());
        }

        String tenantId = TenantContext.getTenantId();
        if (tenantId != null) {
            rev.setTenantId(tenantId);
        }
    }
}
