package com.storeforge.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

/** Project and ZIP generation (Rausan's part - replace with the team's version if it exists). */
@Service
public class ProjectGeneratorService {

    private static final String JAVA_DIR = "src/main/java/com/example/store/";

    private static final Map<String, List<String>> MODULE_FILES = Map.of(
            "PRODUCTS", List.of("ProductStore", "ProductController"),
            "ACCOUNTS", List.of("AccountStore", "AccountController"),
            "CART", List.of("CartStore", "CartController"),
            "ORDERS", List.of("OrderStore", "OrderController"),
            "CHECKOUT", List.of("CheckoutController"),
            "ADMIN", List.of("AdminController"));

    private final Path outputDir;

    public ProjectGeneratorService(@Value("${storeforge.output-dir}") String outputDir) {
        this.outputDir = Path.of(outputDir);
    }

    public Path zipPath(Long buildId) {
        return outputDir.resolve("build-" + buildId + ".zip");
    }

    public void generate(Long buildId, String projectName, List<String> modules) throws IOException {
        Map<String, String> files = new LinkedHashMap<>();
        files.put("pom.xml", template("pom.xml").replace("{{projectName}}", projectName));
        files.put("README.md", "# " + projectName + "\n\nModules: " + modules
                + "\n\nRun with `mvn spring-boot:run` (Java 21). The server starts on port 8081.\n"
                + "Data is kept in memory and is cleared on restart.\n");
        files.put("src/main/resources/application.properties", "server.port=8081\n");
        files.put(JAVA_DIR + "StoreApplication.java", template("StoreApplication.java"));
        for (String module : modules) {
            for (String name : MODULE_FILES.get(module)) {
                files.put(JAVA_DIR + name + ".java", template(name + ".java"));
            }
        }
        writeZip(zipPath(buildId), projectName, files);
    }

    private String template(String name) throws IOException {
        try (InputStream in = new ClassPathResource("storefront/" + name + ".txt").getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /** Writes to a temporary file first so a half-written ZIP is never downloaded. */
    private void writeZip(Path target, String rootFolder, Map<String, String> files) throws IOException {
        Files.createDirectories(outputDir);
        Path temp = Files.createTempFile(outputDir, "build-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp);
                 ZipOutputStream zip = new ZipOutputStream(out)) {
                for (Map.Entry<String, String> file : files.entrySet()) {
                    zip.putNextEntry(new ZipEntry(rootFolder + "/" + file.getKey()));
                    zip.write(file.getValue().getBytes(StandardCharsets.UTF_8));
                    zip.closeEntry();
                }
            }
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
