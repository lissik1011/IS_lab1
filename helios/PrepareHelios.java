import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.Properties;
import java.util.zip.ZipFile;
import javax.xml.parsers.DocumentBuilderFactory;

class PrepareHelios {
    private static final String DB_URL = "jdbc:postgresql://127.0.0.1:5432/studs?currentSchema=s466560";

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--check-port")) {
            int port = Integer.parseInt(args[1]);
            try (var socket = new java.net.ServerSocket()) {
                socket.bind(new java.net.InetSocketAddress("127.0.0.1", port));
            } catch (java.net.BindException e) {
                System.err.println("Порт " + port + " уже занят. Проверьте процесс: sockstat -l -P tcp -p " + port);
                System.exit(1);
            }
            return;
        }
        Path server = Path.of(args[0]), temp = Path.of(args[1]), war = Path.of(args[2]);
        Path base = temp.resolve("standalone");
        Path configuration = server.resolve("standalone/configuration");
        try (var paths = Files.walk(configuration)) {
            for (Path source : paths.toList()) {
                Path relative = configuration.relativize(source);
                if (relative.toString().contains("_xml_history")) continue;
                Path dest = base.resolve("configuration").resolve(relative);
                if (Files.isDirectory(source)) Files.createDirectories(dest);
                else Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        for (String dir : new String[]{"deployments", "data", "log", "tmp"}) Files.createDirectories(base.resolve(dir));
        Files.copy(war, base.resolve("deployments/book-creature.war"));
        Files.createFile(base.resolve("deployments/book-creature.war.dodeploy"));
        Path modules = temp.resolve("modules");
        Path eclipse = modules.resolve("org/eclipse/persistence/main"), pg = modules.resolve("org/postgresql/main");
        Files.createDirectories(eclipse);
        Files.createDirectories(pg);
        Path original = server.resolve("modules/system/layers/base/org/eclipse/persistence/main");
        Files.copy(original.resolve("jipijapa-eclipselink-38.0.0.Final.jar"), eclipse.resolve("jipijapa-eclipselink-38.0.0.Final.jar"));
        try (ZipFile zip = new ZipFile(war.toFile())) {
            for (String name : new String[]{"eclipselink-4.0.2.jar", "postgresql-42.7.7.jar"}) {
                try (var in = zip.getInputStream(zip.getEntry("helios-libs/" + name))) {
                    Files.copy(in, (name.startsWith("eclipse") ? eclipse : pg).resolve(name));
                }
            }
        }
        String module = Files.readString(original.resolve("module.xml"));
        if (!module.contains("path=\"eclipselink-4.0.2.jar\""))
            module = module.replace("</resources>", "<resource-root path=\"eclipselink-4.0.2.jar\"><filter><exclude path=\"jakarta/**\"/></filter></resource-root></resources>");
        for (String name : new String[]{"java.rmi", "java.xml", "java.sql", "java.sql.rowset", "java.desktop", "java.instrument", "java.compiler", "java.scripting", "jdk.unsupported"}) {
            String dependency = "<module name=\"" + name + "\"/>";
            if (!module.contains(dependency)) module = module.replace("<dependencies>", "<dependencies>" + dependency);
        }
        Files.writeString(eclipse.resolve("module.xml"), module);
        Files.writeString(pg.resolve("module.xml"), "<module xmlns=\"urn:jboss:module:1.9\" name=\"org.postgresql\"><resources><resource-root path=\"postgresql-42.7.7.jar\"/></resources><dependencies><module name=\"java.sql\"/><module name=\"java.logging\"/><module name=\"java.naming\"/><module name=\"java.management\"/><module name=\"java.desktop\"/><module name=\"java.security.jgss\"/><module name=\"java.xml\"/><module name=\"jakarta.transaction.api\"/></dependencies></module>");
        Path config = base.resolve("configuration/standalone.xml");
        String xml = Files.readString(config).replaceAll("(?s)<deployments>.*?</deployments>", "");
        xml = xml.replaceFirst("<http-listener name=\"default\"", "<http-listener proxy-address-forwarding=\"true\" name=\"default\"");
        if (xml.contains("java:jboss/datasources/BookCreatureDS")) throw new IllegalStateException("BookCreatureDS уже есть в конфигурации WildFly");
        String ds = "<datasource jndi-name=\"java:jboss/datasources/BookCreatureDS\" pool-name=\"BookCreatureDS\" enabled=\"true\" jta=\"true\"><connection-url>" + DB_URL + "</connection-url><driver>book-postgresql</driver><security user-name=\"s466560\" password=\"${env.BOOK_DB_PASSWORD}\"/></datasource>";
        if (!xml.contains("<drivers>") || !xml.contains("</drivers>")) throw new IllegalStateException("Секция drivers не найдена");
        xml = xml.replaceFirst("<drivers>", java.util.regex.Matcher.quoteReplacement(ds + "<drivers>"));
        xml = xml.replaceFirst("</drivers>", "<driver name=\"book-postgresql\" module=\"org.postgresql\"><driver-class>org.postgresql.Driver</driver-class></driver></drivers>");
        Files.writeString(config, xml);
        var parser = DocumentBuilderFactory.newInstance();
        parser.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        parser.newDocumentBuilder().parse(config.toFile());
        if (args.length == 4 && args[3].equals("--migrate-db"))
            migrateDatabase(pg.resolve("postgresql-42.7.7.jar"));
    }

    private static void migrateDatabase(Path driverJar) throws Exception {
        Properties settings = new Properties();
        settings.setProperty("user", "s466560");
        settings.setProperty("password", System.getenv("BOOK_DB_PASSWORD"));
        settings.setProperty("connectTimeout", "5");
        settings.setProperty("socketTimeout", "15");

        try (var loader = new URLClassLoader(new URL[]{driverJar.toUri().toURL()})) {
            var driver = (Driver) loader.loadClass("org.postgresql.Driver").getConstructor().newInstance();
            try (var connection = driver.connect(DB_URL, settings);
                 var statement = connection.createStatement()) {
                try (var column = statement.executeQuery("""
                    SELECT 1
                    FROM information_schema.columns
                    WHERE table_schema = 's466560' AND table_name = 'book_creature'
                        AND column_name = 'revision'
                    """)) {
                    if (column.next())
                        return;
                }
                statement.execute("SET lock_timeout = '5s'");
                statement.executeUpdate(
                    "ALTER TABLE s466560.book_creature ADD COLUMN IF NOT EXISTS revision bigint NOT NULL DEFAULT 0");
                System.out.println("Схема PostgreSQL обновлена: добавлен столбец revision.");
            } catch (SQLException e) {
                System.err.println("Подготовить базу перед запуском не удалось: " + e.getMessage());
                throw e;
            }
        }
    }
}
