package com.incubyte.ticket.common;
import org.aspectj.lang.ProceedingJoinPoint; import org.aspectj.lang.annotation.*; import org.slf4j.*; import org.springframework.stereotype.Component;
@Aspect @Component public class AuditAspect {private static final Logger log=LoggerFactory.getLogger(AuditAspect.class);
 @Around("@annotation(com.incubyte.ticket.common.Loggable)") public Object audit(ProceedingJoinPoint p)throws Throwable{long start=System.nanoTime();try{Object result=p.proceed();log.info("action={} outcome=success durationMs={}",p.getSignature().toShortString(),(System.nanoTime()-start)/1_000_000);return result;}catch(Throwable ex){log.warn("action={} outcome=failure exception={}",p.getSignature().toShortString(),ex.getClass().getSimpleName());throw ex;}}
}
