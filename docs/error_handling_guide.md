# Error Details in Google Cloud Java Client Libraries

This guide explains how Google Cloud Java client libraries represent structured API errors with [`ErrorDetails`](https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ErrorDetails) and [`ApiException`](https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException), how to inspect typed error payloads, and how to access error details across asynchronous calls, long-running operations, and handwritten client libraries.

---

## 1. What Are Structured Error Details?

Google Cloud services return errors following the [AIP-193](https://google.aip.dev/193) error model. Every API error contains up to three parts:

1. Status code: a canonical [`StatusCode.Code`](https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.StatusCode.Code) (such as `PERMISSION_DENIED`, `NOT_FOUND`, or `INVALID_ARGUMENT`) shared across gRPC and HTTP/JSON. Call `e.getStatusCode().getCode()` for the canonical code and `e.getStatusCode().getTransportCode()` for the underlying gRPC or HTTP status.
2. Error message: a human-readable summary returned by `e.getMessage()`. Use this text for reading and logs, not for programmatic matching, because wording can change.
3. Structured error details: typed Protocol Buffer payloads defined in [`google/rpc/error_details.proto`](https://github.com/googleapis/googleapis/blob/master/google/rpc/error_details.proto). Unlike free-form message text, structured error details carry stable, machine-readable fields that identify the exact cause of a failure (for example, an `ErrorInfo` reason like `SERVICE_DISABLED`, a missing IAM permission, a `BadRequest` field name, or a `Help` URL).

### Example structured error payload

The following sample payload uses Cloud Translation (`translate.googleapis.com`) as an example of a `PERMISSION_DENIED` error returned when an API is disabled in a project. Not every Google Cloud API or error path returns structured error details, and the attached detail types vary by service and error:

```json
{
  "code": 403,
  "status": "PERMISSION_DENIED",
  "message": "Cloud Translation API has not been used in project PROJECT_ID before or it is disabled.",
  "details": [
    {
      "@type": "type.googleapis.com/google.rpc.ErrorInfo",
      "reason": "SERVICE_DISABLED",
      "domain": "googleapis.com",
      "metadata": {
        "consumer": "projects/PROJECT_ID",
        "service": "translate.googleapis.com"
      }
    },
    {
      "@type": "type.googleapis.com/google.rpc.Help",
      "links": [
        {
          "description": "Google developers console API activation",
          "url": "https://console.developers.google.com/apis/api/translate.googleapis.com/overview?project=PROJECT_ID"
        }
      ]
    }
  ]
}
```

### Standard error detail types in `ErrorDetails`

GAX-based client libraries parse standard payloads into [`com.google.api.gax.rpc.ErrorDetails`](https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ErrorDetails), accessible via `ApiException.getErrorDetails()`:

| Getter on `ErrorDetails` | Protobuf type | What it contains |
| :--- | :--- | :--- |
| `getErrorInfo()` | [`ErrorInfo`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.ErrorInfo) | Machine-readable `reason` (such as `SERVICE_DISABLED` or `IAM_PERMISSION_DENIED`), `domain` (such as `googleapis.com`), and key-value `metadata`. Also exposed directly via `e.getReason()`, `e.getDomain()`, and `e.getMetadata()`. |
| `getBadRequest()` | [`BadRequest`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.BadRequest) | List of invalid request fields (`field` and `description`). |
| `getHelp()` | [`Help`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.Help) | Links (`description` and `url`) to documentation or Cloud Console actions. |
| `getQuotaFailure()` | [`QuotaFailure`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.QuotaFailure) | Quota violations (`subject`, `description`, metric, and dimensions). |
| `getPreconditionFailure()` | [`PreconditionFailure`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.PreconditionFailure) | Failed preconditions (`type`, `subject`, `description`). |
| `getRetryInfo()` | [`RetryInfo`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.RetryInfo) | Suggested minimum wait time (`getRetryDelay()`) before retrying. |
| `getResourceInfo()` | [`ResourceInfo`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.ResourceInfo) | Affected resource (`resourceType`, `resourceName`, `owner`, `description`). |
| `getRequestInfo()` | [`RequestInfo`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.RequestInfo) | Server request identifiers (`requestId` and `servingData`) useful for support tickets. |
| `getLocalizedMessage()` | [`LocalizedMessage`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.LocalizedMessage) | End-user-safe error message with its `locale`. |
| `getDebugInfo()` | [`DebugInfo`](https://docs.cloud.google.com/java/docs/reference/proto-google-common-protos/latest/com.google.rpc.DebugInfo) | Extra server-side diagnostic text (`detail` and `stackEntries`). |

> [!NOTE]
> Always check both `e.getErrorDetails() != null` and the specific getter (for example, `details.getBadRequest() != null`). Not all services attach structured error details on every error. Over gRPC, `getErrorDetails()` returns `null` if the server did not send trailing error metadata (`grpc-status-details-bin`). Over HTTP/JSON, `getErrorDetails()` returns an empty `ErrorDetails` object whose getters return `null` when no standard details are present.

For the full specification of error codes and detail payloads, see [AIP-193: Errors](https://google.aip.dev/193) and [IAM permission error messages](https://docs.cloud.google.com/iam/docs/permission-error-messages).

---

## 2. Inspecting `ErrorDetails` Programmatically

Use `e.getReason()`, `e.getDomain()`, `e.getMetadata()`, and `e.getErrorDetails()` to inspect structured payloads for debugging or runtime handling.

The following example sends an incomplete `Document` (missing `content`) to the Cloud Natural Language API v2 and inspects the structured details on `ApiException`:

```java
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ErrorDetails;
import com.google.cloud.language.v2.AnalyzeSentimentResponse;
import com.google.cloud.language.v2.Document;
import com.google.cloud.language.v2.LanguageServiceClient;
import com.google.rpc.BadRequest;
import com.google.rpc.Help;
import com.google.rpc.PreconditionFailure;
import com.google.rpc.QuotaFailure;
import java.io.IOException;

public static void examineErrorDetails() throws IOException {
  try (LanguageServiceClient client = LanguageServiceClient.create()) {
    Document document = Document.newBuilder().setType(Document.Type.PLAIN_TEXT).build();
    AnalyzeSentimentResponse response = client.analyzeSentiment(document);
    System.out.println(response);
  } catch (ApiException e) {
    System.err.printf("status=%s, message=%s%n", e.getStatusCode().getCode(), e.getMessage());

    // Check ErrorInfo for a stable machine-readable reason, service domain, and key-value context
    // (such as SERVICE_DISABLED or IAM_PERMISSION_DENIED). These shortcuts return null if absent.
    if (e.getReason() != null) {
      System.err.printf(
          "reason=%s, domain=%s, metadata=%s%n", e.getReason(), e.getDomain(), e.getMetadata());
    }

    ErrorDetails details = e.getErrorDetails();
    if (details != null) {
      // Check BadRequest to find which specific request fields were missing or invalid.
      BadRequest badRequest = details.getBadRequest();
      if (badRequest != null) {
        for (BadRequest.FieldViolation violation : badRequest.getFieldViolationsList()) {
          System.err.printf(
              "Invalid field '%s': %s%n", violation.getField(), violation.getDescription());
        }
      }

      // Check Help for documentation links or Google Cloud Console URLs to resolve the issue.
      Help help = details.getHelp();
      if (help != null) {
        for (Help.Link link : help.getLinksList()) {
          System.err.printf("Help: %s (%s)%n", link.getDescription(), link.getUrl());
        }
      }

      // Check QuotaFailure to see which quota limit was exceeded and why.
      QuotaFailure quotaFailure = details.getQuotaFailure();
      if (quotaFailure != null) {
        for (QuotaFailure.Violation violation : quotaFailure.getViolationsList()) {
          System.err.printf(
              "Quota violation '%s': %s%n", violation.getSubject(), violation.getDescription());
        }
      }

      // Check PreconditionFailure to see which system or resource state requirement was not met.
      PreconditionFailure preconditionFailure = details.getPreconditionFailure();
      if (preconditionFailure != null) {
        for (PreconditionFailure.Violation violation : preconditionFailure.getViolationsList()) {
          System.err.printf(
              "Precondition failed [%s] '%s': %s%n",
              violation.getType(), violation.getSubject(), violation.getDescription());
        }
      }
    }
  }
}
```

Example output:

```text
status=INVALID_ARGUMENT, message=io.grpc.StatusRuntimeException: INVALID_ARGUMENT: One of content, or gcs_content_uri must be set.
Invalid field 'document.content': Must have some text content to annotate.
```

---

## 3. Async Calls and Long-Running Operations

Calling `.get()` on an `ApiFuture<T>` or `OperationFuture<ResponseT, MetadataT>` wraps the `ApiException` inside `java.util.concurrent.ExecutionException`.

- For `ApiFuture<T>`, call `ApiExceptions.callAndTranslateApiException(future)` to rethrow the underlying `ApiException` directly.
- For `OperationFuture<ResponseT, MetadataT>`, unwrap `ExecutionException.getCause()` to access `ErrorDetails` on the failed operation:

```java
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ErrorDetails;
import java.util.concurrent.ExecutionException;

public static <R, M> R waitForOperation(OperationFuture<R, M> operationFuture)
    throws InterruptedException {
  try {
    return operationFuture.get();
  } catch (ExecutionException e) {
    if (e.getCause() instanceof ApiException) {
      ApiException apiException = (ApiException) e.getCause();
      System.err.printf(
          "Operation failed: status=%s, reason=%s, domain=%s, metadata=%s%n",
          apiException.getStatusCode().getCode(),
          apiException.getReason(),
          apiException.getDomain(),
          apiException.getMetadata());
      ErrorDetails details = apiException.getErrorDetails();
      if (details != null && details.getBadRequest() != null) {
        System.err.println(details.getBadRequest().getFieldViolationsList());
      }
      throw apiException;
    }
    throw new RuntimeException(e.getCause());
  }
}
```

---

## 4. Handwritten Client Libraries

Most libraries in this repository throw `ApiException` directly. Several handwritten libraries throw their own exception classes:

| Library | Transport | Exception thrown | How to access structured error details |
| :--- | :--- | :--- | :--- |
| Cloud Storage | HTTP/JSON (default) | `StorageException` (`BaseHttpServiceException`) | Read `e.getCode()` (HTTP status), `e.getReason()`, `e.getMessage()`, and `e.getLocation()`. `ErrorDetails` is not populated on this HTTP path. |
| Cloud Storage | gRPC (`StorageOptions.grpc()`) | `StorageException` wrapping `ApiException` | Check `if (e.getCause() instanceof ApiException)` to read full `ErrorDetails`. |
| BigQuery | HTTP/JSON | `BigQueryException` (`BaseHttpServiceException`) | Read `e.getCode()`, `e.getReason()`, `e.getError()`, and `e.getErrors()`. Job failures report `e.getCode() == 0`, and rate limits can arrive with HTTP `403`, so inspect `getReason()` and `getErrors()`. |
| Cloud Firestore | gRPC | `ExecutionException` wrapping `ApiException`, or `FirestoreException` | Unwrap `e.getCause()` for `ApiException` and `ErrorDetails`. On `FirestoreException`, also check `e.getStatus()`. |
| Cloud Logging | gRPC | `LoggingException` (`BaseGrpcServiceException`) | Check `if (e.getCause() instanceof ApiException)` for `ErrorInfo` and `ErrorDetails`. Note that `LoggingException.getReason()` returns the gRPC status name rather than `ErrorInfo.getReason()`. |
| Cloud Pub/Sub | gRPC (`Publisher` and `Subscriber`), gRPC and HTTP/JSON (admin clients) | `ApiException` (or wrapped in `ExecutionException` on `Publisher.publish()`) | Unwrap `ExecutionException` if needed and inspect `ApiException.getErrorDetails()`. |
| Cloud Spanner | gRPC | `SpannerException` (`BaseGrpcServiceException`) | Call `e.getReason()`, `e.getDomain()`, `e.getMetadata()`, and `e.getErrorDetails()` directly. |

---

## 5. Related Resources

- [AIP-193: Errors](https://google.aip.dev/193): Standard Google Cloud API error model and detail payloads.
- [`google/rpc/error_details.proto`](https://github.com/googleapis/googleapis/blob/master/google/rpc/error_details.proto): Protobuf definitions for all standard error detail types.
- [IAM permission error messages](https://docs.cloud.google.com/iam/docs/permission-error-messages): Interpreting IAM `PERMISSION_DENIED` errors and `ErrorInfo` metadata.
- [`ApiException`](https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException) and [`ErrorDetails`](https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ErrorDetails): Javadoc reference for GAX exceptions and error details.
- [Observability Guide](observability_guide.md): Structured logging, OpenTelemetry tracing, and metrics.
- [Configure client-side retries](https://docs.cloud.google.com/java/docs/client-retries): Customizing GAX automatic retries and timeouts.
- [Troubleshoot Google Cloud Java Client Libraries](https://docs.cloud.google.com/java/docs/troubleshooting): Client debug logging, ALPN checks, and dependency conflict resolution.
