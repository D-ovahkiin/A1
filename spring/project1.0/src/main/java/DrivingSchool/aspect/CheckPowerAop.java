package DrivingSchool.aspect;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import DrivingSchool.annotation.CheckPower;
import DrivingSchool.service.LoginService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Aspect
@Component

public class CheckPowerAop {

	@PersistenceContext
	private EntityManager entityManager;

	@Pointcut("@annotation(DrivingSchool.annotation.CheckPower)")
	public void CheckPower() {

	}

	@Autowired
	private LoginService loginService;

	@Around("CheckPower()")
	public Object checkPower(ProceedingJoinPoint joinPoint) throws Throwable {
	    CheckPower checkPower = ((MethodSignature) joinPoint.getSignature()).getMethod()
	            .getAnnotation(CheckPower.class);
	    String requiredPermission = checkPower.permisson();

	    Object[] args = joinPoint.getArgs();
	    String userid = null;

	    if (args != null && args.length > 0) {
	        // 遍历所有参数，查找包含 userid 的字段或键
	        for (Object arg : args) {
	            if (arg == null) continue;

	            // 如果参数是 String 类型，直接获取
	            if (arg instanceof String) {
	                userid = arg.toString().replace("\"", "");
	                break;
	            }
	            
	            // 尝试从 Map 类型参数中获取
	            if (arg instanceof Map) {
	                Map<?, ?> map = (Map<?, ?>) arg;
	                if (map.containsKey("userid")) {
	                    Object value = map.get("userid");
	                    if (value != null) {
	                        userid = value.toString().replace("\"", "");
	                        break;
	                    }
	                }
	            }

	            // 尝试通过反射获取对象的 userid 字段
	            try {
	                Field field = arg.getClass().getDeclaredField("userid");
	                field.setAccessible(true);
	                Object value = field.get(arg);
	                if (value != null) {
	                    userid = value.toString().replace("\"", "");
	                    break;
	                }
	            } catch (NoSuchFieldException | IllegalAccessException e) {
	                // 忽略异常，继续查找下一个参数
	            }

	            
	        }

	        // 如果未找到 userid，抛出异常或处理逻辑
	        if (userid == null) {
	            throw new RuntimeException("未找到 userid 参数");
	        }

	        List<String> cachepermission = loginService.readPermission(userid);
	        if (cachepermission.contains("*:*:*")) {
	            return joinPoint.proceed();
	        }

	        if (!cachepermission.contains(requiredPermission)) {
	            throw new RuntimeException("未授权，请联系管理员授权");
	        }
	        System.out.println("请求id为: " + userid);
	    }
	    return joinPoint.proceed();
	}

}
