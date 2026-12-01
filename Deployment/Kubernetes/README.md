# Run AlertHub with Kubernetes

The manifests deploy AlertHub to the alerthub namespace. Each application has its own directory, and Kafka and Redis are under _infra.

## Prepare the cluster and images

Use the local build steps in the [Docker Compose guide](../Docker/README.md) through the JAR build. Then run the following from the repository root. The Application Deployments use the same local image tags produced by Compose.

```powershell
minikube start --driver=docker
docker compose --env-file .env -f Deployment/Docker/docker-compose.yaml build
if ($LASTEXITCODE -ne 0) { throw 'Application image build failed.' }
foreach ($service in 'action', 'email', 'evaluation', 'gateway', 'loader', 'logger', 'metric', 'processor', 'security', 'sms', 'user') {
    minikube image load "alerthub-$service-ms:local" --overwrite
    if ($LASTEXITCODE -ne 0) { throw "Failed to load image for $service" }
}
```

For a shared cluster, build from the cleaned tree and supply registry image references and a suitable pull policy through deployment overlays. The checked-in manifests use local images and the infrastructure images listed in the manifests.

## Supply credentials

Use your secret manager to provision the Secret alerthub-secrets in the alerthub namespace. For a local cluster, copy [.env.example](../../.env.example) to a private .env.kubernetes file at the repository root, then fill in the same keys described in the [credential settings](../Docker/README.md#credential-settings). Use UTF-8 with one unquoted KEY=VALUE per line. kubectl treats values literally, including quotes. Omit optional keys you leave unset.

```powershell
kubectl apply -f Deployment/Kubernetes/00-namespace.yaml
kubectl -n alerthub create secret generic alerthub-secrets --from-env-file=.env.kubernetes --dry-run=client -o yaml |
    kubectl apply --server-side -f -
kubectl -n alerthub get secret alerthub-secrets -o name
```

The pipeline sends the manifest directly to kubectl. Keep its output out of logs and restrict access to the input file and the cluster Secret. Enable encryption at rest and limit who can read Secrets on shared clusters. If a secret manager already owns the Secret, update it there.

Set ADMIN_BOOTSTRAP_PASSWORD for a new UserMS database. After the administrator is created, remove that key from the managed Secret. Remove it explicitly if updating an existing Secret managed by a different tool. Restart affected workloads after environment-backed Secret changes. For existing databases, apply account or password changes inside MySQL before switching the applications to new credentials. The [Docker guide](../Docker/README.md#credential-settings) covers database migration and resetting an existing administrator.

## Deploy and check

On Windows, run the existing deployment script after the Secret is present.

```powershell
.\Deployment\Kubernetes\apply-all.bat
kubectl -n alerthub get pods
kubectl -n alerthub get services
minikube service gateway-ms -n alerthub --url
```

To deploy manually, apply _infra, followed by the application folders under Deployment/Kubernetes. The gateway is available via NodePort 31007.
