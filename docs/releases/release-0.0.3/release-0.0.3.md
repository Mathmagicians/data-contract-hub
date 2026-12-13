# Release 0.0.3

| **Version** | **Date** | **Updated** | **Branch** |
|-------------|----------|-------------|------------|
| 0.0.3 | | 2026-12-13 | not started |

The hub is installed on a company's cluster, AKS, by a deploy of Argo CD. It waits for
[release 0.0.1](../release-0.0.1/release-0.0.1.md): the parts in the hub, and their images published.

| Feature | Issue | State | Examples agreed | Spec signed | Spec green | Map |
|---------|-------|-------|-----------------|-------------|------------|-----|
| The hub is deployed to a Kubernetes cluster by Argo CD | | Discovery | | | | [map](discovery.md#the-hub-is-deployed-to-a-kubernetes-cluster-by-argo-cd) |

## The work package

| Feature | Where | Task |
|---|---|---|
| The hub is deployed to a Kubernetes cluster by Argo CD | `data-contract-hub` | the map, agreed rule by rule, and its questions answered |
| | | the chart of the hub under `deploy/`: a deployment and a service per part, the way in, the probes on the routes of [ADR001](../../adr/adr001-service-blueprint.md), and the labels Kubernetes recommends |
| | | the chart rendered and held against the schemas of Kubernetes in `make check`, and installed on a cluster on the machine by a make target, the three routes of each part asked |
| | | the pipeline publishes the chart under the version of the release, with the images it names by their digests |
| | | the page of the README: how a company points Argo CD at the hub, and the values it sets |
| | the company's repository | an application of Argo CD that names the chart at a version, with the company's values; nothing of it is in the hub |
