package diego.com.herramientas.config

import diego.com.herramientas.repository.ProductRepository
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.orm.jpa.JpaTransactionManager
import javax.sql.DataSource
import jakarta.persistence.EntityManagerFactory

@Configuration
@EnableJpaRepositories(
    basePackageClasses = [ProductRepository::class],
    entityManagerFactoryRef = "productEntityManagerFactory",
    transactionManagerRef = "productTransactionManager"
)
class ProductDatabaseConfig {
    @Bean
    @ConfigurationProperties("app.datasource.products")
    fun productDataSourceProperties() = DataSourceProperties()

    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.products.hikari")
    fun productDataSource(
        @Qualifier("productDataSourceProperties") properties: DataSourceProperties
    ): DataSource = properties.initializeDataSourceBuilder().type(HikariDataSource::class.java).build()

    @Bean
    fun productFlyway(@Qualifier("productDataSource") dataSource: DataSource): Flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .baselineOnMigrate(true)
            .load()
            .also { it.migrate() }

    @Bean
    @Primary
    fun productEntityManagerFactory(
        @Qualifier("productDataSource") dataSource: DataSource
    ): LocalContainerEntityManagerFactoryBean =
        LocalContainerEntityManagerFactoryBean().apply {
            setDataSource(dataSource)
            setPackagesToScan("diego.com.herramientas.model")
            jpaVendorAdapter = HibernateJpaVendorAdapter()
            setPersistenceUnitName("products")
            setJpaPropertyMap(mapOf("hibernate.hbm2ddl.auto" to "none"))
        }

    @Bean
    @Primary
    fun productTransactionManager(
        @Qualifier("productEntityManagerFactory") entityManagerFactory: EntityManagerFactory
    ): PlatformTransactionManager = JpaTransactionManager(entityManagerFactory)
}
