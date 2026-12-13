# ADR001: Service blueprint

| | |
|---|---|
| Status | Decided |
| Date | 2026-12-13 |
| Approved by | @themathmagician |

## Impact at a glance

<!-- nugget: impact -->
| | Usability | Simplicity | Reliability | Security | Evolvability | In total |
|---|---|---|---|---|---|---|
| Before | 2 | 4 | 2 | 3 | 2 | 13 |
| After | 4 | 3 | 4 | 3 | 4 | 18 |
| **Score** | **+2** | **-1** | **+2** | **=** | **+2** | **+5** |
<!-- /nugget -->

<sub>A quality of the architecture is scored 1 to 5, before the decision and after it, and 5 is the good end in every column. The score is what the decision changes: + is better, - is worse, = is the same.</sub>

## Context

The hub is a tool for a modern cloud architecture: its parts are containers, and they run wherever containers
run, a Kubernetes cluster, a container service of a cloud, a laptop. Whatever runs a part, an orchestrator, a
gateway, a person, asks it the same three things: is it up, which build is it, and what routes does it have.
The service serves its OpenAPI document at a path of its framework and has neither a probe nor an info, and
the editor has none of the three. Which routes does every part that answers over HTTP provide, and under which
paths?

## Decision

<!-- nugget: the-decision -->
Every part that answers over HTTP provides `/livez`, `/readyz`, `/info`, and `/openapi.yaml` with
`/openapi.json`, the same paths in every part whatever it is built with, because whatever runs a part, and
whatever calls it, then asks each part in one way.
<!-- /nugget -->

- One route `/health` for both probes: left, a part that waits for its configuration would be restarted for it.
- The paths of each framework, as they come: left, each part is then asked in its own way.
- `/.well-known/api-catalog`, RFC 9727: left, it belongs to a host, and a part does not know its host.
- The body of the expired draft `application/health+json`: left, it is no standard.

## The blueprint

It holds for every part that answers over HTTP, the service `data-contract-hub`, the editor
`data-contract-editor`, and what stands in front of them, and for every part that is new, from its first commit.

| Route | Answers | With |
|---|---|---|
| `GET /livez` | does the part run | `200`, or `503` |
| `GET /readyz` | can the part serve | `200`, or `503` |
| `GET /info` | which build is this | `200`, and the name, the version, the commit, and the time of the build |
| `GET /openapi.yaml`, `GET /openapi.json` | what routes does it have | the OpenAPI document of the part |

- Behind a way in that gives a part a prefix the routes stand under it: `/hub/readyz`, `/editor/info`.
- The routes are open: no sign-in, no key, no role. None of them says a secret, a host, a token, or a setting.
- Each is a route of the OpenAPI document, as any other route is.

### The probes

- `/livez` says that the part runs and can answer. It asks nothing of another part, a repository, or a registry:
  a part that is up while what it calls is down says `200`, and is not restarted for it.
- `/readyz` says that the part can serve: its configuration is read. It says `503` until then, and when what it
  cannot serve without is gone.
- On Kubernetes `/livez` is the liveness probe and the startup probe of the container, and `/readyz` its
  readiness probe. A part that starts slowly, the service on its JVM, has its time in the startup probe, never
  in a delay of the liveness probe.
- The status code is the answer. The body is `{"status":"UP"}` or `{"status":"DOWN"}`, for a person who reads it.
- The answer comes in milliseconds, and is never kept by a cache: `Cache-Control: no-store`.

### The info

```json
{
  "name": "data-contract-hub",
  "version": "0.0.1",
  "commit": "359f3d1c0a…",
  "built": "2026-12-13T10:15:00Z"
}
```

- `version` is the tag of the release. A build that is no release says the version it was built as.
- `commit` is the full id of the commit the artifact was built from.
- The four are written into the artifact when it is built, once. They are never read from the environment of
  the machine it runs on: the same bytes say the same on every machine, and what the pipeline tested is what
  answers.
- On Kubernetes the label `app.kubernetes.io/version` of a part is the `version` of its `/info`.
- The command line says the same of itself: `docsie --version` prints the version and the commit.

### The OpenAPI document

- The document is generated from the routes, never written by hand.
- It is served at `/openapi.yaml` and `/openapi.json`, the names the specification recommends, and `/` shows it
  as a page to read and to try.
- The answer of `/` names what the part has in `Link` headers, so a client finds it without knowing a path:
  `rel="service-desc"` the OpenAPI document, `rel="service-doc"` the page, `rel="status"` `/readyz`.
- A copy is committed under `src/generated/openapi/`, written by a make target. The pipeline writes it again
  and fails when the two differ: a change of a route is seen in the pull request.
- `info.version` of the document is the `version` of `/info`.

### What a route answers and passes on

- An answer that is an error is a problem, `application/problem+json`, with `type`, `status`, `title`, `detail`,
  and `instance`.
- A part passes the headers `traceparent` and `tracestate` on to the part it calls, and writes the id of the
  trace in its log lines, so one request is followed through the editor and the service.

## Consequences

- The service gets `/livez`, `/readyz`, and `/info`, and serves its OpenAPI document at the two paths: a change
  of its settings and three routes, each behind its test.
- The editor gets all of it, in its server.
- The build of each part writes the version, the commit, and the time into the artifact.
- The pipeline asks `/readyz` and `/info` of the image it built, by its digest, before anything is published,
  and holds `commit` against the commit of the run.
- What deploys a part names its probes and its labels the same for every part, and needs no setting per part
  for them.
- A client that asked the service for its OpenAPI document at the old path asks at the new one.
- Each part has a test per route, at the lowest level that can prove it.

## What it is held against

Read 2026-12-13.

| What | Says | Here |
|---|---|---|
| [Kubernetes, probes](https://kubernetes.io/docs/concepts/configuration/liveness-readiness-startup-probes/) | a liveness probe passes when the app itself is healthy, a readiness probe may check what the app serves with, a startup probe is for a container that is long in coming up; a code from 200 to 399 is success; no path is prescribed | followed |
| [Kubernetes, the health of its API](https://kubernetes.io/docs/reference/using-api/health-checks/) | the API server answers `/livez` and `/readyz`; `/healthz` is deprecated since 1.16 | the two names are taken |
| [Kubernetes, recommended labels](https://kubernetes.io/docs/concepts/overview/working-with-objects/common-labels/) | `app.kubernetes.io/name`, `instance`, `version`, `component`, `part-of`, `managed-by` | a part deployed to Kubernetes carries them |
| [OpenAPI Specification 3.2.1](https://spec.openapis.org/oas/latest.html) | the entry document is recommended to be named `openapi.json` or `openapi.yaml` | followed; the version of the specification the generator writes is not checked |
| [RFC 8631](https://www.rfc-editor.org/rfc/rfc8631) | the link relations `service-desc`, `service-doc`, `service-meta`, `status` | three are used |
| [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) | the problem details of an HTTP API | followed; what the service answers today is not checked |
| [W3C Trace Context](https://www.w3.org/TR/trace-context/) | the headers `traceparent` and `tracestate`, a W3C Recommendation | followed |
| [RFC 9727](https://www.rfc-editor.org/rfc/rfc9727) | `/.well-known/api-catalog` lists the APIs of a publisher, as `application/linkset+json` | left, as the decision says |
| [Health check response format](https://datatracker.ietf.org/doc/html/draft-inadarei-api-health-check) | `application/health+json`, with `pass`, `fail`, `warn` | left: a draft that expired in 2022 |
