package com.vehicledealer.financial.config.audit;

import com.vehicledealer.financial.shared.UserContext;
import org.hibernate.envers.RevisionListener;

public class AuditRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        CustomRevisionEntity customRevision = (CustomRevisionEntity) revisionEntity;
        String userId = UserContext.getUserId();
        
        if (userId != null) {
            customRevision.setUserId(userId);
        } else {
            customRevision.setUserId("anonymous");
        }
    }
}
