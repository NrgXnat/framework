package org.nrg.framework.ajax.hibernate;

import lombok.experimental.SuperBuilder;
import org.apache.commons.collections.MapUtils;
import org.nrg.framework.ajax.PaginatedRequest;
import org.nrg.framework.orm.hibernate.QueryBuilder;

import javax.annotation.Nonnull;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Order;
import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@SuperBuilder(toBuilder = true)
public abstract class HibernatePaginatedRequest extends PaginatedRequest {
    private final QueryBuilder<?> _queryBuilder;

    protected HibernatePaginatedRequest(final QueryBuilder<?> queryBuilder) {
        _queryBuilder = queryBuilder;
    }

    public boolean hasFilters() {
        return !MapUtils.isEmpty(filtersMap);
    }

    @Nonnull
    public List<Expression<?>> getCriterion() {
        final Map<String, HibernateFilter> filters = filtersMap.entrySet()
                                                               .stream()
                                                               .filter(entry -> HibernateFilter.class.isAssignableFrom(entry.getValue().getClass()))
                                                               .map(entry -> new AbstractMap.SimpleEntry<>(entry.getKey(), (HibernateFilter) entry.getValue()))
                                                               .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        if (filters.isEmpty()) {
            throw new RuntimeException("Invalid filter");
        }

        return filters.entrySet().stream().map(entry -> entry.getValue().makeCriterion(_queryBuilder, entry.getKey())).collect(Collectors.toList());
    }

    public Order getOrder() {
        return _queryBuilder.getOrder(getSortDir(), getSortColumn());
    }
}
