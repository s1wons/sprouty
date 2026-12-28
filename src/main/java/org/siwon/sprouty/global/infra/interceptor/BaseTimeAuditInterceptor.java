package org.siwon.sprouty.global.infra.interceptor;

import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.siwon.sprouty.global.common.model.BaseTime;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * {@link BaseTime} 클래스를 상속받는 도메인 클래스를 대상으로 {@code INSERT} 또는 {@code UPDATE} 작업 수행시 각각의 날짜 정보들을 자동 주입하는 인터셉터
 *
 * @author 박 시 원
 * @version 1.0
 */
@Intercepts({
    @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})})
public class BaseTimeAuditInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        // 마이바티스에서 SQL 실행을 담당하는 내부 메소드 호출시 전달되는 인자들을 가져온다.
        Object[] args = invocation.getArgs();

        // 전달된 인자에서 실행될 매퍼 태그 및 쿼리문에 대한 정보를 가져온다.
        MappedStatement statement = (MappedStatement) args[0];
        SqlCommandType sqlCommandType = statement.getSqlCommandType();
        if (isNotAuditable(sqlCommandType)) {
            return invocation.proceed();
        }

        // 매퍼 메소드 호출시 전달된 실제 파라미터 정보를 가져온다.
        Object parameter = args[1];
        LocalDateTime now = LocalDateTime.now();
        /* @Param 어노테이션을 통해 파라미터가 전달될 경우 동일 객체의 중복 바인딩 방지 */
        if (parameter instanceof MapperMethod.ParamMap<?> paramMap) {
            Set<Object> audited = new HashSet<>();
            for (Object value : paramMap.values()) {
                if (value != null && audited.add(value)) {
                    resolveArguments(sqlCommandType, value, now);
                }
            }
        } else {
            resolveArguments(sqlCommandType, parameter, now);
        }
        return invocation.proceed();
    }

    private void resolveArguments(SqlCommandType sqlCommandType, Object parameter, LocalDateTime dateTime) {
        /* 여러 파라미터 객체가 리스트 또는 컬렉션 형태로 전달될 경우 */
        if (parameter instanceof Collection<?> collection) {
            for (Object value : collection) {
                setAuditingTime(sqlCommandType, value, dateTime);
            }
        } else {
            setAuditingTime(sqlCommandType, parameter, dateTime);
        }
    }

    private void setAuditingTime(SqlCommandType sqlCommandType, Object parameter, LocalDateTime dateTime) {
        if (parameter instanceof BaseTime baseTime) {
            if (sqlCommandType == SqlCommandType.INSERT) {
                baseTime.preInsert(dateTime);
            } else if (sqlCommandType == SqlCommandType.UPDATE) {
                baseTime.preUpdate(dateTime);
            }
        }
    }

    private boolean isNotAuditable(SqlCommandType sqlCommandType) {
        return sqlCommandType != SqlCommandType.INSERT && sqlCommandType != SqlCommandType.UPDATE;
    }
}