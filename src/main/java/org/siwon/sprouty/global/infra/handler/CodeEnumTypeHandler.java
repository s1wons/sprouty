package org.siwon.sprouty.global.infra.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * {@link CodeEnum} 인터페이스를 구현한 열거형과 데이터베이스 문자열 코드 간의 상호 변환을 담당하는 마이바티스 타입 핸들러
 *
 * @author 박 시 원
 * @version 1.0
 * @param <E> {@link CodeEnum} 인터페이스 구현체인 열거형 타입
 */
@MappedTypes(CodeEnum.class)
public class CodeEnumTypeHandler<E extends Enum<E> & CodeEnum> extends BaseTypeHandler<E> {

    private final Class<E> type;

    private final E[] enums;

    public CodeEnumTypeHandler(Class<E> type) {
        if (type == null) {
            throw new IllegalArgumentException("Type argument cannot be null.");
        }
        this.type = type;
        this.enums = type.getEnumConstants();
        if (!type.isInterface() && this.enums == null) {
            throw new IllegalArgumentException(type.getSimpleName() + " does not represent an enum type.");
        }
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, E parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.getCode());
    }

    @Override
    public E getNullableResult(ResultSet rs, String columnName) throws SQLException {
        final String code = rs.getString(columnName);
        return rs.wasNull() ? null : lookup(code);
    }

    @Override
    public E getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        final String code = rs.getString(columnIndex);
        return rs.wasNull() ? null : lookup(code);
    }

    @Override
    public E getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        final String code = cs.getString(columnIndex);
        return cs.wasNull() ? null : lookup(code);
    }

    private E lookup(String code) {
        for (E e : enums) {
            if (e.getCode().equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException(
                "Unknown code '" + code + "' for '" + type.getSimpleName() + "'.");
    }
}