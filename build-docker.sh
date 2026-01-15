#!/bin/bash

# Script para build da aplicação e criação da imagem Docker
# Usa build nativo ultra-minimal (menor imagem possível)

IMAGE_NAME="quarkus-exemplo1"
TAG="latest"

echo "🔨 Compilando aplicação Quarkus (Build Nativo Ultra-Minimal)..."
echo "⚠️  Build nativo requer mais memória e tempo (10-20 minutos)"
echo "📦 Produzirá a menor imagem possível (~30-50 MB)"
echo ""

echo "🐳 Construindo imagem Docker..."
docker build -t ${IMAGE_NAME}:${TAG} .

if [ $? -ne 0 ]; then
    echo "❌ Erro ao construir a imagem Docker"
    exit 1
fi

# Mostrar tamanho da imagem
echo ""
echo "✅ Imagem Docker criada com sucesso!"
echo "📦 Imagem: ${IMAGE_NAME}:${TAG}"
echo ""
echo "📊 Tamanho da imagem:"
docker images ${IMAGE_NAME}:${TAG} --format "table {{.Repository}}\t{{.Tag}}\t{{.Size}}"
echo ""
echo "Para executar:"
echo "  docker run -d --name quarkus-api -p 8888:8888 ${IMAGE_NAME}:${TAG}"
echo ""
echo "Ou use docker-compose:"
echo "  docker-compose up -d"
