package hattabi.youness.aspects;

import java.util.Arrays;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class LoggingAspect {
    @Around("execution(* hattabi.youness..*.*(..)) && !within(hattabi.youness.aspect..*)")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        String sig = pjp.getSignature().toShortString();
        System.out.println("[LOG] -> " + sig + " args=" + Arrays.toString(pjp.getArgs()));
        long t0 = System.nanoTime();
        try {
            Object result = pjp.proceed();
            System.out.println("[LOG] <- " + sig + " (" + (System.nanoTime() - t0) / 1000 + " µs)");
            return result;
        } catch (Throwable t) {
            System.out.println("[LOG] !! " + sig + " threw " + t);
            throw t;
        }
    }
}
