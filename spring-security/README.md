# spring-security

## How JWT authentication works

```mermaid
sequenceDiagram
    actor Client
    participant AuthController as Auth Controller
    participant JwtService as JwtService
    participant Filter as JwtAuthenticationFilter
    participant SecurityContext as SecurityContext
    participant Resource as Protected Endpoint

    Note over Client,AuthController: 1. Login
    Client->>AuthController: POST /login (username, password)
    AuthController->>AuthController: Authenticate credentials
    AuthController->>JwtService: generateToken(userDetails)
    JwtService-->>AuthController: signed JWT
    AuthController-->>Client: 200 OK { token }

    Note over Client,Resource: 2. Access a protected resource
    Client->>Filter: GET /api/resource\nAuthorization: Bearer <token>
    Filter->>Filter: Extract token from header

    alt No/invalid Bearer header
        Filter->>Resource: continue filter chain unauthenticated
        Resource-->>Client: 401/403
    else Bearer token present
        Filter->>JwtService: extractUsername(token)
        JwtService-->>Filter: username
        Filter->>JwtService: isTokenValid(token, userDetails)
        JwtService->>JwtService: verify signature + expiration
        JwtService-->>Filter: valid / invalid

        alt Token valid
            Filter->>SecurityContext: setAuthentication(userDetails)
            Filter->>Resource: continue filter chain (authenticated)
            Resource-->>Client: 200 OK
        else Token invalid/expired
            Filter->>Resource: continue filter chain unauthenticated
            Resource-->>Client: 401 Unauthorized
        end
    end
```

## JwtAuthenticationFilter decision flow

```mermaid
flowchart TD
    A["Request arrives"] --> B{"Authorization header present and starts with Bearer?"}
    B -- No --> C["Continue filter chain unauthenticated"]
    B -- Yes --> D["Extract JWT substring after Bearer"]
    D --> E["jwtService extractUsername from token"]
    E --> F{"username not null AND no existing Authentication in SecurityContext?"}
    F -- No --> C
    F -- Yes --> G["Load UserDetails via UserDetailsService"]
    G --> H["jwtService isTokenValid check"]
    H --> I{"Valid?"}
    I -- No --> C
    I -- Yes --> J["Build UsernamePasswordAuthenticationToken"]
    J --> K["Set Authentication in SecurityContext"]
    K --> C
    C --> L["Rest of security filter chain"]
    L --> M{"Authenticated and authorized?"}
    M -- Yes --> N["200 OK - reach protected endpoint"]
    M -- No --> O["401 or 403"]
```
