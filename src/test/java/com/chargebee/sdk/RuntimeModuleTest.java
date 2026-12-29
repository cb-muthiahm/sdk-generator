package com.chargebee.sdk;

import static com.chargebee.sdk.test_data.OperationBuilder.buildOperation;
import static com.chargebee.sdk.test_data.ResourceBuilder.buildResource;
import static com.chargebee.sdk.test_data.ResourceResponseParam.resourceResponseParam;
import static com.chargebee.sdk.test_data.SpecBuilder.buildSpec;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import com.chargebee.openapi.Spec;
import com.chargebee.sdk.common.runtime.RuntimeModule;
import com.chargebee.sdk.dotnet.Dotnet;
import com.chargebee.sdk.go.v4.Go_V4;
import com.chargebee.sdk.java.v4.JavaV4;
import com.chargebee.sdk.node.NodeV3;
import com.chargebee.sdk.php.v4.PHP_V4;
import com.chargebee.sdk.python.v3.PythonV3;
import com.chargebee.sdk.ruby.Ruby;
import com.chargebee.sdk.ts.typing.V3.TypeScriptTypings;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

class RuntimeModuleTest {
  private static final String OUTPUT_PATH = "/sdk/src/resources";

  private static final List<Supplier<Language>> LANGUAGES =
      List.of(
          NodeV3::new,
          TypeScriptTypings::new,
          PythonV3::new,
          JavaV4::new,
          PHP_V4::new,
          Ruby::new,
          Dotnet::new,
          Go_V4::new);

  @TestFactory
  Stream<DynamicTest> shouldEmitEachRuntimeModuleAsDeclared() {
    return LANGUAGES.stream()
        .map(Supplier::get)
        .flatMap(
            language ->
                language.runtimeModules().stream()
                    .map(
                        module ->
                            dynamicTest(
                                language.getClass().getSimpleName() + " " + module.name(),
                                () -> assertModuleEmitted(language, module))));
  }

  @Test
  void shouldNameTemplateKeysAfterTheModuleAndOutputFile() {
    var module =
        RuntimeModule.builder("auth")
            .templates("node/auth")
            .outputTo("/auth")
            .file("index.ts")
            .file("oauthIndex.ts.hbs", "oauth.ts")
            .build();

    assertThat(module.files())
        .extracting(module::templateKey)
        .containsExactly("auth/index.ts", "auth/oauth.ts");
    assertThat(module.files())
        .extracting(module::templatePath)
        .containsExactly(
            "/templates/node/auth/index.ts.hbs", "/templates/node/auth/oauthIndex.ts.hbs");
  }

  @Test
  void shouldRejectAModuleWithoutFiles() {
    assertThatThrownBy(
            () -> RuntimeModule.builder("empty").templates("node/x").outputTo("/x").build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("empty");
  }

  private static void assertModuleEmitted(Language language, RuntimeModule module)
      throws IOException {
    List<FileOp> fileOps = flatten(language.generate(OUTPUT_PATH, minimalSpec()));

    var otherKeys = new HashSet<>(language.templatesDefinition().keySet());
    for (RuntimeModule.File file : module.files()) {
      assertThat(Language.class.getResource(module.templatePath(file)))
          .as("template %s", module.templatePath(file))
          .isNotNull();
      assertThat(otherKeys.add(module.templateKey(file)))
          .as("template key %s is unique", module.templateKey(file))
          .isTrue();
    }

    RuntimeModule.File first = module.files().get(0);
    int start = indexOfWrite(fileOps, module.outputDirectory(), first.output());
    assertThat(start).as("%s is written", first.output()).isPositive();

    var directory = (FileOp.CreateDirectory) fileOps.get(start - 1);
    String modulePath = ((FileOp.WriteString) fileOps.get(start)).baseFilePath;
    assertThat(modulePath).endsWith(module.outputDirectory());
    assertThat(Paths.get(directory.basePath, directory.directoryName))
        .isEqualTo(Paths.get(modulePath));

    for (int i = 0; i < module.files().size(); i++) {
      RuntimeModule.File file = module.files().get(i);
      var write = (FileOp.WriteString) fileOps.get(start + i);
      String rendered = language.getTemplateContent(module.templateKey(file)).apply("");
      assertThat(write.baseFilePath).isEqualTo(modulePath);
      assertThat(write.fileName).isEqualTo(file.output());
      assertThat(write.fileContent).isEqualTo(module.postProcessor().apply(rendered));
    }
  }

  private static int indexOfWrite(List<FileOp> fileOps, String directory, String fileName) {
    for (int i = 0; i < fileOps.size(); i++) {
      if (fileOps.get(i) instanceof FileOp.WriteString write
          && write.baseFilePath.endsWith(directory)
          && write.fileName.equals(fileName)) {
        return i;
      }
    }
    return -1;
  }

  private static List<FileOp> flatten(List<FileOp> fileOps) {
    List<FileOp> flat = new ArrayList<>();
    for (FileOp fileOp : fileOps) {
      if (fileOp instanceof FileOp.Composite composite) {
        flat.addAll(flatten(composite.ops));
      } else {
        flat.add(fileOp);
      }
    }
    return flat;
  }

  private static Spec minimalSpec() {
    var customer = buildResource("customer").withAttribute("id", true).done();
    var retrieve =
        buildOperation("retrieve")
            .forResource("customer")
            .withPathParam("customer-id")
            .withResponse(resourceResponseParam("customer", customer))
            .done();
    return buildSpec()
        .withResource(customer)
        .withOperation("/customers/{customer-id}", retrieve)
        .done();
  }
}
