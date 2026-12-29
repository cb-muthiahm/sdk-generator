package com.chargebee.sdk.common.runtime;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * A runtime module a language ships into its SDK as is: a directory of files rendered from static
 * templates that do not depend on the OpenAPI spec (telemetry today).
 *
 * <p>A language declares its modules in {@code Language.runtimeModules()}, which loads their
 * templates, and emits each one with {@code Language.runtimeModuleFileOps(...)} at the point in
 * its file list where the module belongs.
 *
 * @param name unique within a language; prefixes the module's template keys
 * @param templateDirectory under {@code /templates/}, e.g. {@code node/telemetry}
 * @param outputDirectory appended to the base path the language emits the module under, e.g.
 *     {@code /telemetry}
 * @param files written in this order
 * @param postProcessor applied to each rendered file, e.g. a source formatter
 */
public record RuntimeModule(
    String name,
    String templateDirectory,
    String outputDirectory,
    List<File> files,
    UnaryOperator<String> postProcessor) {

  /** One file of a module: its template, relative to the module's template directory. */
  public record File(String template, String output) {}

  public RuntimeModule {
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(templateDirectory, "templateDirectory");
    Objects.requireNonNull(outputDirectory, "outputDirectory");
    Objects.requireNonNull(postProcessor, "postProcessor");
    files = List.copyOf(files);
    if (files.isEmpty()) {
      throw new IllegalArgumentException("Runtime module " + name + " has no files");
    }
  }

  public static Builder builder(String name) {
    return new Builder(name);
  }

  /** The key the file's compiled template is stored under. */
  public String templateKey(File file) {
    return name + "/" + file.output();
  }

  /** The classpath resource the file's template is read from. */
  public String templatePath(File file) {
    return "/templates/" + templateDirectory + "/" + file.template();
  }

  public static final class Builder {
    private final String name;
    private String templateDirectory;
    private String outputDirectory;
    private final List<File> files = new ArrayList<>();
    private UnaryOperator<String> postProcessor = UnaryOperator.identity();

    private Builder(String name) {
      this.name = name;
    }

    public Builder templates(String templateDirectory) {
      this.templateDirectory = templateDirectory;
      return this;
    }

    public Builder outputTo(String outputDirectory) {
      this.outputDirectory = outputDirectory;
      return this;
    }

    /** A file whose template is named after it with {@code .hbs} appended. */
    public Builder file(String output) {
      return file(output + ".hbs", output);
    }

    public Builder file(String template, String output) {
      files.add(new File(template, output));
      return this;
    }

    public Builder postProcess(UnaryOperator<String> postProcessor) {
      this.postProcessor = postProcessor;
      return this;
    }

    public RuntimeModule build() {
      return new RuntimeModule(name, templateDirectory, outputDirectory, files, postProcessor);
    }
  }
}
