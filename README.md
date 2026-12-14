# Gentry Pharma Sales (Java)

| Folder | What it is | Build |
|---|---|---|
| `Gentry-Pharma-Sales-App/` | Android app (Java, Gradle) | Android Studio, or `./gradlew assembleRelease` with JDK 17 |
| `GentryWEBAPI/` | Web API (Java servlets, NetBeans/Ant, Tomcat 9) | NetBeans "Clean and Build", gives `dist/GentryWEBAPI.war` |

## Server address used by the app
`Gentry-Pharma-Sales-App/app/src/main/java/com/sysnova/gentrypharmaapp/Database/PostgreSQL.java`
selects the live or test API.

## Database used by the API
`GentryWEBAPI/src/java/PKG_DBConnection/DBConnection.java` selects the database.
Before building a WAR for the live server, make the **live** line the active one.
