declare module 'chargebee/auth/dpop' {
  import type {
    AuthProvider,
    AuthContext,
    AuthRequest,
    AuthResponse,
    ChallengeResult,
    ClientAuthenticator,
    AccessToken,
    TokenPresenter,
    TokenRequest,
    TokenSource,
    TokenStore,
  } from 'chargebee';
  import type { JsonWebKey, KeyObject } from 'node:crypto';

  export type { JsonWebKey };
  /** A private key: a JWK (object or JSON string), a PEM string or a KeyObject. */
  export type PrivateKeyInput = JsonWebKey | KeyObject | string;

  export interface DpopKey {
    privateKey: KeyObject;
    /** The public JWK sent in each proof: `kty`, `crv`, `x`, `y`. */
    publicJwk: JsonWebKey;
    /** RFC 7638 thumbprint of the public key; tokens carry it as `cnf.jkt`. */
    jkt: string;
  }

  export interface DpopProofInput {
    method: string;
    url: string;
    /** Hashed into `ath`; absent on a token request. */
    accessToken?: string;
    /** The server's latest `DPoP-Nonce` (RFC 9449 section 8). */
    nonce?: string;
  }

  /** A DPoP key from an EC P-256 private key. */
  export function dpopKey(input: PrivateKeyInput): DpopKey;
  /** A new EC P-256 private key, as a JWK to store. */
  export function generateDpopKey(): JsonWebKey;
  /** A DPoP proof JWT for one request, signed ES256 (RFC 9449). */
  export function dpopProof(key: DpopKey, input: DpopProofInput): string;
  /** `ath`: base64url SHA-256 of the access token. */
  export function accessTokenHash(accessToken: string): string;
  /** `htu`: the request URL without query and fragment. */
  export function dpopHtu(url: string): string;
  /** RFC 7638 JWK thumbprint. */
  export function jwkThumbprint(jwk: JsonWebKey): string;

  /** Presents a DPoP-bound token with a proof per request; follows `DPoP-Nonce` challenges. */
  export class DpopPresenter implements TokenPresenter {
    constructor(key: DpopKey | PrivateKeyInput);
    readonly key: DpopKey;
    present(token: AccessToken, request: AuthRequest): Record<string, string>;
    onChallenge(
      request: AuthRequest,
      response: AuthResponse,
    ): ChallengeResult | undefined;
    /** A proof for `method` and `url`, with the server's nonce when known. */
    proof(method: string, url: string, accessToken?: string): string;
    /** Remembers the answer's `DPoP-Nonce`; true when the answer asks for a resend with it. */
    noteNonce(
      url: string,
      answer: { status: number; headers: Headers },
      body: Record<string, unknown> | null,
    ): boolean;
  }

  /** Client authentication by DPoP proof alone: adds a proof without `ath`. */
  export class DpopProofAuthenticator implements ClientAuthenticator {
    constructor(presenter: DpopPresenter);
    apply(request: TokenRequest): void;
  }

  export interface DpopTokenSourceOptions {
    /** Issues a new DPoP-bound token for a POST carrying only a DPoP proof. */
    tokenUrl: string;
    /** The key tokens are bound to, or the presenter that holds it. */
    key: DpopKey | PrivateKeyInput | DpopPresenter;
  }
  /** Gets tokens from a token endpoint that authenticates the client by its DPoP proof alone. */
  export class DpopTokenSource implements TokenSource {
    constructor(options: DpopTokenSourceOptions);
    token(context: AuthContext): Promise<AccessToken>;
  }

  export interface DpopAuthOptions {
    /** Issues a new DPoP-bound token for a POST carrying only a DPoP proof. */
    tokenUrl: string;
    /** The EC P-256 private key the token is bound to. */
    key: PrivateKeyInput;
    /** A token to start with; without one the first request gets one. */
    token?: string;
    /** Expiry of `token`, Unix seconds. */
    expiresAt?: number;
    /** Shares tokens between processes that use the same key. */
    store?: TokenStore;
    /** Renew this long before expiry. Default 5 minutes. */
    refreshBeforeExpiryMs?: number;
  }

  /** DPoP-bound tokens from a token endpoint that takes a DPoP proof. */
  export function dpopAuth(options: DpopAuthOptions): AuthProvider;

  /** Client config from `CHARGEBEE_SITE`, `CHARGEBEE_DPOP_KEY`, `CHARGEBEE_DPOP_TOKEN_URL` and optional `CHARGEBEE_HOST_SUFFIX`. */
  export function dpopConfigFromEnv(
    env?: Record<string, string | undefined>,
    options?: Omit<DpopAuthOptions, 'tokenUrl' | 'key'>,
  ): { site: string; hostSuffix?: string; authProvider: AuthProvider };
}
