declare module 'chargebee/auth/oauth' {
  import type {
    AuthContext,
    AuthProvider,
    ClientAuthenticator,
    AccessToken,
    TokenSource,
    TokenStore,
  } from 'chargebee';
  import type { JsonWebKey, KeyObject } from 'node:crypto';

  export type { JsonWebKey };
  /** A private key: a JWK (object or JSON string), a PEM string or a KeyObject. */
  export type PrivateKeyInput = JsonWebKey | KeyObject | string;

  /** `client_secret_basic` (RFC 6749 section 2.3.1). */
  export function clientSecretBasic(clientSecret: string): ClientAuthenticator;
  /** `client_secret_post` (RFC 6749 section 2.3.1). */
  export function clientSecretPost(clientSecret: string): ClientAuthenticator;

  export interface PrivateKeyJwtOptions {
    /** `kid` header, when the server holds several keys for the client. */
    keyId?: string;
    /** `aud` claim; defaults to the token URL. */
    audience?: string;
    /** Assertion lifetime in seconds; default 60. */
    lifetimeSeconds?: number;
  }
  /** `private_key_jwt`: a signed client assertion (RFC 7523), ES256 or RS256 by key type. */
  export function privateKeyJwt(
    privateKey: PrivateKeyInput,
    options?: PrivateKeyJwtOptions,
  ): ClientAuthenticator;

  export interface ClientCredentialsTokenSourceOptions {
    tokenUrl: string;
    clientId: string;
    clientAuth: ClientAuthenticator;
    /** Requested scope; an array is sent space-separated. */
    scope?: string | string[];
    /** Asks for DPoP-bound tokens: a `DpopPresenter` from `chargebee/auth/dpop`. */
    dpop?: import('chargebee/auth/dpop').DpopPresenter;
  }
  /** OAuth 2.0 client credentials grant (RFC 6749 section 4.4). */
  export class ClientCredentialsTokenSource implements TokenSource {
    constructor(options: ClientCredentialsTokenSourceOptions);
    token(context: AuthContext): Promise<AccessToken>;
  }

  export interface OAuthClientCredentialsOptions {
    tokenUrl: string;
    clientId: string;
    /** `{ clientSecret }` for `client_secret_basic`, `{ privateKey }` for `private_key_jwt`, or any `ClientAuthenticator`. */
    clientAuth:
      | ClientAuthenticator
      | { clientSecret: string }
      | ({ privateKey: PrivateKeyInput } & PrivateKeyJwtOptions);
    /** Requested scope; an array is sent space-separated. */
    scope?: string | string[];
    /** An EC P-256 private key: when set, tokens are DPoP-bound to it. */
    dpopKey?: PrivateKeyInput;
    /** Shares tokens between processes that use the same client. */
    store?: TokenStore;
    /** Renew this long before expiry. Default 5 minutes. */
    refreshBeforeExpiryMs?: number;
  }

  /** Access tokens from the client credentials grant. */
  export function oauthClientCredentials(
    options: OAuthClientCredentialsOptions,
  ): AuthProvider;
}
