package com.vehicledealer.inventory.security.tenant;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Aspect
@Component
public class TenantAspect {

    private static final Logger logger = LoggerFactory.getLogger(TenantAspect.class);

    @PersistenceContext
    private EntityManager entityManager;

    // Run before any Repository method execution
    @Before("execution(* com.vehicledealer.inventory..*Repository.*(..))")
    public void enableTenantFilter() {
        String tenantId = TenantContext.getTenantId();

        if (tenantId != null) {
            try {
                org.hibernate.Filter filter = entityManager.unwrap(Session.class).enableFilter("tenantFilter");
                filter.setParameter("tenantId", tenantId);
                logger.trace("Enabled tenantFilter for tenant: {}", tenantId);
            } catch (Exception e) {
                logger.error("Failed to enable tenant filter", e);
            }
        } else {
            logger.warn("No TenantID in context. Filter NOT enabled. Be careful.");
        }
    }
}
