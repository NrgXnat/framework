package org.nrg.framework.ajax.hibernate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.nrg.framework.ajax.Filter;
import org.nrg.framework.ajax.sql.NumericFilter;
import org.nrg.framework.ajax.sql.StringFilter;
import org.nrg.framework.ajax.sql.TimestampFilter;
import org.nrg.framework.orm.hibernate.AbstractHibernateDAO;
import org.nrg.framework.orm.hibernate.BaseHibernateEntity;
import org.nrg.framework.orm.hibernate.QueryBuilder;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Arrays;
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
    public <E extends BaseHibernateEntity> Predicate makeCriterion(QueryBuilder<E> builder, String property) {
        Predicate predicate = null;
        if (!orFilters.isEmpty()) {
            Predicate[] subCriteria = getSubCriteria(orFilters, builder, property);
            predicate = builder.or(subCriteria);
        }
        if (!andFilters.isEmpty()) {
            Predicate[] subCriteria = getSubCriteria(andFilters, builder, property);
            predicate = predicate != null
                        ? builder.and(builder.and(subCriteria), predicate)
                        : builder.and(subCriteria);
        }
        if (predicate != null) {
            return predicate;
        }
        switch (operator) {
            case EQ:
            case NE:
            case LT:
            case GT:
            case LE:
            case GE:
                value = handleLongType(value, builder.getJavaType(property));
                break;
            case IN:
                values = Arrays.stream(values).map(value1 -> handleLongType(value1, builder.getJavaType(property))).toArray();
            case BETWEEN:
                lo = handleLongType(lo, builder.getJavaType(property));
                hi = handleLongType(hi, builder.getJavaType(property));
                break;
            case ILIKE:
            case LIKE:
            default:
                if (!(value instanceof String)) {
                    throw new RuntimeException("You must pass a string to like or ilike");
                }
                break;
        }
        switch (operator) {
            case EQ:
                predicate = builder.eq(property, value);
                break;
            case NE:
                predicate = builder.ne(property, value);
                break;
            case LT:
                predicate = builder.lt(property, value);
                break;
            case GT:
                predicate = builder.gt(property, value);
                break;
            case LE:
                predicate = builder.le(property, value);
                break;
            case GE:
                predicate = builder.ge(property, value);
                break;
            case IN:
                predicate = builder.in(property, values);
                break;
            case BETWEEN:
                predicate = builder.between(property, lo, hi);
                break;
            case LIKE:
                predicate = builder.like(property, (String) value);
                break;
            case ILIKE:
            default:
                predicate = builder.ilike(property, (String) value);
                break;
        }
        return not ? builder.not(predicate) : predicate;
    }

    private <E extends BaseHibernateEntity> Predicate[] getSubCriteria(List<HibernateFilter> filters, QueryBuilder<E> builder, String property) {
        return filters.stream()
                      .map(f -> f.makeCriterion(builder, property))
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
