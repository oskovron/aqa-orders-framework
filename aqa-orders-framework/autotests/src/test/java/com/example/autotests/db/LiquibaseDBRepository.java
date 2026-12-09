package com.example.autotests.db;

import com.example.autotests.env.TestEnvironment;
import io.qameta.allure.Step;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.reflect.ConstructorMapper;

import java.util.List;

public final class LiquibaseDBRepository {

    private final Jdbi jdbi;

    public LiquibaseDBRepository() {
        this.jdbi = Jdbi.create(TestEnvironment.dbJdbcUrl(), TestEnvironment.dbUser(), TestEnvironment.dbPassword());
    }

    @Step("DB: select applied Liquibase changesets")
    public List<DBChangelogRow> findAppliedChangesets() {
        return jdbi.withHandle(handle -> handle
                .createQuery("""
                        SELECT id, author, exectype
                        FROM databasechangelog
                        ORDER BY orderexecuted
                        """)
                .map(ConstructorMapper.of(DBChangelogRow.class))
                .list());
    }
}
