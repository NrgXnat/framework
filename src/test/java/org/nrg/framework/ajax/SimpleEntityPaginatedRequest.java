package org.nrg.framework.ajax;

import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.nrg.framework.ajax.hibernate.HibernatePaginatedRequest;
import org.nrg.framework.orm.hibernate.QueryBuilder;

@SuperBuilder(toBuilder = true)
public class SimpleEntityPaginatedRequest extends HibernatePaginatedRequest {
    public SimpleEntityPaginatedRequest(final QueryBuilder<SimpleEntity> queryBuilder) {
        super(queryBuilder);
    }

    @Override
    protected String getDefaultSortColumn() {
        return "id";
    }
}
