#!/usr/bin/env python3
"""Prepare a private WildFly instance, without starting it or connecting to the DB."""

import os
import shutil
import sys
import zipfile
import xml.etree.ElementTree as ET
from pathlib import Path

root = Path(__file__).resolve().parents[1]
server = root / '.local/wildfly'
archive = (
    Path(sys.argv[1])
    if len(sys.argv) > 1
    else Path('/home/lis/ITMO/2 year/1 sem/Веб/wildfly-38.0.0.Final.zip')
)

for name in ('eclipselink-4.0.2.jar', 'postgresql-42.7.7.jar'):
    with zipfile.ZipFile(root / 'data' / name) as z:
        if z.testzip():
            raise SystemExit(f'Повреждён {name}')

if not server.exists():
    server.mkdir(parents=True)
    with zipfile.ZipFile(archive) as z:
        prefix = z.namelist()[0].split('/')[0] + '/'
        for item in z.infolist():
            relative = Path(item.filename.removeprefix(prefix))
            target = (server / relative).resolve()
            if not target.is_relative_to(server.resolve()):
                raise SystemExit('Unsafe zip path')
            if item.is_dir():
                target.mkdir(parents=True, exist_ok=True)
            else:
                target.parent.mkdir(parents=True, exist_ok=True)
                with z.open(item) as src, target.open('wb') as dst:
                    shutil.copyfileobj(src, dst)
                if relative.suffix == '.sh':
                    target.chmod(0o755)

base = server / 'modules/system/layers/base'
eclipse = base / 'org/eclipse/persistence/main'
shutil.copy2(root / 'data/eclipselink-4.0.2.jar', eclipse)
module_file = eclipse / 'module.xml'

# Keep the distribution module dependencies and its own matching adapter.
module = module_file.read_text()
if 'path="eclipselink-4.0.2.jar"' not in module:
        module = module.replace('</resources>', '''<resource-root path="eclipselink-4.0.2.jar">
            <filter><exclude path="jakarta/**"/></filter>
        </resource-root>
    </resources>''')

for java_module in (
    'java.rmi', 'java.xml', 'java.sql', 'java.sql.rowset',
    'java.desktop', 'java.instrument', 'java.compiler',
    'java.scripting', 'jdk.unsupported'
):
    dependency = f'<module name="{java_module}"/>'
    if dependency not in module:
        module = module.replace('<dependencies>', f'<dependencies>\n        {dependency}', 1)

module_file.write_text(module)

pg = base / 'org/postgresql/main'
pg.mkdir(parents=True, exist_ok=True)
shutil.copy2(root / 'data/postgresql-42.7.7.jar', pg)
(pg / 'module.xml').write_text('''<module xmlns="urn:jboss:module:1.9" name="org.postgresql">
 <resources><resource-root path="postgresql-42.7.7.jar"/></resources>
 <dependencies><module name="java.sql"/><module name="java.logging"/><module name="java.naming"/><module name="java.management"/><module name="java.desktop"/><module name="java.security.jgss"/><module name="java.xml"/><module name="jakarta.transaction.api"/></dependencies>
</module>''')

config = server / 'standalone/configuration/standalone.xml'
xml = config.read_text()

# Do not serialize the whole XML: its subsystem namespaces must remain intact.
if 'jndi-name="java:jboss/datasources/BookCreatureDS"' not in xml:
    ds = '''<datasource jndi-name="java:jboss/datasources/BookCreatureDS" pool-name="BookCreatureDS" enabled="true" jta="true">
 <connection-url>jdbc:postgresql://${env.BOOK_DB_HOST:127.0.0.1}:${env.BOOK_DB_PORT:5432}/studs?currentSchema=s466560</connection-url>
 <driver>postgresql</driver>
 <security user-name="s466560" password="${env.BOOK_DB_PASSWORD}"/>
 <validation><check-valid-connection-sql>SELECT 1</check-valid-connection-sql><background-validation>true</background-validation></validation>
</datasource>
'''
    xml = xml.replace('<drivers>', ds + '<drivers>', 1)
    xml = xml.replace('</drivers>', '<driver name="postgresql" module="org.postgresql"><driver-class>org.postgresql.Driver</driver-class></driver></drivers>', 1)
    ET.fromstring(xml)
    config.write_text(xml)

print('Подготовлен сервер:', server)
print('Пароли не записывались. Сначала bash scripts/init-db.sh, затем bash scripts/start.sh')
