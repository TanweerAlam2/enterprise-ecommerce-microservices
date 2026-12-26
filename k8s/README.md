# Kubernetes deployment starter

Build and push each service image, then update the image names in `deployments.yaml`.
Apply with:
```bash
kubectl apply -f deployments.yaml
kubectl get deployments,services
```
For production, use Secrets for credentials, readiness/liveness probes, resource requests/limits,
network policies, ingress with TLS, persistent external databases, and non-root containers.
