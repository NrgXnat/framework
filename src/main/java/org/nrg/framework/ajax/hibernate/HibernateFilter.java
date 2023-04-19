package org.nrg.framework.ajax.hibernate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.InvalidMappingException;
import org.nrg.framework.ajax.Filter;
import org.nrg.framework.ajax.sql.NumericFilter;
import org.nrg.framework.ajax.sql.StringFilter;
import org.nrg.framework.ajax.sql.TimestampFilter;
import org.nrg.framework.orm.hibernate.AbstractHibernateDAO;
import org.nrg.framework.orm.hibernate.BaseHibernateEntity;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Provides filtering for {@link HibernatePaginatedRequest Hibernate-based paginated requests}. This is the <i>only</i>
 * filter you should use when filtering Hibernate services and DAOs that extend {@link AbstractHibernateDAO}. The other
 * core implementations–{@link NumericFilter}, {@link StringFilter}, and {@link TimestampFilter}–should only be used for
 * handling pure SQL queries.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude
public class HibernateFilter extends Filter {
    @Builder.Default
    private       boolean               not        = false;
    @Builder.Default
    private       Object                value      = null;
    @Builder.Default
    private       Object[]              values     = null;
    @Builder.Default
    private       Object                lo         = null;
    @Builder.Default
    private       Object                hi         = null;
    @Builder.Default
    private       Operator              operator   = null;
    @Builder.Default
    private final List<HibernateFilter> andFilters = new ArrayList<>();
    @Builder.Default
    private final List<HibernateFilter> orFilters  = new ArrayList<>();

    @JsonIgnore
    public <E extends BaseHibernateEntity> Predicate makeCriterion(CriteriaBuilder criteriaBuilder, Root<E> root, String property) {
        Predicate predicate = null;
        if (!orFilters.isEmpty()) {
            predicate = criteriaBuilder.or(getSubCriteria(orFilters, criteriaBuilder, root, property));
        }
        if (!andFilters.isEmpty()) {
            Predicate[] subCriteria = getSubCriteria(andFilters, criteriaBuilder, root, property);
            predicate = predicate != null
                        ? criteriaBuilder.and(criteriaBuilder.and(subCriteria), predicate)
                        : criteriaBuilder.and(subCriteria);
        }
        if (predicate != null) {
            return predicate;
        }
        Class<?> propertyType = root.getModel().getAttribute(property).getJavaType();
        switch (operator) {
            case EQ:
            case NE:
            case LT:
            case GT:
            case LE:
            case GE:
                value = handleLongType(value, propertyType);
                break;
            case IN:
                values = Arrays.stream(values).map(value1 -> handleLongType(value1, propertyType)).toArray();
            case BETWEEN:
                lo = handleLongType(lo, propertyType);
                hi = handleLongType(hi, propertyType);
                break;
            case ILIKE:
            case LIKE:
            default:
                if (!(value instanceof String)) {
                    throw new RuntimeException("You must pass a string to like or ilike");
                }
                break;
        }
        Expression<?> expression = root.get(property);
        switch (operator) {
            case EQ:
                predicate = criteriaBuilder.equal(expression, value);
                break;
            case NE:
                predicate = criteriaBuilder.notEqual(expression, value);
                break;
            case LT:
                predicate = criteriaBuilder.lt(expression.as(Number.class), (Number) value);
                break;
            case GT:
                predicate = criteriaBuilder.gt(expression.as(Number.class), (Number) value);
                break;
            case LE:
                predicate = criteriaBuilder.le(expression.as(Number.class), (Number) value);
                break;
            case GE:
                predicate = criteriaBuilder.ge(expression.as(Number.class), (Number) value);
                break;
            case IN:
                predicate = criteriaBuilder.in(expression).in(values);
                break;
            case BETWEEN:
                Class<?> javaType = expression.getJavaType();
                if (Integer.class.isAssignableFrom(javaType)) {
                    predicate = criteriaBuilder.between(expression.as(Integer.class), (int) lo, (int) hi);
                } else if (Long.class.isAssignableFrom(javaType)) {
                    predicate = criteriaBuilder.between(expression.as(Long.class), (long) lo, (long) hi);
                } else if (Float.class.isAssignableFrom(javaType)) {
                    predicate = criteriaBuilder.between(expression.as(Float.class), (float) lo, (float) hi);
                } else if (Double.class.isAssignableFrom(javaType)) {
                    predicate = criteriaBuilder.between(expression.as(Double.class), (double) lo, (double) hi);
                } else if (Date.class.isAssignableFrom(javaType)) {
                    predicate = criteriaBuilder.between(expression.as(Date.class), (Date) lo, (Date) hi);
                } else {
                    throw new InvalidMappingException("The property \"" + property + "\"'s type " + javaType.getName() + " does not match the type (" + lo.getClass().getName() + ") of the lower and upper bounds", root.getModel().getName(), property);
                }
                break;
            case LIKE:
                predicate = criteriaBuilder.like(expression.as(String.class), (String) value);
                break;
            case ILIKE:
            default:
                predicate = criteriaBuilder.like(criteriaBuilder.upper(expression.as(String.class)), (String) value);
                break;
        }
        return not ? criteriaBuilder.not(predicate) : predicate;
    }

    private <E extends BaseHibernateEntity> Predicate[] getSubCriteria(List<HibernateFilter> filters, CriteriaBuilder builder, Root<E> root, String property) {
        return filters.stream()
                      .map(f -> f.makeCriterion(builder, root, property))
                      .toArray(Predicate[]::new);
    }

    /**
     * Jackson deserializes numbers to Integer unless they are >32b, but Hibernate needs Longs
     *
     * @param v    the deserialized value
     * @param type the column type
     *
     * @return the value with proper type
     */
    private Object handleLongType(Object v, Class<?> type) {
        return v instanceof Number && type.isAssignableFrom(Long.class)
               ? ((Number) v).longValue()
               : v;
    }

    public enum Operator {
        EQ("eq"),
        NE("ne"),
        LT("lt"),
        GT("gt"),
        LE("le"),
        GE("ge"),
        LIKE("like"),
        ILIKE("ilike"),
        IN("in"),
        BETWEEN("between");

        final String op;

        Operator(String op) {
            this.op = op;
        }

        @SuppressWarnings({"unused", "RedundantSuppression"})
        @JsonValue
        public String getOp() {
            return op;
        }
    }
}
