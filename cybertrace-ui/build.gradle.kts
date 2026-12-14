dependencies {
    implementation(project(":cybertrace-application"))
    implementation(project(":cybertrace-persistence"))
    implementation("com.formdev:flatlaf:${flatlafVersion}")
    implementation("com.miglayout:miglayout-swing:${miglayoutVersion}")
    implementation("org.apache.xmlgraphics:batik-transcoder:${batikVersion}")
    implementation("org.apache.xmlgraphics:batik-svggen:${batikVersion}")
}