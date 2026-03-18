# API Gateway

## What is an API Gateway?

An API Gateway serves as a **single entry point for all client requests**, managing and routing them to appropriate backend services.

**Analogy:** Think of it as the front desk at a luxury hotel. Just as hotel guests don't need to know where the housekeeping office is located, clients shouldn't need to know about the internal structure of your microservices.

---

## Core Responsibilities

### Primary Function: Request Routing
Determining which backend service should handle each incoming request.

### Secondary Functions (Middleware)
- Authentication (JWT tokens)
- Rate limiting
- Caching
- SSL termination
- IP whitelisting/blacklisting
- CORS headers
- Response compression
- Logging and monitoring
- Request validation
- Service discovery integration

---

## Request Flow (Step by Step)

### 1. Request Validation
- Check if incoming requests are properly formatted
- Verify required headers are present
- Validate request body matches expected format
- **Purpose:** Catch obvious issues before they reach backend services

### 2. Middleware
Apply configured middleware tasks (auth, rate limiting, etc.)

### 3. Routing
The gateway maintains a routing table:

```yaml
routes:
  - path: /users/*
    service: user-service
    port: 8080
  - path: /orders/*
    service: order-service
    port: 8081
  - path: /payments/*
    service: payment-service
    port: 8082
```

Routing is based on:
- URL paths
- HTTP methods (GET, POST, etc.)
- Query parameters
- Request headers

### 4. Backend Communication
- Most services use HTTP
- Can translate between protocols (e.g., HTTP to gRPC)
- Allows internal services to use efficient protocols without clients needing to know

### 5. Response Transformation
Transform backend response into the format requested by the client.

**Example:**
```
Client: HTTP GET /users/123/profile
Gateway: userService.getProfile({ userId: "123" }) [gRPC]
Response to Client: JSON over HTTP
```

### 6. Caching
Before returning response, optionally cache it:
- **Full Response Caching:** For frequently accessed endpoints
- **Partial Caching:** Cache specific parts that change infrequently
- Cache in memory or distributed cache (Redis)

**Only cache data that:**
- Is read frequently
- Doesn't change often
- Is NOT user-specific

---

## Scaling an API Gateway

### Horizontal Scaling
- API Gateways are typically **stateless** → ideal for horizontal scaling
- Add more gateway instances behind a load balancer
- Can be abstracted as single "API Gateway + Load Balancer" box in interviews

### Global Distribution
For large applications with global users:
1. **Regional Deployments:** Deploy gateway instances in multiple geographic regions
2. **DNS-based Routing:** Use GeoDNS to route users to the nearest gateway
3. **Configuration Synchronization:** Ensure routing rules are consistent across regions

---

## Popular API Gateways

### Managed Services

| Service | Key Features |
|---------|--------------|
| **AWS API Gateway** | CloudWatch monitoring, Lambda integration, API keys, throttling |
| **Azure API Management** | Developer portal, policy-based config, OAuth/OpenID Connect |
| **Google Cloud Endpoints** | OpenAPI docs, gRPC support, GCP integration |

### Open Source Solutions

| Solution | Key Features |
|----------|--------------|
| **Kong** | Built on NGINX, extensive plugins, service mesh support |
| **Tyk** | Multi-data center, built-in analytics, GraphQL support |
| **Express Gateway** | Node.js based, lightweight, developer-friendly |

---

## When to Use an API Gateway

### ✅ Use When
- You have a **microservices architecture**
- Clients would otherwise need to know about and communicate with multiple services
- You need clean separation between internal architecture and external API

### ❌ Don't Use When
- Simple **monolithic application**
- Systems with a **single client type**
- Adding unnecessary complexity for simple use cases

---

## Interview Tips

> **Key Point:** The API Gateway is NOT the most interesting part of your design. Don't spend too much time here.

**What to say:**
> "I'll add an API Gateway to handle routing and basic middleware."

Then **move on** to more important parts of your design.

### Common Mistake
Emphasizing all the middleware functionality but **never mentioning request routing** - the core reason you need it.

---

## Quick Reference

| Aspect | Details |
|--------|---------|
| **Purpose** | Single entry point, routing, middleware |
| **Stateless?** | Yes - ideal for horizontal scaling |
| **Protocols** | HTTP, gRPC, WebSockets |
| **Caching** | Optional, for read-heavy, non-user-specific data |
| **Interview Time** | Minimal - mention and move on |
