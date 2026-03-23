scalaVersion := "2.11.12"

lazy val root = project
  .in(file("."))
  .settings(
    name := "lc3",
    version := "0.1.0-SNAPSHOT",
    fork := true,
    connectInput := true,

    libraryDependencies ++= Seq(
      "com.github.spinalhdl" % "spinalhdl-core_2.11" % "latest.release",
      "com.github.spinalhdl" % "spinalhdl-lib_2.11" % "latest.release",
      compilerPlugin("com.github.spinalhdl" % "spinalhdl-idsl-plugin_2.11" % "latest.release"),
      "de.vandermeer" % "asciitable" % "0.3.2"
    ),

    scalacOptions ++= Seq(
      "-feature",
      "-deprecation",
      "-unchecked",
      "-language:reflectiveCalls"
    )
  )
