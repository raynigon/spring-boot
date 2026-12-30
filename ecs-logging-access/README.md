# ECS Logging - Access

Access log functionality for Tomcat, emitting one JSON log entry per HTTP request in the
[ECS format](https://www.elastic.co/guide/en/ecs/current/index.html).

## Basic usage

Add the dependency and configure a `logback-access.xml` with an ECS encoder (see
`EcsAccessEncoder`). By default this logs one entry per request with method, path, status
code, timing, client address, session id and transaction id - no request/response bodies.

## Configuration (`raynigon.logging.access.*`)

| Property | Default | Description |
|---|---|---|
| `export-body` | `false` | Adds the request and response body to the log entry as `http.request.body.content` / `http.response.body.content`. See [Body export](#body-export). |
| `body-size-limit` | `10000` | Maximum number of characters kept per body field; longer bodies are truncated. |
| `exclude-endpoints` | `[]` | Exact request URIs (e.g. `/actuator/health`) for which no access log entry is written. Wildcards and path variables are not supported. |

### Body export

`export-body` is a debug feature. **Only enable it in development or test environments**:
bodies are logged for all endpoints, including those which receive or return credentials,
tokens or personal data.

The bodies of `multipart/form-data` requests are never exported. Capturing them would consume
the stream which the servlet container needs to parse the parts, and the request would fail.
The access log entry is still written, but without the request and the response body.
