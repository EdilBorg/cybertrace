dependencies {
    implementation(project(":cybertrace-core"))
    implementation("org.bouncycastle:bcprov-jdk18on:1.76")
    implementation("org.apache.xmlgraphics:batik-transcoder:${batikVersion}")
    implementation("org.apache.xmlgraphics:batik-svggen:${batikVersion}")
}