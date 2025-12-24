#!/usr/bin/env bash
set -e

APP_NAME="chronix-backend"
IMAGE_NAME="chronix-backend:latest"

echo "🚀 Starting build for $APP_NAME"

echo "🧹 Cleaning previous builds..."
mvn clean

echo "📦 Building application JAR..."
mvn package -DskipTests

echo "🐳 Building Docker image..."
docker build -t $IMAGE_NAME .

echo "✅ Docker image built: $IMAGE_NAME"

echo "🎉 Done!"
