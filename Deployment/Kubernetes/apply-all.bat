@echo off
setlocal
pushd "%~dp0" || exit /b 1
kubectl apply -f 00-namespace.yaml || goto :failed
kubectl -n alerthub get secret alerthub-secrets -o name >nul 2>&1
if errorlevel 1 (
    echo Cannot read Secret alerthub-secrets in the alerthub namespace. See README.md for setup.
    goto :failed
)
kubectl apply -f _infra\redis.service.yaml || goto :failed
kubectl apply -f _infra\redis.deployment.yaml || goto :failed
kubectl apply -f _infra\kafka.service.yaml || goto :failed
kubectl apply -f _infra\kafka.deployment.yaml || goto :failed
kubectl apply -f user-ms\user-db.service.yaml || goto :failed
kubectl apply -f user-ms\user-db.StatefulSet.yaml || goto :failed
kubectl apply -f loader-ms\loader-db.service.yaml || goto :failed
kubectl apply -f loader-ms\loader-db.StatefulSet.yaml || goto :failed
kubectl apply -f metric-ms\metric-db.service.yaml || goto :failed
kubectl apply -f metric-ms\metric-db.StatefulSet.yaml || goto :failed
kubectl apply -f action-ms\action-db.service.yaml || goto :failed
kubectl apply -f action-ms\action-db.StatefulSet.yaml || goto :failed
kubectl apply -f logger-ms\logger-db.service.yaml || goto :failed
kubectl apply -f logger-ms\logger-db.StatefulSet.yaml || goto :failed
kubectl apply -f user-ms\user-ms.service.yaml || goto :failed
kubectl apply -f user-ms\user-ms.deployment.yaml || goto :failed
kubectl apply -f loader-ms\loader-ms.service.yaml || goto :failed
kubectl apply -f loader-ms\loader-ms.deployment.yaml || goto :failed
kubectl apply -f metric-ms\metric-ms.service.yaml || goto :failed
kubectl apply -f metric-ms\metric-ms.deployment.yaml || goto :failed
kubectl apply -f logger-ms\logger-ms.service.yaml || goto :failed
kubectl apply -f logger-ms\logger-ms.deployment.yaml || goto :failed
kubectl apply -f security-ms\security-ms.service.yaml || goto :failed
kubectl apply -f security-ms\security-ms.deployment.yaml || goto :failed
kubectl apply -f action-ms\action-ms.service.yaml || goto :failed
kubectl apply -f action-ms\action-ms.deployment.yaml || goto :failed
kubectl apply -f processor-ms\processor-ms.service.yaml || goto :failed
kubectl apply -f processor-ms\processor-ms.deployment.yaml || goto :failed
kubectl apply -f email-ms\email-ms.service.yaml || goto :failed
kubectl apply -f email-ms\email-ms.deployment.yaml || goto :failed
kubectl apply -f sms-ms\sms-ms.service.yaml || goto :failed
kubectl apply -f sms-ms\sms-ms.deployment.yaml || goto :failed
kubectl apply -f evaluation-ms\evaluation-ms.service.yaml || goto :failed
kubectl apply -f evaluation-ms\evaluation-ms.deployment.yaml || goto :failed
kubectl apply -f gateway-ms\gateway-ms.service.yaml || goto :failed
kubectl apply -f gateway-ms\gateway-ms.deployment.yaml || goto :failed
kubectl get pods -n alerthub || goto :failed
popd
exit /b 0

:failed
popd
exit /b 1
