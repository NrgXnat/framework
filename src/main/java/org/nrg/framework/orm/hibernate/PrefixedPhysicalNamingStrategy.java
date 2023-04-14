package org.nrg.framework.orm.hibernate;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

@Slf4j
public class PrefixedPhysicalNamingStrategy extends CamelCaseToUnderscoresNamingStrategy {
    private final String _prefix;

    public PrefixedPhysicalNamingStrategy(final String prefix) {
        super();
        _prefix = StringUtils.appendIfMissing(prefix, "_");
        log.debug("Set Hibernate table prefix to {}", prefix);
    }

    @Override
    public Identifier toPhysicalTableName(final Identifier name, final JdbcEnvironment environment) {
        return Identifier.toIdentifier(StringUtils.prependIfMissing(super.toPhysicalTableName(name, environment).getText(), _prefix));
    }
}
