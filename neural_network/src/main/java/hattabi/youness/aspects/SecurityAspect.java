package hattabi.youness.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import hattabi.youness.security.Role;
import hattabi.youness.security.SecurityContext;

@Aspect
public class SecurityAspect {

    @Before("execution(* hattabi.youness.core.NeuralNetwork.train(..)) || execution(* hattabi.youness.core.NeuralNetwork.fit(..))")
    public void checkAdmin(JoinPoint jp) {
        SecurityContext ctx = SecurityContext.INSTANCE;
        if (!ctx.isAuthenticated() || !ctx.hasRole(Role.ADMIN))
            throw new SecurityException("ADMIN role required for " + jp.getSignature().getName());
    }

    @Before("execution(* hattabi.youness.core.NeuralNetwork.predict(..))")
    public void checkAuthenticated(JoinPoint jp) {
        if (!SecurityContext.INSTANCE.isAuthenticated())
            throw new SecurityException("Authentication required for predict()");
    }
}
