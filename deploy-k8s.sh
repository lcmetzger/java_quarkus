#!/bin/bash

# Script para deploy no Kubernetes

echo "☸️  Fazendo deploy no Kubernetes..."

# Verificar se kubectl está disponível
if ! command -v kubectl &> /dev/null; then
    echo "❌ kubectl não encontrado. Por favor, instale o kubectl."
    exit 1
fi

# Aplicar ConfigMap
echo "📝 Aplicando ConfigMap..."
kubectl apply -f kubernetes/configmap.yaml

# Aplicar Deployment e Service
echo "🚀 Aplicando Deployment e Service..."
kubectl apply -f kubernetes/deployment.yaml

# Aguardar pods ficarem prontos
echo "⏳ Aguardando pods ficarem prontos..."
kubectl wait --for=condition=ready pod -l app=quarkus-exemplo1 --timeout=120s

# Mostrar status
echo ""
echo "📊 Status do deployment:"
kubectl get pods -l app=quarkus-exemplo1
kubectl get svc quarkus-exemplo1-service

echo ""
echo "✅ Deploy concluído com sucesso!"
echo ""
echo "Para acessar a aplicação:"
echo "  kubectl port-forward svc/quarkus-exemplo1-service 8888:80"
echo ""
echo "Para ver logs:"
echo "  kubectl logs -f deployment/quarkus-exemplo1"
