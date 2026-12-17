# Project notes

## Data model

MongoDB stores account documents in the `users` collection. The document contains a display name, normalized email, BCrypt password hash, assigned roles, and creation timestamp. API response DTOs omit the password hash.

## Main request flow

`HTTP request -> Spring Security filters -> Controller -> Service -> Repository -> MongoDB`

Authentication is performed by the security layer. Controllers remain thin and delegate business rules to services. DTOs define the public request/response contract; the mapper prevents persistence fields from leaking into API responses.

## Before production

Review refresh-token revocation/rotation, account verification and recovery, rate limits, security headers, monitoring, backups, TLS, and secret rotation. The current stateless refresh-token example is intended for learning and a starting point, not a complete production identity platform.
