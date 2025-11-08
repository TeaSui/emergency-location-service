# Emergency Location Service API

A Spring Boot service that provides emergency location functionality using the What3Words API, specifically designed for emergency services.

## Configuration

### Environment Variables

Before running the application, set your What3Words API key as an environment variable:

```
what3words.api.key=9RWUTTE3
```

### Redis Setup

Use Docker Compose to set up a Redis instance for caching:
```
version: '3.8'
services:
  redis:
    image: redis:7-alpine
    container_name: redis
    ports:
      - "6379:6379"
    command: redis-server --bind 0.0.0.0 --appendonly yes --maxmemory-policy allkeys-lru
    volumes:
      - redis-data:/data
    networks:
      - app-network
    healthcheck:
      test: ["CMD", "redis-cli", "-p", "6379", "ping"]
      interval: 30s
      timeout: 10s
      retries: 3

volumes:
  redis-data:
    driver: local
```

### API Testing with Postman

The project includes two Postman files for API testing:

1. **`Emergency Location Service API.postman_collection.json`** - API endpoint collection
2. **`Emergency Location Service Environment.postman_environment.json`** - Environment variables

**To use:**
1. Import both files into Postman
2. Select the "Emergency Location Service Environment"
3. Run the collection tests

### Cache Configuration
- **Coordinates Cache:** Caches coordinate-to-3WA conversions
- **Addresses Cache:** Caches 3WA-to-coordinate conversions  
- **Languages Cache:** Caches language conversions
- **TTL:** 15 minutes (900,000ms)

## Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Controller    │───▶│    Service      │───▶│  What3Words API │
│                 │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       
         ▼                       ▼                       
┌─────────────────┐    ┌─────────────────┐              
│   Validation    │    │   Redis Cache   │              
│                 │    │                 │              
└─────────────────┘    └─────────────────┘              
```

## 📊 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/emergencyapi/coord-to-3wa` | Convert coordinates to 3WA |
| `GET` | `/emergencyapi/3wa-to-coord` | Convert 3WA to coordinates |
| `GET` | `/emergencyapi/language-convert` | Convert 3WA language |

