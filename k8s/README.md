# Stage 3 (Lab 4): Docker Compose + Kubernetes (Helm, HPA, RBAC, Ingress)

## 1. Local full-stack via Docker Compose
Ensure `infra/.env` contains `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB`, `JWT_SECRET` (see `infra/.env.example`):

```bash
cd infra
docker compose up -d --build
docker compose ps
curl http://localhost:8081/actuator/health
curl -X POST http://localhost:8081/api/bmi -H "Content-Type: application/json" -d '{"weightKg":70,"heightCm":175}'
```

Web UI: `http://localhost:8081`

## 2. Kubernetes (minikube) + Helm
```bash
minikube start --driver=docker
minikube addons enable metrics-server
minikube addons enable ingress

# Build image inside minikube (or pull from GHCR)
minikube image build -t health-tracker-server:local ./server

# Lint & deploy into dedicated namespace
helm lint ./k8s/helm/health-tracker
helm upgrade --install ht ./k8s/helm/health-tracker \
  --namespace health-tracker --create-namespace \
  --set image.repository=health-tracker-server \
  --set image.tag=local \
  --set image.pullPolicy=IfNotPresent \
  --set secrets.postgresPassword='YourStrongPassword!' \
  --set secrets.jwtSecret='YourVeryLongJwtSecretAtLeast32Chars!'

kubectl get pods,svc,hpa,ingress -n health-tracker
```

## 3. Helm upgrade & rollback
```bash
helm upgrade ht ./k8s/helm/health-tracker -n health-tracker --reuse-values --set autoscaling.enabled=false --set replicaCount=3
helm history ht -n health-tracker
helm rollback ht 1 -n health-tracker
```

## 4. RBAC check
```bash
# Expected: yes
kubectl auth can-i get pods -n health-tracker --as=system:serviceaccount:health-tracker:health-tracker-sa
# Expected: no
kubectl auth can-i delete pods -n health-tracker --as=system:serviceaccount:health-tracker:health-tracker-sa
# Expected: no (outside namespace)
kubectl auth can-i get pods -n default --as=system:serviceaccount:health-tracker:health-tracker-sa
```

## 5. Ingress check (in separate terminal run `minikube tunnel`)
```bash
curl --resolve health-tracker.local:80:127.0.0.1 http://health-tracker.local/actuator/health
curl --resolve health-tracker.local:80:127.0.0.1 -X POST http://health-tracker.local/api/bmi \
  -H "Content-Type: application/json" -d '{"weightKg":70,"heightCm":175}'
```

## 6. HPA load test
```bash
kubectl run -n health-tracker load-gen --rm -i --tty --image=busybox:1.36 -- \
  sh -c "while true; do wget -q -O- --post-data='{\"weightKg\":70,\"heightCm\":175}' --header='Content-Type: application/json' http://ht-health-tracker-api:8080/api/bmi > /dev/null; done"
kubectl get hpa -n health-tracker -w
```
