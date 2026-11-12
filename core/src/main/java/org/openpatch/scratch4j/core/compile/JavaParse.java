package org.openpatch.scratch4j.core.compile;

import com.sun.source.util.JavacTask;

import javax.tools.DiagnosticListener;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * A javac task for reading source only ({@code task.parse()}), with nothing
 * on its class path.
 *
 * <p>A task made with javac's own file manager works out the class path from
 * {@code java.class.path} before it parses the first character: it resolves
 * every jar of the IDE and opens each one to look for a {@code Class-Path}
 * in its manifest. Parsing needs none of that, and with the IDE on a school's
 * network drive it took seconds per parse, on the FX thread.
 */
public final class JavaParse {

  private JavaParse() {}

  /**
   * A task that parses {@code units}; null where there is no compiler (a
   * runtime without {@code jdk.compiler}).
   */
  public static JavacTask task(DiagnosticListener<? super JavaFileObject> diagnostics,
      Iterable<? extends JavaFileObject> units) {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    if (compiler == null) {
      return null;
    }
    StandardJavaFileManager files =
        compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8);
    try {
      files.setLocation(StandardLocation.CLASS_PATH, List.of());
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
    return (JavacTask) compiler.getTask(null, files, diagnostics, List.of("-proc:none"), null,
        units);
  }
}
