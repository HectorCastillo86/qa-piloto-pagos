package cl.acme.pagos;

import java.nio.file.Path;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

/** Base SQLite real en un archivo temporal, con el mismo schema.sql y data.sql de la aplicación. */
public final class BaseDePrueba {

    private BaseDePrueba() {
    }

    public static JdbcClient nueva(Path carpeta) {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        SQLiteDataSource fuente = new SQLiteDataSource(config);
        fuente.setUrl("jdbc:sqlite:" + carpeta.resolve("prueba.db"));
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql"), new ClassPathResource("data.sql"))
                .execute(fuente);
        return JdbcClient.create(fuente);
    }
}
