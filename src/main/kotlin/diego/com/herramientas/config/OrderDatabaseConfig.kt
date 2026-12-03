package diego.com.herramientas.config

import com.zaxxer.hikari.HikariDataSource
import diego.com.herramientas.pedido.repository.OrderRepository
import org.flywaydb.core.Flyway
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.orm.jpa.JpaTransactionManager
import javax.sql.DataSource
import jakarta.persistence.EntityManagerFactory

@Configuration
@EnableJpaRepositories(
    basePackageClasses = [OrderRepository::class],
    entityManagerFactoryRef = "orderEntityManagerFactory",
    transactionManagerRef = "orderTransactionManager"
)
class OrderDatabaseConfig {
    @Bean
    @ConfigurationProperties("app.datasource.orders")
    fun orderDataSourceProperties() = DataSourceProperties()

    @Bean
    @ConfigurationProperties("app.datasource.orders.hikari")
    fun orderDataSource(
        @Qualifier("orderDataSourceProperties") properties: DataSourceProperties
    ): DataSource = properties.initializeDataSourceBuilder().type(HikariDataSource::class.java).build()

    @Bean
    fun orderFlyway(@Qualifier("orderDataSource") dataSource: DataSource): Flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/orders")
            .baselineOnMigrate(true)
            .load()
            .also { it.migrate() }

    @Bean
    fun orderEntityManagerFactory(
        @Qualifier("orderDataSource") dataSource: DataSource
    ): LocalContainerEntityManagerFactoryBean =
        LocalContainerEntityManagerFactoryBean().apply {
            setDataSource(dataSource)
            setPackagesToScan("diego.com.herramientas.pedido.model")
            jpaVendorAdapter = HibernateJpaVendorAdapter()
            setPersistenceUnitName("orders")
            setJpaPropertyMap(mapOf("hibernate.hbm2ddl.auto" to "none"))
        }

    @Bean
    fun orderTransactionManager(
        @Qualifier("orderEntityManagerFactory") entityManagerFactory: EntityManagerFactory
    ): PlatformTransactionManager = JpaTransactionManager(entityManagerFactory)
}
