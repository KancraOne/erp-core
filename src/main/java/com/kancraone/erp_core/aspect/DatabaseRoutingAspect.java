package com.kancraone.erp_core.aspect;

import com.kancraone.erp_core.annotation.ReadOnlyRepository;
import com.kancraone.erp_core.annotation.WriteRepository;
import com.kancraone.erp_core.config.database.DatabaseContextHolder;
import com.kancraone.erp_core.config.database.DatabaseType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@Order(1)
public class DatabaseRoutingAspect {

    @Around("@annotation(readOnlyRepository) || @within(readOnlyRepository)")
    public Object routeToReadDatabase(ProceedingJoinPoint joinPoint, ReadOnlyRepository readOnlyRepository) throws Throwable {
        try {
            DatabaseContextHolder.setDatabaseType(DatabaseType.READ);
            log.debug("Routing to READ database for method: {}", joinPoint.getSignature().getName());
            return joinPoint.proceed();
        } finally {
            DatabaseContextHolder.clearDatabaseType();
        }
    }

    @Around("@annotation(writeRepository) || @within(writeRepository)")
    public Object routeToWriteDatabase(ProceedingJoinPoint joinPoint, WriteRepository writeRepository) throws Throwable {
        try {
            DatabaseContextHolder.setDatabaseType(DatabaseType.WRITE);
            log.debug("Routing to WRITE database for method: {}", joinPoint.getSignature().getName());
            return joinPoint.proceed();
        } finally {
            DatabaseContextHolder.clearDatabaseType();
        }
    }

    @Around("execution(* com.kancraone.erp_core.repository..*(..))")
    public Object routeBasedOnMethodName(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName().toLowerCase();
        
        try {
            if (isReadOperation(methodName)) {
                DatabaseContextHolder.setDatabaseType(DatabaseType.READ);
                log.debug("Auto-routing to READ database for method: {}", joinPoint.getSignature().getName());
            } else {
                DatabaseContextHolder.setDatabaseType(DatabaseType.WRITE);
                log.debug("Auto-routing to WRITE database for method: {}", joinPoint.getSignature().getName());
            }
            
            return joinPoint.proceed();
        } finally {
            DatabaseContextHolder.clearDatabaseType();
        }
    }

    private boolean isReadOperation(String methodName) {
        return methodName.startsWith("find") ||
               methodName.startsWith("get") ||
               methodName.startsWith("read") ||
               methodName.startsWith("count") ||
               methodName.startsWith("exists") ||
               methodName.startsWith("select") ||
               methodName.startsWith("search") ||
               methodName.startsWith("list") ||
               methodName.startsWith("query");
    }
}
