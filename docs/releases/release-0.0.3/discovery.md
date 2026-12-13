# Discovery, release 0.0.3

## The hub is deployed to a Kubernetes cluster by Argo CD

**Goal:** a company installs the hub on its own cluster, AKS, with a deploy of Argo CD, and serves its own
configuration there. Decided 2026-12-13, themathmagician.

**Story:** as a platform engineer of a company, I point Argo CD at the hub's chart at a version and set my
values, so that the service and the editor run on my cluster on my configuration, and a new version of the hub
is a change of one number in my repository.

### Rule: A part needs nothing of a cluster but its image, its environment, and the blueprint

- A part is an image that is configured by its environment, and follows
  [the blueprint of a service, ADR001](../../adr/adr001-service-blueprint.md): `/livez` is its liveness probe,
  `/readyz` its readiness probe, `/info` says which build runs
- A part keeps nothing on its disk that has to outlive it: a pod that is replaced serves as the one before it
- A part that would have to change for a cluster, or for the demo, is a finding

### Rule: The chart of the hub is what Argo CD reads

- The hub holds one chart, under `deploy/`: a deployment and a service per part, and the way in
- The chart names each image by the version of the release and its digest, the same bytes the pipeline tested
- The chart is published with the release, under the version of the release
- A company sets its values outside the hub: its host, its configuration's repository and ref, its registry
  when it mirrors the images, its way in, its way to sign in
- Nothing of a company is in the chart: its defaults serve `examples/`

### Rule: A secret is the cluster's

- The token of a configuration's repository that is not public, and the secrets of a sign-in, are named by the
  chart as secrets of the cluster, and are never values of the chart
- How a secret comes onto the cluster, a vault of the company or a sealed file, is the company's

### Rule: A deploy is a commit

- An application of Argo CD in the company's repository names the chart and its version
- A new version of the hub is deployed by changing that version, and taken back by changing it back
- Argo CD shows the application healthy when every part answers `UP` on its readiness probe

**Questions**

1. A Helm chart, or plain manifests with Kustomize? A chart: a company sets values and changes no file of the
   hub.
2. Where the images and the chart are published, so that a cluster takes them without a token of the hub's.
   The registry of GitHub, public, as the repository is.
3. The way in: an Ingress, or the Gateway API, and one host with a path per part, `/hub/`, `/editor/`, or a
   host per part? It depends on whether the editor is built to live under a prefix, which is not checked.
4. How a user signs in on a company's cluster. The editor's one place to sign in,
   [release 0.0.1](../release-0.0.1/discovery.md), with the company's provider, Entra ID on AKS: in this
   release, or the one after?
5. The catalog on the cluster: OpenMetadata is the company's to run, and the hub loads contracts into it, or
   the chart brings it?
6. Which cluster on a machine proves the chart, and in the pipeline. Each is an external, and is reviewed
   before it is named.
