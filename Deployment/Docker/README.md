# Run AlertHub with Docker Compose

Run these steps from the repository root with JDK 26, Maven, and Docker Compose v2 or newer.

1. Copy [.env.example](../../.env.example) to a private `.env` file at the repository root.
2. Fill in the required entries using the notes below. Compose passes each credential only to the services that reference it. Keep the file readable only by your account, and keep it outside the service build contexts.
3. Build the backend JARs and validate the resolved Compose configuration without printing the values.

```powershell
if (!(Test-Path -LiteralPath .env)) {
    Copy-Item -LiteralPath .env.example -Destination .env
}
# Edit .env before continuing.
Push-Location Scripts
try {
    .\02-build-jars.bat
    if ($LASTEXITCODE -ne 0) { throw 'Backend build failed.' }
} finally {
    Pop-Location
}
docker compose --env-file .env -f Deployment/Docker/docker-compose.yaml config --quiet
if ($LASTEXITCODE -ne 0) { throw 'Compose configuration is invalid.' }
docker compose --env-file .env -f Deployment/Docker/docker-compose.yaml up --build -d
```

Compose builds the application images locally from the JARs in each service's target directory. Rebuild the JARs whenever application source changes. The gateway is available at port 1007.

## Credential settings

| Setting | What to supply |
| --- | --- |
| MYSQL_ROOT_PASSWORD | A generated password for MySQL initialization and administration. |
| MYSQL_USERNAME, MYSQL_PASSWORD | A non-root application username and a separate generated password. Each local MySQL instance creates this account with access to its own schema on first initialization. |
| JWT_SECRET | One randomly generated key shared by GatewayMS and SecurityMS in this environment. Use at least 32 random bytes, encoded as a string such as 64 hex characters. |
| SPRING_MAIL_USERNAME, SPRING_MAIL_PASSWORD | Credentials for the sending mailbox. Override SPRING_MAIL_HOST and SPRING_MAIL_PORT for another SMTP server. The defaults are Gmail and port 587. |
| TWILIO_API_KEY, TWILIO_API_SECRET, TWILIO_ACCOUNT_SID, TWILIO_MESSAGING_SERVICE_SID | API-key credentials and matching Twilio resource identifiers. |
| EVALUATION_NOTIFICATION_TO | An address you control for evaluation alerts. |
| ADMIN_BOOTSTRAP_PASSWORD | A unique password for the first UserMS startup against a database without an administrator. Use at least 16 characters and at most 72 UTF-8 bytes. |
| ADMIN_BOOTSTRAP_EMAIL | Optional address for the new administrator. The default is a reserved example address. |

After the first successful UserMS startup, remove ADMIN_BOOTSTRAP_PASSWORD from the local env file and recreate the container when convenient. UserMS keeps the stored password on later startups. On an existing deployment, change the administrator password through the existing user-management flow and verify sign-in before exposing the gateway. Setting the bootstrap variable does not rotate a stored administrator password.

If you have existing MySQL data, create or update the application accounts and grant access to the corresponding schemas inside each database before switching credentials. MySQL initialization variables affect only new data directories.

For local development outside Compose, supply the same variables in the shell or IDE run configuration for the services that use them. For a Compose .env value that contains a literal dollar sign, use single quotes. Keep Compose config output, container inspection output, and env files private. Use a managed secret store for shared deployments.
