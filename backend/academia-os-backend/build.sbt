name         := "academia-os-backend"
version      := "1.0.0"
scalaVersion := "2.13.12"

lazy val root = (project in file("."))
  .enablePlugins(PlayScala)
  .settings(

    libraryDependencies ++= Seq(

      // Play Framework
      guice,
      ws,

      // Slick + PostgreSQL
      "com.typesafe.play"      %% "play-slick"            % "5.1.0",
      "com.typesafe.play"      %% "play-slick-evolutions" % "5.1.0",
      "org.postgresql"         %  "postgresql"            % "42.7.1",

      // JWT
      "com.pauldijou"          %% "jwt-play-json"         % "5.0.0",

      // Bcrypt
      "org.mindrot"            %  "jbcrypt"               % "0.4",

      // Spark — SANS les modules qui entrent en conflit avec Play
      "org.apache.spark"       %% "spark-core"            % "3.5.0"
        exclude("org.scala-lang.modules", "scala-parser-combinators_2.13"),
      "org.apache.spark"       %% "spark-sql"             % "3.5.0"
        exclude("org.scala-lang.modules", "scala-parser-combinators_2.13"),

      // CSV
      "com.github.tototoshi"   %% "scala-csv"             % "1.3.10",

      // Tests
      "org.scalatestplus.play" %% "scalatestplus-play"    % "7.0.0" % Test
    ),

    // ── Résolution des conflits de versions ───────────────────
    dependencyOverrides ++= Seq(
      // Force la version compatible Play pour scala-parser-combinators
      "org.scala-lang.modules" %% "scala-parser-combinators" % "1.1.2",
      // Force Netty compatible
      "io.netty"               %  "netty-all"                % "4.1.100.Final",
      // Force Guava compatible
      "com.google.guava"       %  "guava"                    % "32.1.3-jre",
      // Force SLF4J unique
      "org.slf4j"              %  "slf4j-api"                % "2.0.9"
    ),

    // ── Schéma de résolution : préfère toujours la version basse ─
    libraryDependencySchemes ++= Seq(
      "org.scala-lang.modules" %% "scala-parser-combinators" % VersionScheme.Always
    ),

    // ── Exclusions globales des loggers conflictuels ──────────
    excludeDependencies ++= Seq(
        ExclusionRule("org.slf4j",              "slf4j-log4j12"),
        ExclusionRule("log4j",                  "log4j"),
        ExclusionRule("org.slf4j",              "slf4j-reload4j"),
        ExclusionRule("org.apache.logging.log4j", "log4j-slf4j2-impl"),  // ← ajoutez ça
        ExclusionRule("org.apache.logging.log4j", "log4j-slf4j-impl")    // ← et ça
    ),

    // ── Options JVM pour Spark ────────────────────────────────
    javaOptions ++= Seq(
      "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
      "--add-opens=java.base/java.nio=ALL-UNNAMED",
      "--add-opens=java.base/java.lang=ALL-UNNAMED",
      "--add-opens=java.base/java.util=ALL-UNNAMED"
    ),

    run / fork := true
  )