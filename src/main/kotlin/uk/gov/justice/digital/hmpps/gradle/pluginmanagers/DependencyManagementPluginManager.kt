package uk.gov.justice.digital.hmpps.gradle.pluginmanagers

import io.spring.gradle.dependencymanagement.DependencyManagementPlugin
import io.spring.gradle.dependencymanagement.dsl.DependencyManagementConfigurer
import org.gradle.api.Project
import org.springframework.boot.gradle.plugin.SpringBootPlugin
import uk.gov.justice.digital.hmpps.gradle.PluginManager
import uk.gov.justice.digital.hmpps.gradle.configmanagers.OPENTELEMETRY_VERSION
import uk.gov.justice.digital.hmpps.gradle.pluginmanagers.KotlinPluginManager.Companion.JACKSON2_VERSION
import uk.gov.justice.digital.hmpps.gradle.pluginmanagers.KotlinPluginManager.Companion.JACKSON_VERSION

class DependencyManagementPluginManager(override val project: Project) : PluginManager {

  override val pluginProject = DependencyManagementPlugin::class.java

  override fun configure() {
    applyDependencyManagementBom(project)
    project.extensions.extraProperties["commons-codec.version"] = "1.23.0" // Fix CVE-2026-124077
    project.extensions.extraProperties["opentelemetry.version"] = OPENTELEMETRY_VERSION

    // TODO temporarily pinning jackson for CVE-2026-142546 - remove once Spring Boot manages 2.21.10 / 3.1.10 or later
    project.extensions.extraProperties["jackson-2-bom.version"] = JACKSON2_VERSION
    project.extensions.extraProperties["jackson-bom.version"] = JACKSON_VERSION

    // TODO temporarily pinning httpclient5 for SNYK-JAVA-ORGAPACHEHTTPCOMPONENTSCLIENT5-24872755 and
    //  SNYK-JAVA-ORGAPACHEHTTPCOMPONENTSCLIENT5-24872700 - remove once Spring Boot manages 5.6.6 or later
    project.extensions.extraProperties["httpclient5.version"] = "5.6.6"
  }

  private fun applyDependencyManagementBom(project: Project) {
    val depManConfigurer = project.extensions.getByName("dependencyManagement") as DependencyManagementConfigurer
    depManConfigurer.imports {
      it.mavenBom(SpringBootPlugin.BOM_COORDINATES)
    }
  }
}
