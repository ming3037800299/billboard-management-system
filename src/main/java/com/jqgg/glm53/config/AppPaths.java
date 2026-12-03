package com.jqgg.glm53.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 应用目录解析工具：让 uploads / uploads-private / config 不再依赖启动时的工作目录。
 *
 * 解析优先级：
 *   1. JVM 参数 -Dapp.home=...（start-pc.bat / start-pc.sh 会自动传入）
 *   2. 环境变量 APP_HOME
 *   3. 根据 java.class.path 推断：
 *      - target/classes、target/test-classes → 项目根目录
 *      - target/xxx.jar、deploy/xxx.jar    → 项目根目录
 *      - 其他位置的独立 jar                → jar 所在目录
 *   4. 根据代码所在位置推断（IDE / 特殊启动器）
 *   5. 最后回退到 user.dir
 */
public final class AppPaths {

    private static final Logger log = LoggerFactory.getLogger(AppPaths.class);

    private static volatile Path cachedBaseDir;

    private AppPaths() {
    }

    /** 应用根目录（配置中的相对路径均相对于此目录）。 */
    public static Path baseDir() {
        Path cached = cachedBaseDir;
        if (cached != null) {
            return cached;
        }
        Path resolved = resolveBaseDir();
        cachedBaseDir = resolved;
        log.info("应用根目录：{}", resolved);
        return resolved;
    }

    /** 把配置中的相对路径解析为绝对路径；已经是绝对路径则只做规范化。 */
    public static String resolvePath(String configured) {
        if (configured == null || configured.isBlank()) {
            return configured;
        }
        Path path = Path.of(configured);
        if (path.isAbsolute()) {
            return path.normalize().toString();
        }
        return baseDir().resolve(path).normalize().toString();
    }

    private static Path resolveBaseDir() {
        String home = System.getProperty("app.home");
        if (home != null && !home.isBlank()) {
            return Path.of(home).toAbsolutePath().normalize();
        }
        home = System.getenv("APP_HOME");
        if (home != null && !home.isBlank()) {
            return Path.of(home).toAbsolutePath().normalize();
        }

        Path classPathBase = fromClassPath();
        if (classPathBase != null) {
            return classPathBase;
        }

        try {
            var source = AppPaths.class.getProtectionDomain().getCodeSource();
            if (source != null) {
                URI locationUri = source.getLocation().toURI();
                Path location = Path.of(locationUri).toAbsolutePath().normalize();
                if (Files.isDirectory(location)) {
                    // Maven 开发模式：target/classes 或 target/test-classes
                    Path parent = location.getParent();
                    if (parent != null && "target".equals(fileName(parent))) {
                        return parent.getParent();
                    }
                    return location;
                }
                // 可执行 jar：target/xxx.jar、deploy/xxx.jar 都视为项目根目录下的构建产物
                Path jarDir = location.getParent();
                if (jarDir != null && ("target".equals(fileName(jarDir)) || "deploy".equals(fileName(jarDir)))) {
                    return jarDir.getParent();
                }
                return jarDir;
            }
        } catch (Exception e) {
            log.warn("无法从代码位置推断应用根目录，回退到 user.dir：{}", e.toString());
        }
        return Path.of(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
    }

    /**
     * 优先使用 java.class.path：java -jar 时它就是 jar 路径；
     * Maven / IDE 运行时则包含 target/classes 或 target/test-classes。
     */
    private static Path fromClassPath() {
        String classPath = System.getProperty("java.class.path");
        if (classPath == null || classPath.isBlank()) {
            return null;
        }
        String[] entries = classPath.split(Pattern.quote(File.pathSeparator));

        // 1) Maven target/classes、target/test-classes
        for (String entry : entries) {
            Path path = safePath(entry);
            if (path != null && Files.isDirectory(path)) {
                Path parent = path.getParent();
                if (parent != null && "target".equals(fileName(parent))) {
                    return parent.getParent();
                }
            }
        }

        // 2) target/xxx.jar、deploy/xxx.jar（项目构建产物）
        for (String entry : entries) {
            Path path = safePath(entry);
            if (path != null && isJar(entry, path)) {
                Path dir = path.getParent();
                if (dir != null && ("target".equals(fileName(dir)) || "deploy".equals(fileName(dir)))) {
                    return dir.getParent();
                }
            }
        }

        // 3) 独立 jar：整个 classpath 只有一个 jar 时，jar 所在目录就是应用目录
        Path onlyJar = null;
        int jarCount = 0;
        for (String entry : entries) {
            Path path = safePath(entry);
            if (path != null && isJar(entry, path)) {
                onlyJar = path;
                jarCount++;
            }
        }
        if (jarCount == 1 && onlyJar != null) {
            return onlyJar.getParent();
        }
        return null;
    }

    private static Path safePath(String entry) {
        if (entry == null || entry.isBlank()) {
            return null;
        }
        try {
            return Path.of(entry).toAbsolutePath().normalize();
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean isJar(String entry, Path path) {
        return entry.toLowerCase(Locale.ROOT).endsWith(".jar") && Files.isRegularFile(path);
    }

    private static String fileName(Path path) {
        return path.getFileName() == null ? "" : path.getFileName().toString();
    }
}
