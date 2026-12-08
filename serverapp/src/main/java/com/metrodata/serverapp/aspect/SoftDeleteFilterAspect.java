package com.metrodata.serverapp.aspect;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class SoftDeleteFilterAspect {

    @PersistenceContext
    private EntityManager entityManager;

    @Around("@annotation(com.metrodata.serverapp.annotation.ActiveOnly) || @within(com.metrodata.serverapp.annotation.ActiveOnly)")
    public Object applySoftDeleteFilter(ProceedingJoinPoint joinPoint) throws Throwable {
        Session session = entityManager.unwrap(Session.class);

        boolean wasAlreadyEnabled = session.getEnabledFilter("deletedFilter") != null;

        if (!wasAlreadyEnabled) {
            session.enableFilter("deletedFilter");
        }

        try {
            return joinPoint.proceed();
        } finally {
            if (!wasAlreadyEnabled) {
                session.disableFilter("deletedFilter");
            }
        }
    }
}
