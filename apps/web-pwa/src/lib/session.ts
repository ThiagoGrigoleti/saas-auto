const COOKIE_NAME = 'nova-motors-session';
const MAX_AGE_SECONDS = 3600;

export function setSessionCookie(token: string, expiresIn: number): void {
    const maxAge = Math.max(expiresIn, 0);
    document.cookie = `${COOKIE_NAME}=${encodeURIComponent(token)}; path=/; max-age=${maxAge}; SameSite=Lax; Secure`;
}

export function clearSessionCookie(): void {
    document.cookie = `${COOKIE_NAME}=; path=/; max-age=0; SameSite=Lax; Secure`;
}

export { COOKIE_NAME, MAX_AGE_SECONDS };
