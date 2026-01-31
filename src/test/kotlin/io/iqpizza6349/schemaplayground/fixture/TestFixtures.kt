package io.iqpizza6349.schemaplayground.fixture

import io.iqpizza6349.schemaplayground.data.domain.*
import io.iqpizza6349.schemaplayground.project.domain.DatabaseDialect
import io.iqpizza6349.schemaplayground.project.domain.Project
import io.iqpizza6349.schemaplayground.project.query.ProjectRow

object TestFixtures {

    fun createProject(
        id: Long? = null,
        name: String = "test_project",
        targetDialect: DatabaseDialect = DatabaseDialect.H2,
        tables: List<TableDef> = emptyList()
    ): Project = Project(
        id = id,
        name = name,
        targetDialect = targetDialect,
        tables = tables
    )

    fun createTable(
        id: Long? = null,
        projectId: Long = 1L,
        name: String = "test_table",
        columns: List<ColumnDef> = emptyList(),
        primaryKey: PrimaryKeyDef? = null,
        uniqueConstraints: List<UniqueConstraintDef> = emptyList(),
        indexes: List<IndexDef> = emptyList()
    ): TableDef = TableDef(
        id = id,
        projectId = projectId,
        name = name,
        columns = columns,
        primaryKey = primaryKey,
        uniqueConstraints = uniqueConstraints,
        indexes = indexes
    )

    fun createColumn(
        name: String = "test_column",
        logicalType: LogicalType = LogicalType.STRING,
        length: Int? = 255,
        scale: Int? = null,
        nullable: Boolean = true,
        defaultValue: String? = null,
        autoIncrement: Boolean = false,
        ordinal: Int = 0,
    ): ColumnDef = ColumnDef(
        name = name,
        logicalType = logicalType,
        length = length,
        scale = scale,
        nullable = nullable,
        defaultValue = defaultValue,
        autoIncrement = autoIncrement,
        ordinal = ordinal
    )

    fun createPrimaryKey(
        vararg columnNames: String
    ): PrimaryKeyDef = PrimaryKeyDef.fromColumnNames(columnNames.toList())

    fun createIndex(
        name: String = "idx_test",
        columnNames: List<String> = listOf("test_column"),
        unique: Boolean = false
    ): IndexDef = IndexDef.fromColumnNames(name, columnNames, unique)

    fun createUniqueConstraint(
        name: String? = "uk_test",
        columnNames: List<String> = listOf("test_column")
    ): UniqueConstraintDef = UniqueConstraintDef.fromColumnNames(name, columnNames)

    fun createProjectRow(
        id: Long = 1L,
        name: String = "test_project",
        targetDialect: String = "H2"
    ): ProjectRow = ProjectRow(
        id = id,
        name = name,
        targetDialect = targetDialect
    )

    fun createTableWithColumns(
        id: Long? = null,
        projectId: Long = 1L,
        name: String = "test_table"
    ): TableDef = createTable(
        id = id,
        projectId = projectId,
        name = name,
        columns = listOf(
            createColumn("id", LogicalType.LONG, nullable = false),
            createColumn("name", LogicalType.STRING, length = 100, nullable = false),
            createColumn("email", LogicalType.STRING, length = 255),
            createColumn("created_at", LogicalType.TIMESTAMP)
        ),
        primaryKey = createPrimaryKey("id")
    )

    fun createTableWithAllFeatures(
        id: Long? = null,
        projectId: Long = 1L,
        name: String = "full_table"
    ): TableDef = createTable(
        id = id,
        projectId = projectId,
        name = name,
        columns = listOf(
            createColumn("id", LogicalType.LONG, nullable = false),
            createColumn("name", LogicalType.STRING, length = 100, nullable = false),
            createColumn("email", LogicalType.STRING, length = 255, nullable = false),
            createColumn("age", LogicalType.INT),
            createColumn("salary", LogicalType.DECIMAL, length = 10, scale = 2),
            createColumn("is_active", LogicalType.BOOLEAN, defaultValue = "true"),
            createColumn("created_at", LogicalType.TIMESTAMP)
        ),
        primaryKey = createPrimaryKey("id"),
        uniqueConstraints = listOf(
            createUniqueConstraint("uk_email", listOf("email"))
        ),
        indexes = listOf(
            createIndex("idx_name", listOf("name")),
            createIndex("idx_email_active", listOf("email", "is_active"))
        )
    )
}
