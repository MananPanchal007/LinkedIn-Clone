#!/bin/bash

echo "Starting LinkedIn Clone Infrastructure Services..."
echo "=================================================="

# Start infrastructure services
docker-compose up -d postgres kafka redis zipkin elasticsearch logstash kibana

echo ""
echo "Waiting for services to be healthy..."
sleep 30

echo ""
echo "Services Status:"
docker-compose ps

echo ""
echo "Services are starting up. Please wait a few more seconds for them to be fully ready."
echo ""
echo "Access points:"
echo "  - Application: http://localhost:8080"
echo "  - Zipkin: http://localhost:9411"
echo "  - Kibana: http://localhost:5601"
echo "  - Elasticsearch: http://localhost:9200"
echo ""
echo "To start the application, run:"
echo "  docker-compose up --build linkedin-app"
echo ""
echo "Or for local development:"
echo "  mvn spring-boot:run"

