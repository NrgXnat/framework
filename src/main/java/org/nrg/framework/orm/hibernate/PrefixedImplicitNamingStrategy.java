package org.nrg.framework.orm.hibernate;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

@Slf4j
public class PrefixedImplicitNamingStrategy extends PhysicalNamingStrategyStandardImpl {
    private final String _prefix;

    public PrefixedImplicitNamingStrategy(final String prefix) {
        super();
        _prefix = StringUtils.appendIfMissing(prefix, "_");
        log.debug("Set Hibernate table prefix to {}", prefix);
    }

    @Override
    public Identifier toPhysicalTableName(final Identifier name, final JdbcEnvironment jdbcEnvironment) {
        return Identifier.toIdentifier(StringUtils.prependIfMissing(name.getText(), _prefix));
    }
}
