INSERT INTO users (id, email, password, role, tenant_id, enabled, created_at, updated_at)
VALUES (
    'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11',
    'admin@novamotors.com',
    '$2a$10$74Jg4xKgy5Babj5w1lTb1eSyspo/VflMR/v0Zue.kVJAPwVP6yTk2',
    'ADMIN',
    'nova-motors-default',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
)
ON CONFLICT (email) DO NOTHING;

INSERT INTO oauth2_registered_client (
    id, client_id, client_id_issued_at, client_secret, client_name,
    client_authentication_methods, authorization_grant_types,
    redirect_uris, post_logout_redirect_uris, scopes,
    client_settings, token_settings
)
VALUES (
    'vehicle-dealer-client-001',
    'vehicle-dealer-client',
    CURRENT_TIMESTAMP,
    '{noop}secret',
    'Vehicle Dealer Client',
    'client_secret_basic',
    'authorization_code,refresh_token,client_credentials',
    'http://127.0.0.1:8080/login/oauth2/code/vehicle-dealer-client,https://oauth.pstmn.io/v1/callback',
    '',
    'openid,profile,inventory:read,inventory:write',
    '{"@class":"java.util.Collections$UnmodifiableMap","settings.client.require-authorization-consent":true,"settings.client.require-proof-key":false}',
    '{"@class":"java.util.Collections$UnmodifiableMap","settings.token.access-token-time-to-live":["java.time.Duration","PT1H"],"settings.token.access-token-format":{"@class":"org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat","value":"self-contained"},"settings.token.reuse-refresh-tokens":true,"settings.token.refresh-token-time-to-live":["java.time.Duration","PT24H"],"settings.token.id-token-signature-algorithm":["org.springframework.security.oauth2.jose.jws.SignatureAlgorithm","RS256"],"settings.token.authorization-code-time-to-live":["java.time.Duration","PT5M"],"settings.token.device-code-time-to-live":["java.time.Duration","PT5M"]}'
)
ON CONFLICT (id) DO NOTHING;
