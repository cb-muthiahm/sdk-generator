package com.chargebee.sdk.node;

import static com.chargebee.sdk.test_data.OperationBuilder.*;
import static com.chargebee.sdk.test_data.ResourceBuilder.buildResource;
import static com.chargebee.sdk.test_data.ResourceResponseParam.resourceResponseParam;
import static com.chargebee.sdk.test_data.SpecBuilder.buildSpec;
import static org.assertj.core.api.Assertions.assertThat;

import com.chargebee.sdk.FileOp;
import com.chargebee.sdk.LanguageTests;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class NodeV3Tests extends LanguageTests {
  public static NodeV3 node;

  @BeforeAll
  static void beforeAll() throws IOException {
    node = new NodeV3();
  }

  @Test
  void shouldCreateApiEndpointsFile() throws IOException {
    var spec = buildSpec().done();
    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
        }
        export const Endpoints:Endpoints = {
        };""");
  }

  @Test
  void eachResourceShouldBeOrderedBasedOnTheirSortOrder() throws IOException {
    var subscription = buildResource("subscription").withSortOrder(0).done();
    var contract_term = buildResource("contract_term").withSortOrder(2).done();

    var spec = buildSpec().withResources(subscription, contract_term).done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
            contractTerm : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [],
          "contractTerm": []
        };""");
  }

  @Test
  void shouldIgnoreHiddenFromSDKResources() throws IOException {
    var subscription = buildResource("subscription").withSortOrder(0).done();
    var subscription_preview =
        buildResource("subscription_preview").asHiddenFromSDKGeneration().withSortOrder(1).done();

    var spec = buildSpec().withResources(subscription, subscription_preview).done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": []
        };""");
  }

  @Test
  void shouldIgnoreHiddenFromSDKOverrideResources() throws IOException {
    var subscription = buildResource("subscription").withSortOrder(0).done();
    var subscription_preview = buildResource("media").withSortOrder(1).done();

    var spec = buildSpec().withResources(subscription, subscription_preview).done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": []
        };""");
  }

  @Test
  void shouldIgnoreDependentResources() throws IOException {
    var subscription = buildResource("subscription").withSortOrder(0).done();
    var contract_term = buildResource("contract_term").withSortOrder(2).done();
    var credit_note_estimate =
        buildResource("credit_note_estimate").asDependentResource().withSortOrder(26).done();

    var spec = buildSpec().withResources(subscription, contract_term, credit_note_estimate).done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
            contractTerm : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [],
          "contractTerm": []
        };""");
  }

  @Test
  void eachActionOfResourceShouldBeOrderedBasedOnTheirSortOrder() throws IOException {
    var subscription = buildResource("subscription").withAttribute("id", true).done();
    var createWithItemsOperation =
        buildPostOperation("createWithItems")
            .forResource("subscription")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withPathParam("customer-id")
            .withSortOrder(1)
            .done();
    var listSubscriptionOperation =
        buildListOperation("list")
            .forResource("subscription")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withSortOrder(3)
            .done();
    var spec =
        buildSpec()
            .withResource(subscription)
            .withPostOperation(
                "/customers/{customer-id}/subscription_for_items", createWithItemsOperation)
            .withOperation("/subscriptions", listSubscriptionOperation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [
            [
              "createWithItems",
              "POST",
              "/customers",
              "/subscription_for_items",
              true,null, false,
              {\s
              },
              {}
            ],
            [
              "list",
              "GET",
              "/subscriptions",
              null,
              false,null, false,
            {\s
            }, {}
            ]
          ]
        };""");
  }

  @Test
  void shouldIgnoreHiddenFromSDKActions() throws IOException {
    var token = buildResource("token").withAttribute("id", true).done();
    var createForCardOperation =
        buildPostOperation("create_for_card")
            .forResource("token")
            .withResponse(resourceResponseParam("token", token))
            .asHiddenFromSDKGeneration()
            .withSortOrder(0)
            .done();
    var spec =
        buildSpec()
            .withResource(token)
            .withPostOperation("/tokens/create_for_card", createForCardOperation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            token : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "token": []
        };""");
  }

  @Test
  void shouldIgnoreBulkOperationFromSDKActions() throws IOException {
    var token = buildResource("token").withAttribute("id", true).done();
    var createForCardOperation =
        buildPostOperation("create_for_card")
            .forResource("token")
            .withResponse(resourceResponseParam("token", token))
            .asBulkOperationFromSDKGeneration()
            .withSortOrder(0)
            .done();
    var spec =
        buildSpec()
            .withResource(token)
            .withPostOperation("/tokens/create_for_card", createForCardOperation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            token : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "token": []
        };""");
  }

  @Test
  void shouldSupportPostAction() throws IOException {
    var subscription = buildResource("subscription").withAttribute("id", true).done();
    var createWithItemsOperation =
        buildPostOperation("createWithItems")
            .forResource("subscription")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withPathParam("customer-id")
            .withSortOrder(1)
            .done();

    var spec =
        buildSpec()
            .withResource(subscription)
            .withPostOperation(
                "/customers/{customer-id}/subscription_for_items", createWithItemsOperation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [
            [
              "createWithItems",
              "POST",
              "/customers",
              "/subscription_for_items",
              true, null, false, {}, {}
            ]
          ]
        };""");
  }

  @Test
  void shouldSupportGetAction() throws IOException {
    var subscription = buildResource("subscription").withAttribute("id", true).done();
    var operation =
        buildOperation("retrieve")
            .forResource("subscription")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withSortOrder(3)
            .withPathParam("subscription-id")
            .done();
    var spec =
        buildSpec()
            .withResource(subscription)
            .withOperation("/subscriptions/{subscription-id}", operation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [
            [
              "retrieve",
              "GET",
              "/subscriptions",
              null,
              true, null, false, {}, {}
            ]
          ]
        };""");
  }

  @Test
  void eachActionShouldHaveUrlPrefix() throws IOException {
    var subscription = buildResource("subscription").withAttribute("id", true).done();
    var operation =
        buildOperation("retrieve")
            .forResource("subscription")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withSortOrder(3)
            .withPathParam("subscription-id")
            .done();
    var spec =
        buildSpec()
            .withResource(subscription)
            .withOperation("/subscriptions/{subscription-id}", operation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [
            [
              "retrieve",
              "GET",
              "/subscriptions",
              null,
              true, null, false, {}, {}
            ]
          ]
        };""");
  }

  @Test
  void ifActionHasUrlSuffixItWillShowUpTheUrlSuffix() throws IOException {
    var subscription =
        buildResource("subscription").withAttribute("id", true).withSortOrder(0).done();
    var createWithItemsOperation =
        buildPostOperation("createWithItems")
            .forResource("subscription")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withPathParam("customer-id")
            .withSortOrder(1)
            .done();

    var subscriptionEntitlement =
        buildResource("subscription_entitlement").withAttribute("id", true).withSortOrder(0).done();
    var setSubscriptionEntitlementAvailabilityOperation =
        buildPostOperation("setSubscriptionEntitlementAvailability")
            .forResource("subscription_entitlement")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withPathParam("subscription-id")
            .withSortOrder(71)
            .done();

    var spec =
        buildSpec()
            .withResources(subscription, subscriptionEntitlement)
            .withPostOperation(
                "/customers/{customer-id}/subscription_for_items", createWithItemsOperation)
            .withPostOperation(
                "/subscriptions/{subscription-id}/subscription_entitlements/set_availability",
                setSubscriptionEntitlementAvailabilityOperation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
            subscriptionEntitlement : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [
            [
              "createWithItems",
              "POST",
              "/customers",
              "/subscription_for_items",
              true, null, false, {}, {}
            ]
          ],
          "subscriptionEntitlement": [
            [
              "setSubscriptionEntitlementAvailability",
              "POST",
              "/subscriptions",
              "/subscription_entitlements/set_availability",
              true, null, false, {}, {}
            ]
          ]
        };""");
  }

  @Test
  void ifActionHasPathParamItWillShowUpAsTrue() throws IOException {
    var subscription = buildResource("subscription").withAttribute("id", true).done();
    var createWithItemsOperation =
        buildPostOperation("createWithItems")
            .forResource("subscription")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withPathParam("customer-id")
            .withSortOrder(1)
            .done();

    var spec =
        buildSpec()
            .withResource(subscription)
            .withPostOperation(
                "/customers/{customer-id}/subscription_for_items", createWithItemsOperation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [
            [
              "createWithItems",
              "POST",
              "/customers",
              "/subscription_for_items",
              true, null, false, {}, {}
            ]
          ]
        };""");
  }

  @Test
  void ifActionHasNoPathParamItWillShowUpAsFalse() throws IOException {
    var subscription = buildResource("subscription").withAttribute("id", true).done();
    var listSubscriptionOperation =
        buildListOperation("list")
            .forResource("subscription")
            .withResponse(resourceResponseParam("subscription", subscription))
            .withSortOrder(3)
            .done();
    var spec =
        buildSpec()
            .withResource(subscription)
            .withOperation("/subscriptions", listSubscriptionOperation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [
            [
              "list",
              "GET",
              "/subscriptions",
              null,
              false, null, false, {}, {}
            ]
          ]
        };""");
  }

  @Test
  void shouldGenerateTelemetryModule() throws IOException {
    var spec = buildSpec().done();
    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);

    assertThat(fileOps).hasSize(32);
    assertCreateDirectoryFileOp(fileOps.get(4), "/node/lib", "/telemetry");

    var typesFile = assertWriteStringContent(fileOps.get(5), "/node/lib/telemetry", "types.ts");
    assertThat(typesFile).contains("export const CHARGEBEE_SDK_NAME = 'chargebee-node';");
    // Chargebee custom request headers are captured as OTel span attributes by prefix, so
    // new chargebee-* headers are picked up without an SDK upgrade, while the PII-bearing
    // chargebee-request-origin-* family stays excluded.
    assertThat(typesFile)
        .contains("HTTP_REQUEST_HEADER_ATTRIBUTE_PREFIX = 'http.request.header.';")
        .contains("HTTP_RESPONSE_HEADER_ATTRIBUTE_PREFIX = 'http.response.header.';")
        .contains("X_CHARGEBEE_TELEMETRY_HEADER = 'x-chargebee-telemetry';")
        .contains("CHARGEBEE_TELEMETRY_HEADER_PREFIX = 'chargebee-';")
        .contains("CHARGEBEE_TELEMETRY_HEADER_EXCLUDE_PREFIX =")
        .contains("'chargebee-request-origin-';")
        .contains("startAttributes: Record<string, string | string[]>;")
        .contains("responseHeaders?: ResponseHeadersForTelemetry;")
        .contains("endAttributes: Record<string, string | number>;")
        .contains("responseTelemetryAttributes?: Record<string, ResponseTelemetryAttributeValue>;")
        .contains("requestHeaders?: Record<string, string | number>;");

    var parserFile =
        assertWriteStringContent(
            fileOps.get(6), "/node/lib/telemetry", "chargebeeTelemetryHeaderParser.ts");
    assertThat(parserFile)
        .contains("export function parseChargebeeTelemetryHeaderToSpanAttributes(")
        .contains("export function parseScalarValue(");

    var adapterFile =
        assertWriteStringContent(fileOps.get(7), "/node/lib/telemetry", "TelemetryAdapter.ts");
    assertThat(adapterFile)
        .contains("export function buildRequestHeaderSpanAttributes(")
        .contains("if (name == null || value === undefined || value === null)")
        .contains("export function getResponseHeaderValueIgnoreCase(")
        .contains("export function buildResponseHeaderSpanAttributes(")
        .contains("parseChargebeeTelemetryHeaderToSpanAttributes(value)")
        .doesNotContain("...buildResponseHeaderSpanAttributes(result.responseHeaders),")
        .contains("telemetryResult.responseTelemetryAttributes = responseTelemetryAttributes;")
        .contains("export function extractResponseHeaders(")
        .contains("...buildRequestHeaderSpanAttributes(input.requestHeaders),");

    var indexFile = assertWriteStringContent(fileOps.get(8), "/node/lib/telemetry", "index.ts");
    assertThat(indexFile)
        .contains("CHARGEBEE_SDK_NAME,")
        .contains("HTTP_RESPONSE_HEADER_ATTRIBUTE_PREFIX,")
        .contains("parseChargebeeTelemetryHeaderToSpanAttributes,")
        .contains("buildResponseHeaderSpanAttributes,")
        .contains("extractResponseHeaders,")
        .contains("buildRequestHeaderSpanAttributes,")
        .contains("getResponseHeaderValueIgnoreCase,");

    assertWriteStringContent(fileOps.get(9), "/node/lib/telemetry", "otel.ts");

    var sdkHeaderFile =
        findWriteStringContent(fileOps, "/node/lib/telemetry", "sdkTelemetryHeader.ts");
    assertThat(sdkHeaderFile)
        .contains("SDK_TELEMETRY_HEADER_NAME = 'x-chargebee-sdk-telemetry'")
        .contains("SDK_TELEMETRY_FEATURES_KEY = 'f'");

    var sdkFeatureFile =
        findWriteStringContent(fileOps, "/node/lib/telemetry", "sdkTelemetryFeature.ts");
    assertThat(sdkFeatureFile)
        .contains("TELEMETRY_ADAPTER = 'ta'")
        .contains("CUSTOM_TRANSPORT = 'ct'")
        .contains("RETRY_CONFIG = 'rc'")
        .contains("AUTH_PROVIDER = 'ap'");

    var sdkStateFile =
        findWriteStringContent(fileOps, "/node/lib/telemetry", "sdkTelemetryState.ts");
    assertThat(sdkStateFile).contains("tryMarkEmitted()");

    var sdkEmitterFile =
        findWriteStringContent(fileOps, "/node/lib/telemetry", "sdkTelemetryEmitter.ts");
    assertThat(sdkEmitterFile)
        .contains("attachSdkTelemetryHeader")
        .contains("tryMarkEmitted()")
        .contains("SdkTelemetryFeature.RETRY_CONFIG")
        .contains("SdkTelemetryFeature.AUTH_PROVIDER");

    var indexContent = findWriteStringContent(fileOps, "/node/lib/telemetry", "index.ts");
    assertThat(indexContent).contains("SDK_TELEMETRY_HEADER_NAME");
    assertThat(indexContent).contains("SdkTelemetryFeature");
    assertThat(indexContent).contains("attachSdkTelemetryHeader");

    var esmEntry =
        fileOps.stream()
            .filter(op -> op instanceof FileOp.WriteString)
            .map(op -> (FileOp.WriteString) op)
            .filter(op -> op.fileName.equals("chargebee.esm.ts"))
            .map(op -> op.fileContent)
            .findFirst()
            .orElseThrow();
    assertThat(esmEntry)
        .contains("SDK_TELEMETRY_HEADER_NAME")
        .contains("CHARGEBEE_TELEMETRY_PREFER_HEADER");

    var cjsEntry =
        fileOps.stream()
            .filter(op -> op instanceof FileOp.WriteString)
            .map(op -> (FileOp.WriteString) op)
            .filter(op -> op.fileName.equals("chargebee.cjs.ts"))
            .map(op -> op.fileContent)
            .findFirst()
            .orElseThrow();
    assertThat(cjsEntry)
        .contains("module.exports.SDK_TELEMETRY_HEADER_NAME")
        .contains("module.exports.CHARGEBEE_TELEMETRY_PREFER_HEADER");
  }

  @Test
  void shouldGenerateAuthModule() throws IOException {
    var spec = buildSpec().done();
    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);

    assertCreateDirectoryFileOp(fileOps.get(15), "/node/lib", "/auth");
    var authFiles =
        List.of(
            "types.ts",
            "AuthError.ts",
            "clock.ts",
            "tokenEndpoint.ts",
            "CachedTokenSource.ts",
            "TokenAuthProvider.ts",
            "ApiKeyAuthProvider.ts",
            "index.ts",
            "jose.ts",
            "dpopProof.ts",
            "DpopPresenter.ts",
            "DpopTokenSource.ts",
            "dpop.ts",
            "clientAuth.ts",
            "ClientCredentialsTokenSource.ts",
            "oauth.ts");
    for (int i = 0; i < authFiles.size(); i++) {
      assertWriteStringContent(fileOps.get(16 + i), "/node/lib/auth", authFiles.get(i));
    }

    // The core (index and what it re-exports) must stay platform-neutral: it ships in the
    // worker builds too. Only the dpop and oauth subpaths may use node:crypto.
    for (var core :
        List.of(
            "types.ts",
            "AuthError.ts",
            "clock.ts",
            "tokenEndpoint.ts",
            "CachedTokenSource.ts",
            "TokenAuthProvider.ts",
            "index.ts")) {
      assertThat(findWriteStringContent(fileOps, "/node/lib/auth", core))
          .as(core)
          .doesNotContain("node:crypto")
          .doesNotContain("./jose.js")
          .doesNotContain("process.env");
    }
    assertThat(findWriteStringContent(fileOps, "/node/lib/auth", "jose.ts"))
        .contains("from 'node:crypto'");

    // Providers come from named factory functions; no namespace objects.
    assertThat(findWriteStringContent(fileOps, "/node/lib/auth", "index.ts"))
        .contains("export function apiKeyAuth(apiKey: string): AuthProvider {")
        .contains("return new ApiKeyAuthProvider(apiKey);")
        .doesNotContain("export const Auth");
    assertThat(findWriteStringContent(fileOps, "/node/lib/auth", "dpop.ts"))
        .contains("export function dpopAuth(options: DpopAuthOptions): AuthProvider {")
        .contains("export function dpopConfigFromEnv(")
        .contains("CHARGEBEE_DPOP_KEY")
        .contains("CHARGEBEE_DPOP_TOKEN_URL")
        .contains("CHARGEBEE_HOST_SUFFIX")
        .doesNotContain("export const Auth");
    assertThat(findWriteStringContent(fileOps, "/node/lib/auth", "oauth.ts"))
        .contains("export function oauthClientCredentials(")
        .contains("clientSecretBasic")
        .contains("clientSecretPost")
        .contains("privateKeyJwt")
        .doesNotContain("export const Auth");
    assertThat(findWriteStringContent(fileOps, "/node/lib/auth", "AuthError.ts"))
        .contains("INVALID_AUTH_CONFIG: 'invalid_auth_config'")
        .contains("TOKEN_ENDPOINT_UNREACHABLE: 'token_endpoint_unreachable'")
        .contains("INVALID_TOKEN_RESPONSE: 'invalid_token_response'")
        .contains("TOKEN_RATE_LIMITED: 'token_rate_limited'");

    assertThat(findWriteStringContent(fileOps, "/node/lib", "chargebee.esm.ts"))
        .contains(
            "export { apiKeyAuth, AuthError, AuthErrorCode, BearerPresenter, CachedTokenSource,"
                + " TokenAuthProvider } from './auth/index.js';")
        .contains("export type { AccessToken, AuthContext, AuthProvider,");
    assertThat(findWriteStringContent(fileOps, "/node/lib", "chargebee.cjs.ts"))
        .contains("module.exports.apiKeyAuth = apiKeyAuth;")
        .contains("module.exports.AuthError = AuthError;");
  }

  private String findWriteStringContent(
      List<FileOp> fileOps, String expectedBaseFilePath, String expectedFileName) {
    return fileOps.stream()
        .filter(op -> op instanceof FileOp.WriteString)
        .map(op -> (FileOp.WriteString) op)
        .filter(
            op ->
                op.baseFilePath.equals(expectedBaseFilePath)
                    && op.fileName.equals(expectedFileName))
        .map(op -> op.fileContent)
        .findFirst()
        .orElseThrow(() -> new AssertionError("Expected file not found: " + expectedFileName));
  }

  private String assertWriteStringContent(
      FileOp fileOp, String expectedBaseFilePath, String expectedFileName) {
    assertThat(fileOp).isInstanceOf(FileOp.WriteString.class);
    var writeStringFileOp = (FileOp.WriteString) fileOp;
    assertThat(writeStringFileOp.baseFilePath).isEqualTo(expectedBaseFilePath);
    assertThat(writeStringFileOp.fileName).isEqualTo(expectedFileName);
    return writeStringFileOp.fileContent;
  }

  @Test
  void shouldIncludeIdempotencyOptionAtEndpoint() throws IOException {
    var subscription = buildResource("subscription").withAttribute("id", true).done();
    var listSubscriptionOperation =
        buildListOperation("list")
            .forResource("subscription")
            .asIdempotentEndpoint()
            .withResponse(resourceResponseParam("subscription", subscription))
            .withSortOrder(3)
            .done();
    var spec =
        buildSpec()
            .withResource(subscription)
            .withOperation("/subscriptions", listSubscriptionOperation)
            .done();

    List<FileOp> fileOps = node.generate("/node/lib/resources", spec);
    assertThat(fileOps).hasSize(32);
    assertWriteStringFileOp(
        fileOps.get(0),
        "/node/lib/resources",
        "api_endpoints.ts",
        """
        type Method = 'GET' | 'POST' | 'PUT' | 'DELETE';
        type EndpointTuple = [
            action: string,
            method: Method,
            urlPrefix: string,
            urlSuffix: string | null,
            hasPathParameters: boolean,
            subDomain?: string | null,
            isJsonRequest?: boolean,
            jsonKeys?: any,
            options?:{
              isIdempotent?:boolean;
            }
        ];
        interface Endpoints {
            subscription : EndpointTuple[]
        }
        export const Endpoints:Endpoints = {
          "subscription": [
            [
              "list",
              "GET",
              "/subscriptions",
              null,
              false, null, false, {},{isIdempotent:true}
            ]
          ]
        };""");
  }
}
